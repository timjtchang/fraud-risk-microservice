package com.timjtch.fraud_risk_microservice.api;

import com.timjtch.fraud_risk_microservice.service.*;
import com.timjtch.fraud_risk_microservice.dto.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.Valid;


import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertIngestionService ingestionService;

    @PostMapping("/ingest")
    public ResponseEntity<AlertResponse> ingestAlert(@Valid @RequestBody AlertIngestionRequest request){

        log.info("Received ingestion request for transaction id={}", request.getTransactionId());

        AlertResponse response = ingestionService.ingestAlert(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @GetMapping("")
    public ResponseEntity<List<AlertResponse>> getAllAlerts(){

        log.info("fetch all alerts");

        List<AlertResponse> alerts = ingestionService.getAllLogs();

        return ResponseEntity.ok(alerts);


    }

    @GetMapping("/sender/{senderId}")
    public ResponseEntity<List<AlertResponse>> getAlertsBySender(@PathVariable String senderId) {
        log.info("Received request to fetch alerts for sender: {}", senderId);
        List<AlertResponse> alerts = ingestionService.getLogsBySender(senderId);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/receiver/{receiverId}")
    public ResponseEntity<List<AlertResponse>> getAlertsByReceiver(@PathVariable String receiverId) {
        log.info("Received request to fetch alerts for receiver: {}", receiverId);
        List<AlertResponse> alerts = ingestionService.getLogsByReceiver(receiverId);
        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/riskLevel/{riskLevel}")
    public ResponseEntity<List<AlertResponse>> getAlertsByRiskLevel(@PathVariable String riskLevel) {
        log.info("Received request to fetch alerts by risk level: {}", riskLevel);
        List<AlertResponse> alerts; 
        alerts = ingestionService.getLogsByRiskLevel(riskLevel);
        return ResponseEntity.ok(alerts);
        
    }
    
}
