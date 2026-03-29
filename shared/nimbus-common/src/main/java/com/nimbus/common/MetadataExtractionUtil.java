package com.nimbus.common;

import jakarta.servlet.http.HttpServletRequest;
import nl.basjes.parse.useragent.UserAgent;
import nl.basjes.parse.useragent.UserAgentAnalyzer;

import java.util.HashMap;
import java.util.Map;

public class MetadataExtractionUtil {
    static UserAgentAnalyzer uaa = UserAgentAnalyzer.newBuilder().build();
    private static String getClientIpAddress(HttpServletRequest request) {
        String xForwardedForHeader = request.getHeader("X-Forwarded-For");

        if (xForwardedForHeader == null || xForwardedForHeader.isEmpty() || "unknown".equalsIgnoreCase(xForwardedForHeader)) {
            return request.getRemoteAddr();
        }

        // The header can contain a comma-separated list of IPs.
        // The first IP is the original client.
        return xForwardedForHeader.split(",")[0].trim();
    }

    public static Map<String,String> getMetaDataMap(HttpServletRequest request){
        HashMap<String, String> metaDataMap = new HashMap<>();
        metaDataMap.put("ip",getClientIpAddress(request));
        String rawHeader = request.getHeader("User-Agent");
        UserAgent agent = uaa.parse(rawHeader);

        metaDataMap.put("os",agent.getValue("OperatingSystemNameVersion")); // e.g., "Windows 10"
        metaDataMap.put("agent",agent.getValue("AgentName"));
        return metaDataMap;
    }
}
