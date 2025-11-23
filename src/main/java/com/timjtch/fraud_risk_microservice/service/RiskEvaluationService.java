package com.timjtch.fraud_risk_microservice.service;

import com.timjtch.fraud_risk_microservice.enums.*;
import com.timjtch.fraud_risk_microservice.dto.*;

import org.springframework.stereotype.Service;

@Service
public class RiskEvaluationService {

    public RiskEvaluationResult evaluateRisk(AlertIngestionRequest request){

        int amountScore;
        RiskLevel riskLevel;
        String riskString="";

        int amount = request.getAmount();
        if(amount<500)amountScore=29;
        else if( amount<3000 ) amountScore=59;
        else if( amount<10000){

            amountScore=79;
            riskString+="#AmountHigh";
        } 
        else{

            amountScore=100;
            riskString+="#AmountCritical";
        } 

        int totalScore=amountScore;

        if(totalScore<30) riskLevel=RiskLevel.LOW;
        else if(totalScore<60) riskLevel=RiskLevel.MEDIUM;
        else if(totalScore<80) riskLevel=RiskLevel.HIGH;
        else riskLevel=RiskLevel.CRITICAL;

        return RiskEvaluationResult.builder()
            .riskLevel(riskLevel)
            .riskType(riskString)
            .build();

    }
    
    
}
