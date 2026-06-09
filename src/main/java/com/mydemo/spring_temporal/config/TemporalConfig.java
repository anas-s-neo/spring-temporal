package com.mydemo.spring_temporal.config;

import com.mydemo.spring_temporal.activities.TravelActivitiesImpl;
import com.mydemo.spring_temporal.repository.BookingProgressRepository;
import com.mydemo.spring_temporal.repository.UserRepository;
import com.mydemo.spring_temporal.workflow.FlightSelectionWorkflowImpl;  // NEW
import com.mydemo.spring_temporal.workflow.SessionWorkflowImpl;
import com.mydemo.spring_temporal.workflow.TravelWorkflowImpl;
import io.temporal.api.enums.v1.IndexedValueType;
import io.temporal.api.operatorservice.v1.AddSearchAttributesRequest;
import io.temporal.api.operatorservice.v1.ListSearchAttributesRequest;
import io.temporal.api.operatorservice.v1.ListSearchAttributesResponse;
import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.OperatorServiceStubs;
import io.temporal.serviceclient.OperatorServiceStubsOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class TemporalConfig {

    private static final Logger log = LoggerFactory.getLogger(TemporalConfig.class);

    @Bean
    public WorkflowServiceStubs serviceStubs() {
        return WorkflowServiceStubs.newInstance();
    }

    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs serviceStubs) {
        return WorkflowClient.newInstance(serviceStubs);
    }

    @Bean
    public OperatorServiceStubs operatorServiceStubs(WorkflowServiceStubs serviceStubs) {
        return OperatorServiceStubs.newServiceStubs(
                OperatorServiceStubsOptions.newBuilder()
                        .setChannel(serviceStubs.getRawChannel())
                        .validateAndBuildWithDefaults()
        );
    }

    @Bean
//    @DependsOn("registerSearchAttributes")
    public Boolean registerSearchAttributes(OperatorServiceStubs operatorStubs,
                                            SearchAttributesProperties searchProps) {
        Map<String, IndexedValueType> desired = new HashMap<>();
        searchProps.getAttributes().forEach((name, typeName) -> desired.put(name, mapType(typeName)));

        try {
            ListSearchAttributesResponse existing = operatorStubs.blockingStub()
                    .listSearchAttributes(
                            ListSearchAttributesRequest.newBuilder()
                                    .setNamespace("default")
                                    .build()
                    );

            Map<String, IndexedValueType> toAdd = new HashMap<>();
            desired.forEach((name, type) -> {
                if (!existing.getCustomAttributesMap().containsKey(name)) {
                    toAdd.put(name, type);
                } else {
                    log.info("[Temporal] Search attribute already registered, skipping: {}", name);
                }
            });

            if (!toAdd.isEmpty()) {
                operatorStubs.blockingStub()
                        .addSearchAttributes(
                                AddSearchAttributesRequest.newBuilder()
                                        .setNamespace("default")
                                        .putAllSearchAttributes(toAdd)
                                        .build()
                        );
                log.info("[Temporal] Registered custom search attributes: {}", toAdd.keySet());
            } else {
                log.info("[Temporal] No new search attributes to register");
            }

        } catch (io.grpc.StatusRuntimeException e) {
            log.warn("[Temporal] Registration failed — attributes may already exist. Error: {}", e.getMessage());
        }

        WorkflowSearchAttributes.init(desired.keySet());
        return Boolean.TRUE;
    }

    private IndexedValueType mapType(String typeName) {
        if (typeName == null) return IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD;
        return switch (typeName.trim().toUpperCase()) {
            case "TEXT"     -> IndexedValueType.INDEXED_VALUE_TYPE_TEXT;
            case "INT"      -> IndexedValueType.INDEXED_VALUE_TYPE_INT;
            case "DOUBLE"   -> IndexedValueType.INDEXED_VALUE_TYPE_DOUBLE;
            case "BOOL"     -> IndexedValueType.INDEXED_VALUE_TYPE_BOOL;
            case "DATETIME" -> IndexedValueType.INDEXED_VALUE_TYPE_DATETIME;
            default         -> IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD;
        };
    }

    @Bean
    public WorkerFactory workerFactory(WorkflowClient client,
                                       UserRepository userRepository,
                                       BookingProgressRepository progressRepository,
                                       Boolean registerSearchAttributes) {

        WorkerFactory factory = WorkerFactory.newInstance(client);

        Worker bookingWorker = factory.newWorker("TRAVEL_TASK_QUEUE");
        bookingWorker.registerWorkflowImplementationTypes(
                TravelWorkflowImpl.class,
                FlightSelectionWorkflowImpl.class   // ← only change in this file
        );
        bookingWorker.registerActivitiesImplementations(
                new TravelActivitiesImpl(userRepository, progressRepository));

        Worker sessionWorker = factory.newWorker("SESSION_TASK_QUEUE");
        sessionWorker.registerWorkflowImplementationTypes(SessionWorkflowImpl.class);

        return factory;
    }

    @Bean(initMethod = "start", destroyMethod = "shutdown")
    public WorkerFactory startedWorkerFactory(WorkerFactory factory) {
        return factory;
    }
}