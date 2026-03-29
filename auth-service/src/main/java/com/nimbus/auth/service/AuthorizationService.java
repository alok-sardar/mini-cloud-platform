package com.nimbus.auth.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbus.auth.dto.AuditMetadata;
import com.nimbus.auth.dto.RegisterUserDto;
import com.nimbus.auth.dto.UserDto;
import com.nimbus.auth.entities.AuditEntity;
import com.nimbus.auth.entities.UserEntity;
import com.nimbus.auth.intf.AuthConnector;
import com.nimbus.auth.repository.AuditLogRepository;
import com.nimbus.auth.repository.UserRepository;
import com.nimbus.auth.repository.UserRolesRepository;
import com.nimbus.common.ApiError;
import com.nimbus.common.MetadataExtractionUtil;
import com.nimbus.common.enums.AuditLogActions;
import com.nimbus.common.enums.ResponseCodes;
import com.nimbus.common.enums.UserRoles;
import com.nimbus.common.response.ApiResponse;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.postgresql.util.PGobject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

@Service("authorizationService")
@RequiredArgsConstructor
public class AuthorizationService implements AuthConnector {
    public static final String SUCCESS = "SUCCESS";
    private final UserRepository userRepository;
    private final UserRolesRepository userRolesRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    /*For email verification, use a callback url sent to the email id*/
    @Override
    public ResponseEntity<ApiResponse> registerUser(RegisterUserDto registerUserDto, HttpServletRequest request) {
        UserEntity existingUser = userRepository.findByEmail(registerUserDto.getUsername());
        UserDto newUserDto = new UserDto(registerUserDto.getEmail());
        UserEntity savedUser;
        /*Case 1: New User*/
        if(Objects.isNull(existingUser)){
            UserEntity userEntity = UserEntity.builder().email(registerUserDto.getUsername()).passwordHash(passwordEncoder.encode(registerUserDto.getPassword()))
                    .isActive(true).build();
            savedUser = userRepository.save(userEntity);

            assignRoleForNewUser(registerUserDto.getRole(),savedUser.getId());

            emailService.sendEmail(savedUser.getEmail(), "Please verify Email","Click on the below link to verify");

            AuditMetadata metadata = extractAuditMetadata(request);
            metadata.getMetadata().put("action",AuditLogActions.NEW_USER_REGISTERED.getAction());
            publishAuditLog(savedUser.getId(),
                    AuditLogActions.NEW_USER_REGISTERED.getDescription(),
                    AuditLogActions.NEW_USER_REGISTERED.getAction(),
                    SUCCESS, metadata);

            ApiResponse newUserSuccessResponse = ApiResponse.builder()
                    .data(newUserDto)
                    .message(ResponseCodes.SuccessCode.USER_CREATED.getMessage())
                    .success(true).build();
            return new ResponseEntity<>(newUserSuccessResponse, HttpStatus.valueOf(ResponseCodes.SuccessCode.USER_CREATED.getCode()));

        }
        /*Case 2: Deleted User*/
        if(existingUser.getDeletedAt()!=null && !existingUser.isActive()){
            //TODO: Trigger Email and auditlog
            existingUser.setDeletedAt(null);
            existingUser.setActive(true);
            existingUser.setEmailVerified(false);
            existingUser.setPasswordHash(passwordEncoder.encode(registerUserDto.getPassword()));
            existingUser.setUpdatedAt(ZonedDateTime.now(ZoneId.of("UTC")).toInstant());
            savedUser = userRepository.save(existingUser);

            newUserDto.setEmail(savedUser.getEmail());
            ApiResponse deletedUserRecreated = ApiResponse.builder()
                    .data(newUserDto)
                    .message(ResponseCodes.SuccessCode.DELETED_USER_REACTIVATED.getMessage())
                    .success(true).build();
            return new ResponseEntity<>(deletedUserRecreated,HttpStatus.valueOf(ResponseCodes.SuccessCode.DELETED_USER_REACTIVATED.getCode()));
        }
        if(existingUser.isActive()){
            ApiResponse userAlreadyExists=ApiResponse.builder()
                    .data(newUserDto)
                    .errors(List.of(ApiError.of(ResponseCodes.ErrorCode.USER_ALREADY_EXISTS)))
                    .success(false)
                    .message(ResponseCodes.ErrorCode.USER_ALREADY_EXISTS.getMessage())
                    .build();
            return new ResponseEntity<>(userAlreadyExists,HttpStatus.BAD_REQUEST);
        }
        /*Case 4: Inactive User*/
        existingUser.setActive(true);
        existingUser.setEmailVerified(false);
        savedUser = userRepository.save(existingUser);
        newUserDto.setEmail(savedUser.getEmail());
        //TODO: trigger email verification, reactivation audit log
        ApiResponse existingUserActivationResponse = ApiResponse.builder()
                .data(newUserDto)
                .message(ResponseCodes.SuccessCode.INACTIVE_USER_REACTIVATED.getMessage())
                .success(true).build();
        return new ResponseEntity<>(existingUserActivationResponse,HttpStatus.valueOf(ResponseCodes.SuccessCode.INACTIVE_USER_REACTIVATED.getCode()));
    }

    private AuditMetadata extractAuditMetadata(HttpServletRequest request) {
        Map<String, String> userTraceMap = MetadataExtractionUtil.getMetaDataMap(request);
        return AuditMetadata.builder()
                .ipAddress(userTraceMap.get("ip"))
                .os(userTraceMap.get("os"))
                .userAgent(userTraceMap.get("agent")).metadata(new HashMap<>()).build();
    }

    private void publishAuditLog(UUID userId,String action,String eventType, String status, AuditMetadata metadata) {
        ObjectMapper objectMapper=new ObjectMapper();
        PGobject pGobject = new PGobject();
        try {
            pGobject.setType("jsonb");
            pGobject.setValue(objectMapper.writeValueAsString(metadata));
        } catch (SQLException | JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        AuditEntity event = AuditEntity.builder()
                .userId(userId).action(action)
                .metadata(pGobject).eventType(eventType)
                .status(status).build();
        auditLogRepository.save(event);
    }

    private void assignRoleForNewUser(String role, UUID id) {
        if(StringUtils.isEmpty(role)){
            role= UserRoles.USER.getRole();
        }
        userRolesRepository.assignRoleToUser(id,role);
    }
}
