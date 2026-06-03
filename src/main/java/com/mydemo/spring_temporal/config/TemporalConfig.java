package com.mydemo.spring_temporal.config;

import com.mydemo.spring_temporal.activities.TravelActivitiesImpl;
import com.mydemo.spring_temporal.repository.BookingProgressRepository;
import com.mydemo.spring_temporal.repository.UserRepository;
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
//    @Bean
//    public Boolean registerSearchAttributes(OperatorServiceStubs operatorStubs) {
//
//        Map<String, IndexedValueType> desired = new HashMap<>();
//        desired.put("userId",       IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
//        desired.put("bookingState", IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
//        desired.put("customId",     IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
//        desired.put("userDetails",  IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
//        desired.put("randomId",      IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
//        ListSearchAttributesResponse existing = operatorStubs.blockingStub()
//                .listSearchAttributes(
//                        ListSearchAttributesRequest.newBuilder()
//                                .setNamespace("default")
//                                .build()
//                );
//
//        Map<String, IndexedValueType> toAdd = new HashMap<>();
//        desired.forEach((name, type) -> {
//            if (!existing.getCustomAttributesMap().containsKey(name)) {
//                toAdd.put(name, type);
//            } else {
//                log.info("[Temporal] Search attribute already registered, skipping: {}", name);
//            }
//        });
//
//        if (!toAdd.isEmpty()) {
//            operatorStubs.blockingStub()
//                    .addSearchAttributes(
//                            AddSearchAttributesRequest.newBuilder()
//                                    .setNamespace("default")
//                                    .putAllSearchAttributes(toAdd)
//                                    .build()
//                    );
//            log.info("[Temporal] Registered custom search attributes: {}", toAdd.keySet());
//        }
//
//        return Boolean.TRUE;
//    }

//    @Bean
//    public Boolean registerSearchAttributes(OperatorServiceStubs operatorStubs) {
//        Map<String, IndexedValueType> desired = new HashMap<>();
//        desired.put("userId",       IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
//        desired.put("bookingState", IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
//        desired.put("customId",     IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
//        desired.put("userDetails",  IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
////        desired.put("userDetails",     IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
////        desired.put("userId",     IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
//        desired.put("bookingState", IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD);
//
//
//
//
//        try {
//            operatorStubs.blockingStub()
//                    .addSearchAttributes(
//                            AddSearchAttributesRequest.newBuilder()
//                                    .setNamespace("default")
//                                    .putAllSearchAttributes(desired)
//                                    .build()
//                    );
//            log.info("[Temporal] Registered custom search attributes: {}", desired.keySet());
//        } catch (io.grpc.StatusRuntimeException e) {
//            log.warn("[Temporal] Registration failed — attributes may already exist. Error: {}", e.getMessage() , desired.keySet(), e);
//        }
//
//        return Boolean.TRUE;
//    }


    @Bean
    public Boolean registerSearchAttributes(OperatorServiceStubs operatorStubs,
                                            SearchAttributesProperties searchProps) {
        Map<String, io.temporal.api.enums.v1.IndexedValueType> desired = new HashMap<>();
        searchProps.getAttributes().forEach((name, typeName) -> {
            desired.put(name, mapType(typeName));
        });

        // check existing attributes and only add missing ones
        try {
            // list existing attributes
            ListSearchAttributesResponse existing = operatorStubs.blockingStub()
                    .listSearchAttributes(
                            ListSearchAttributesRequest.newBuilder()
                                    .setNamespace("default")
                                    .build()
                    );

            Map<String, io.temporal.api.enums.v1.IndexedValueType> toAdd = new HashMap<>();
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
            // Already-exists or permission errors are logged and not thrown
            log.warn("[Temporal] Registration failed — attributes may already exist. Error: {}", e.getMessage());
        }

        // initialize runtime keys for usage in code
        WorkflowSearchAttributes.init(desired.keySet());

        return Boolean.TRUE;
    }

    /** Convert configurable type name to IndexedValueType enum. */
    private io.temporal.api.enums.v1.IndexedValueType mapType(String typeName) {
        if (typeName == null) return io.temporal.api.enums.v1.IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD;
        switch (typeName.trim().toUpperCase()) {
            case "TEXT": return io.temporal.api.enums.v1.IndexedValueType.INDEXED_VALUE_TYPE_TEXT;
            case "INT": return io.temporal.api.enums.v1.IndexedValueType.INDEXED_VALUE_TYPE_INT;
            case "DOUBLE": return io.temporal.api.enums.v1.IndexedValueType.INDEXED_VALUE_TYPE_DOUBLE;
            case "BOOL": return io.temporal.api.enums.v1.IndexedValueType.INDEXED_VALUE_TYPE_BOOL;
            case "DATETIME": return io.temporal.api.enums.v1.IndexedValueType.INDEXED_VALUE_TYPE_DATETIME;
            case "KEYWORD":
            default:
                return io.temporal.api.enums.v1.IndexedValueType.INDEXED_VALUE_TYPE_KEYWORD;
        }
    }

    @Bean
    public WorkerFactory workerFactory(WorkflowClient client,
                                       UserRepository userRepository,
                                       BookingProgressRepository progressRepository,
                                       Boolean registerSearchAttributes) { // ordering guard

        WorkerFactory factory = WorkerFactory.newInstance(client);

        Worker bookingWorker = factory.newWorker("TRAVEL_TASK_QUEUE");
        bookingWorker.registerWorkflowImplementationTypes(TravelWorkflowImpl.class);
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