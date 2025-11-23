package com.timjtch.fraud_risk_microservice.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.time.Instant;

import com.timjtch.fraud_risk_microservice.enums.*;

/*model/res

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
@NoArgsConstructor
@DynamoDbBean
public class SecurityEventLog {

    private String pk; //senderId:
	private String sk; //timestamp#txID:

    // private RiskLevel riskLevelGsiPk; //riskLevel
    // private String riskLevelGsiSk; //timestamp#TxnId

    // private String receiverGsiPk; //reciverID
    // private String receiverGsiSk; //timestamp@TxnId

	private RiskLevel riskLevel;
    // private RiskLevel riskLevelGsi;

    private String transactionId;
	private String riskType;
	private String senderId;
	private String receiverId;
	private int amount;
	private String ip;
    private Instant timestamp;

    // PRIMARY KEYS
    @DynamoDbPartitionKey
    public String getPk() { return pk; }
    public void setPk(String pk) { this.pk = pk; }

    @DynamoDbSortKey
    public String getSk() { return sk; }
    public void setSk(String sk) { this.sk = sk; }

    // Risk Level GSI KEYS
    @DynamoDbSecondaryPartitionKey(indexNames = "RiskLevelGsiIndex")
    public RiskLevel getRiskLevelGsiPk() { return riskLevel; }
    public void setRiskLevelGsiPk(RiskLevel v) {}

    @DynamoDbSecondarySortKey(indexNames = "RiskLevelGsiIndex")
    public String getRiskLevelGsiSk() { return sk; }
    public void setRiskLevelGsiSk(String v) {}

    // Receiver GSI KEYS
    @DynamoDbSecondaryPartitionKey(indexNames = "ReceiverGsiIndex")
    public String getReceiverGsiPk() { return receiverId; }
    public void setReceiverGsiPk(String v) {}

    @DynamoDbSecondarySortKey(indexNames = "ReceiverGsiIndex")
    public String getReceiverGsiSk() { return sk; }
    public void setReceiverGsiSk(String v) {}

}
