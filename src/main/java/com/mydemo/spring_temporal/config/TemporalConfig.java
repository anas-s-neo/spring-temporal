package com.mydemo.spring_temporal.config;

import com.mydemo.spring_temporal.activities.TravelActivitiesImpl;
import com.mydemo.spring_temporal.repository.BookingProgressRepository;
import com.mydemo.spring_temporal.repository.UserRepository;
import com.mydemo.spring_temporal.workflow.TravelWorkflowImpl;
import com.mydemo.spring_temporal.workflow.SessionWorkflowImpl;
import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TemporalConfig {

    @Bean
    public WorkflowServiceStubs serviceStubs() {
        return WorkflowServiceStubs.newInstance();
    }

    @Bean
    public WorkflowClient workflowClient(WorkflowServiceStubs serviceStubs) {
        return WorkflowClient.newInstance(serviceStubs);
    }

    @Bean
    public WorkerFactory workerFactory(WorkflowClient client,
                                       UserRepository userRepository,
                                       BookingProgressRepository progressRepository) {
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