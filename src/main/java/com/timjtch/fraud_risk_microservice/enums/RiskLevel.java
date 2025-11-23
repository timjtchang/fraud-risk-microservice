package com.timjtch.fraud_risk_microservice.enums;

public enum RiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    public static boolean contains(String s) {
        for (RiskLevel rl : values()) {
            if (rl.name().equalsIgnoreCase(s)) {
                return true;
            }
        }
        return false;
    }
}


