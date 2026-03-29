package com.nimbus.auth.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.HashMap;
import java.util.Map;

@Builder
@Getter
@Setter
@ToString
public class AuditMetadata {
    private String ipAddress;
    private String userAgent;
    private String os;
    private Map<String,String> metadata;
}
