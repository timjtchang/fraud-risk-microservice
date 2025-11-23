package com.timjtch.fraud_risk_microservice.service;

import com.timjtch.fraud_risk_microservice.dto.*;
import com.timjtch.fraud_risk_microservice.model.*;
import com.timjtch.fraud_risk_microservice.repository.*;
import com.timjtch.fraud_risk_microservice.enums.*;
import com.timjtch.fraud_risk_microservice.exception.*;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@RequiredArgsConstructor
public class AlertIngestionService {
    private final SecurityEventLogRepository repo;
    private final RiskEvaluationService riskEvaluationService;
    private final SecurityEventLogRepository repository;

    public AlertResponse ingestAlert(AlertIngestionRequest request){

        String sk = request.getTimestamp()+"#TxnId"+request.getTransactionId();
        RiskEvaluationResult riskEvaluationResult = riskEvaluationService.evaluateRisk(request);
        RiskLevel riskLevel = riskEvaluationResult.getRiskLevel();
        String riskType = riskEvaluationResult.getRiskType();

        SecurityEventLog entity = new SecurityEventLog();
        entity.setPk(request.getSenderId());
        entity.setSk(sk);

        entity.setReceiverGsiPk(request.getReceiverId());
        entity.setReceiverGsiSk(sk);

        entity.setRiskLevelGsiPk(riskLevel);
        entity.setRiskLevelGsiSk(sk);

        entity.setIp(request.getIp());
        entity.setAmount(request.getAmount());
        entity.setRiskType(riskType);
        entity.setReceiverId(request.getReceiverId());
        entity.setSenderId(request.getSenderId());
        entity.setTransactionId(request.getTransactionId());
        entity.setTimestamp(request.getTimestamp());
        entity.setRiskLevel(riskLevel);

        repo.save(entity);
        
        log.info("Successfully processed and simulated saving alert: transactoin id={}", request.getTransactionId());

        return AlertResponse.builder()
                .transactionId(entity.getTransactionId())
	            .timestamp(entity.getTimestamp())
                .riskLevel(entity.getRiskLevel())
	            .riskType(entity.getRiskType())
	            .senderId(entity.getSenderId())
                .receiverId(entity.getReceiverId())
                .amount(entity.getAmount())
                .ip(entity.getIp())
                .build();

    }

    private AlertResponse mapToResponse(SecurityEventLog entity) {
        return AlertResponse.builder()
                .transactionId(entity.getTransactionId())
                .timestamp(entity.getTimestamp())
                .riskLevel(entity.getRiskLevel())
                .riskType(entity.getRiskType())
                .senderId(entity.getSenderId())
                .receiverId(entity.getReceiverId())
                .amount(entity.getAmount())
                .ip(entity.getIp())
                .build();
    }

    public List<AlertResponse> getLogsBySender(String senderId){

        String pk = senderId;
        List<SecurityEventLog> logs = repository.queryBySender(pk);
        return logs.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AlertResponse> getLogsByReceiver(String receiverId){

        String pk = receiverId;
        List<SecurityEventLog> logs = repository.queryByReceiver(pk);
        return logs.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AlertResponse> getLogsByRiskLevel(String riskLevel){

        String rl = riskLevel.toUpperCase();

        try {
            RiskLevel.valueOf(rl);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid enum value: " + riskLevel);
        }

        List<SecurityEventLog> logs = repository.queryByRiskLevel(rl);
        return logs.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    public List<AlertResponse> getAllLogs(){

        List<SecurityEventLog> logs = repository.findAll();

        return logs.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
}
