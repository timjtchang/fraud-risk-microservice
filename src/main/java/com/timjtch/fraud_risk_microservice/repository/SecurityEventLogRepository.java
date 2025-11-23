package com.timjtch.fraud_risk_microservice.repository;

import com.timjtch.fraud_risk_microservice.model.*;
import jakarta.annotation.PostConstruct;

import org.springframework.stereotype.Repository;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.EnhancedGlobalSecondaryIndex;
import software.amazon.awssdk.enhanced.dynamodb.model.CreateTableEnhancedRequest;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.Key;

import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;


@Slf4j
@Repository
public class SecurityEventLogRepository {

    private static final String TABLE_NAME = "security-event-log";
    private static final String RISK_GSI_NAME = "RiskLevelGsiIndex";
    private static final String RECEIVER_GSI_NAME = "ReceiverGsiIndex";
    
    private final DynamoDbClient serviceClient; // Needed for DescribeTable/CheckExists
    private final DynamoDbEnhancedClient enhancedClient;
    private final DynamoDbTable<SecurityEventLog> table;

    public SecurityEventLogRepository(DynamoDbClient serviceClient, DynamoDbEnhancedClient enhancedClient) {
        this.serviceClient = serviceClient;
        this.enhancedClient = enhancedClient;
        this.table = enhancedClient.table(TABLE_NAME, TableSchema.fromBean(SecurityEventLog.class));
    }

    @PostConstruct
    public void createTableIfNotExists() {
        try {
            
            serviceClient.describeTable(DescribeTableRequest.builder().tableName(TABLE_NAME).build());
            log.info("DynamoDB Table {} already exists. Skipping creation.", TABLE_NAME);
        } catch (ResourceNotFoundException e) {
            log.warn("DynamoDB Table {} does not exist. Attempting creation on local endpoint.", TABLE_NAME);
            
            EnhancedGlobalSecondaryIndex riskGsi = EnhancedGlobalSecondaryIndex.builder()
                .indexName(RISK_GSI_NAME)
                .projection(Projection.builder()
                    .projectionType(ProjectionType.ALL)
                    .build())
                .provisionedThroughput(ProvisionedThroughput.builder()
                    .readCapacityUnits(5L)
                    .writeCapacityUnits(5L)
                    .build())
                .build();

            EnhancedGlobalSecondaryIndex receiverGsi = EnhancedGlobalSecondaryIndex.builder()
                .indexName(RECEIVER_GSI_NAME)
                .projection(Projection.builder()
                    .projectionType(ProjectionType.ALL)
                    .build())
                .provisionedThroughput(ProvisionedThroughput.builder()
                    .readCapacityUnits(5L)
                    .writeCapacityUnits(5L)
                    .build())
                .build();

            CreateTableEnhancedRequest createTableRequest = CreateTableEnhancedRequest.builder()
                .globalSecondaryIndices(riskGsi, receiverGsi)
                .provisionedThroughput(ProvisionedThroughput.builder()
                    .readCapacityUnits(5L)
                    .writeCapacityUnits(5L)
                    .build())
                .build();

            
            table.createTable(createTableRequest);
            log.info("Successfully created DynamoDB Table {} with GSI: {} and {}.", TABLE_NAME, RISK_GSI_NAME, RECEIVER_GSI_NAME);
        }
    }

    public List<SecurityEventLog> findAll(){

        Iterator<SecurityEventLog> results = this.table.scan().items().iterator();

        List<SecurityEventLog> allLogs = new ArrayList<>();
        results.forEachRemaining(allLogs::add);

        return allLogs;
    }

    public List<SecurityEventLog> queryBySender(String pkValue){

        Key key = Key.builder().partitionValue(pkValue).build();

        QueryConditional queryConditional = QueryConditional.keyEqualTo(key);

        return table.query(queryConditional)
                .items()
                .stream()
                .toList();
    }

    public List<SecurityEventLog> queryByReceiver(String pkValue){

        Key key = Key.builder().partitionValue(pkValue).build();

        QueryConditional queryConditional = QueryConditional.keyEqualTo(key);

        return table.index(RECEIVER_GSI_NAME)
                .query(queryConditional)
                .stream()
                .flatMap(page->page.items().stream())
                .toList();
    }

    public List<SecurityEventLog> queryByRiskLevel(String pkValue){


        log.info(pkValue);
        Key key = Key.builder().partitionValue(pkValue).build();

        QueryConditional queryConditional = QueryConditional.keyEqualTo(key);

        return table.index(RISK_GSI_NAME)
                .query(queryConditional)
                .stream()
                .flatMap(page->page.items().stream())
                .toList();
    }



    public void save(SecurityEventLog eventLog){

        this.table.putItem(eventLog);
        log.debug("DynamoDB WRITE SUCCESS: Event {} saved to table.", eventLog.getSk());

    }
}            
            