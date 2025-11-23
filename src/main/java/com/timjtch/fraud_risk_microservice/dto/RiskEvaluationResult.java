package com.timjtch.fraud_risk_microservice.dto;

import com.timjtch.fraud_risk_microservice.enums.*;

import lombok.Builder;
import lombok.Data;

/**
 * Simple DTO to hold the outcome of a risk analysis.
 */
@Data
@Builder
public class RiskEvaluationResult {
    private RiskLevel riskLevel;
    private String riskType;
}