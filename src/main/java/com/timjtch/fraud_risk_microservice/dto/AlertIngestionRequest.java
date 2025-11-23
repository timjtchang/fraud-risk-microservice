package com.timjtch.fraud_risk_microservice.dto;

import lombok.Data;


import jakarta.validation.constraints.NotNull;
import java.time.Instant;

/*{
	
	transactionId: 
	timestamp:
	senderId:
	receiverId:
	amount:
	IP:
}
 */

@Data
public class AlertIngestionRequest {
    
    @NotNull(message = "TransactionId is required")
    private String transactionId;

    @NotNull(message = "Timestamp is required")
    private Instant timestamp;

    @NotNull(message = "SenderId is required")
    private String senderId;

    @NotNull(message = "ReceiverId is required")
    private String receiverId;

    @NotNull(message = "Amount is required")
    private int amount;

    @NotNull(message = "IP is required")
    private String ip;

}
