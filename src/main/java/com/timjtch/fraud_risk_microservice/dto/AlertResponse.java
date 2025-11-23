package com.timjtch.fraud_risk_microservice.dto;

import com.timjtch.fraud_risk_microservice.enums.*;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/*
{
	transactionId:
	timestamp:
	riskLevel:
	riskType:
	senderId:
	receiverId:
	amount:
	IP:

}
*/

@Data
@Builder
public class AlertResponse {
    
    private String transactionId;
	private Instant timestamp;
	private RiskLevel riskLevel;
	private String riskType;
	private String senderId;
	private String receiverId;
	private int amount;
	private String ip;

}
