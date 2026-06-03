package com.mydemo.spring_temporal.starter;

import com.mydemo.spring_temporal.activities.UserActivities;
import com.mydemo.spring_temporal.config.SearchAttributesProperties;
import com.mydemo.spring_temporal.config.WorkflowSearchAttributes;
import com.mydemo.spring_temporal.dto.*;
import com.mydemo.spring_temporal.workflow.SessionWorkflow;
import com.mydemo.spring_temporal.workflow.TravelWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.common.SearchAttributes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class TravelBookingWorkflowStarter {

    private final WorkflowClient client;
    private final UserActivities userActivities;
    private final SearchAttributesProperties searchProps;

    public TravelBookingWorkflowStarter(WorkflowClient client, UserActivities userActivities, SearchAttributesProperties searchProps) {
        this.client = client;
        this.userActivities = userActivities;
        this.searchProps = searchProps;
    }

    public Object execute(TravelCommand command) {
        return switch (command.getType()) {
            case SIGNUP  -> handleAuth(command, true);
            case LOGIN   -> handleAuth(command, false);
            case LOGOUT  -> logout(command.getUserId());
            case START   -> startBooking(command);
            case RESUME  -> resumeBooking(command.getUserId());
            default      -> sendSignal(command);
        };
    }

    private AuthResponse handleAuth(TravelCommand cmd, boolean isSignup) {
        var request = new AuthRequest(cmd.getUserId(), cmd.getPassword());
        var response = isSignup ? userActivities.signUp(request) : userActivities.login(request);
        if (response.isSuccess()) {
            startSessionIfNotRunning(response.getUserId());
        }
        return response;
    }

    private String logout(String userId) {
        userActivities.logout(userId);
        safelyEndSession(userId);
        return "Logged out: " + userId;
    }


    private String startBooking(TravelCommand cmd) {
        // 2. Build the search attributes dynamically based on whatever is inside application.yml
        var searchAttributesBuilder = SearchAttributes.newBuilder();

        searchProps.getAttributes().keySet().forEach(attrName -> {
            String value = switch (attrName) {
                case "userId", "customId" -> cmd.getUserId();
                case "userDetails"                   -> cmd.getDetails().toString();
                case "bookingState"                  -> BookingState.NOT_STARTED.name();
                case "randomId"                      -> cmd.getDetails().getRandomId();
                case "demoId"                        -> cmd.getDetails().getRandomId();
                default                              -> null;
            };

            if (value != null) {
                searchAttributesBuilder.set(WorkflowSearchAttributes.getKey(attrName), value);
            }
        });

        var wf = client.newWorkflowStub(
                TravelWorkflow.class,
                WorkflowOptions.newBuilder()
                        .setTaskQueue("TRAVEL_TASK_QUEUE")
                        .setWorkflowId("travel_" + cmd.getUserId())
                        .setTypedSearchAttributes(searchAttributesBuilder.build()) // 3. Pass the dynamic object
                        .build()
        );

        updateSession(cmd.getUserId(), BookingState.NOT_STARTED, cmd.getDetails());
        WorkflowClient.start(wf::bookTrip, cmd.getDetails());
        return "Booking started for: " + cmd.getUserId();
    }

    private String resumeBooking(String userId) {
        var progress = getProgress(userId);
        if (progress == null || progress.getWorkflowId() == null) {
            return "No booking to resume for: " + userId;
        }
        signalExistingBooking(userId, new ActionSignal(ActionType.RESUME, progress.getCurrentState().name()));
        return "Resumed from: " + progress.getCurrentState();
    }

    private String sendSignal(TravelCommand cmd) {
        signalExistingBooking(cmd.getUserId(), new ActionSignal(cmd.getType(), null));
        return cmd.getType() + " signal sent to: " + cmd.getUserId();
    }

    private void startSessionIfNotRunning(String userId) {
        try {
            var session = client.newWorkflowStub(
                    SessionWorkflow.class,
                    WorkflowOptions.newBuilder()
                            .setTaskQueue("SESSION_TASK_QUEUE")
                            .setWorkflowId("session_" + userId)
                            .build()
            );
            WorkflowClient.start(session::manageSession, userId);
        } catch (Exception e) {
            log.debug("Session already exists for: {}", userId);
        }
    }

    private void safelyEndSession(String userId) {
        try {
            var session = client.newWorkflowStub(SessionWorkflow.class, "session_" + userId);
            session.endSession();
        } catch (Exception e) {
            log.debug("Session not found or already ended for: {}", userId);
        }
    }

    private void updateSession(String userId, BookingState state, TravelRequest details) {
        try {
            var session = client.newWorkflowStub(SessionWorkflow.class, "session_" + userId);
            var progress = new BookingProgress();
            progress.setUserId(userId);
            progress.setCurrentState(state);
            progress.setTravelRequest(details);
            progress.setWorkflowId("travel_" + userId);
            session.updateBookingProgress(progress);
        } catch (Exception e) {
            log.debug("Could not update session for: {}", userId);
        }
    }

    private BookingProgress getProgress(String userId) {
        try {
            return client.newWorkflowStub(SessionWorkflow.class, "session_" + userId)
                    .getCurrentProgress();
        } catch (Exception e) {
            return null;
        }
    }

    private void signalExistingBooking(String userId, ActionSignal signal) {
        try {
            var wf = client.newWorkflowStub(TravelWorkflow.class, "travel_" + userId);
            wf.onAction(signal);
        } catch (Exception e) {
            log.error("Failed to signal workflow for: {}", userId, e);
        }
    }
}