package com.nimbus.auth.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UserRolesRepository {
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public void assignRoleToUser(UUID userId, String role) {
        String retrieveRoleIdSql="select id from roles where name=:role";
        UUID roleId;
        MapSqlParameterSource parameterSource=new MapSqlParameterSource();
        parameterSource.addValue("role",role);
        roleId=jdbcTemplate.queryForObject(retrieveRoleIdSql,parameterSource,(rs,rowNum)-> rs.getObject("id",UUID.class));
        String addUserRoleSql="insert into user_roles (user_id,role_id) values(:userId,:roleId)";
        parameterSource.addValue("userId",userId);
        parameterSource.addValue("roleId",roleId);
        int rowsAffected = jdbcTemplate.update(addUserRoleSql, parameterSource);
        if(rowsAffected>1){
            //Todo:
        }
    }
}
