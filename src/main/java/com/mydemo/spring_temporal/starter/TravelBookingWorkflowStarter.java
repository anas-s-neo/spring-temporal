package com.mydemo.spring_temporal.starter;

import com.mydemo.spring_temporal.activities.UserActivities;
import com.mydemo.spring_temporal.config.SearchAttributesProperties;
import com.mydemo.spring_temporal.config.WorkflowSearchAttributes;
import com.mydemo.spring_temporal.dto.*;
import com.mydemo.spring_temporal.workflow.FlightSelectionWorkflow;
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

    public TravelBookingWorkflowStarter(WorkflowClient client,
                                        UserActivities userActivities,
                                        SearchAttributesProperties searchProps) {
        this.client = client;
        this.userActivities = userActivities;
        this.searchProps = searchProps;
    }

    public Object execute(TravelCommand command) {
        return switch (command.getType()) {
            case SIGNUP                    -> handleAuth(command, true);
            case LOGIN                     -> handleAuth(command, false);
            case LOGOUT                    -> logout(command.getUserId());
            case START                     -> startBooking(command);
            case RESUME                    -> resumeBooking(command.getUserId());
            case REQUEST_AIRLINE_SELECTION -> requestAirlineSelection(command); // NEW
            case SELECT_AIRLINE            -> selectAirline(command);
            default                        -> sendSignal(command);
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
        var searchAttributesBuilder = SearchAttributes.newBuilder();

        searchProps.getAttributes().keySet().forEach(attrName -> {
            String value = switch (attrName) {
                case "userId", "customId" -> cmd.getUserId();
                case "userDetails"        -> cmd.getDetails().toString();
                case "bookingState"       -> BookingState.NOT_STARTED.name();
                case "randomId"           -> cmd.getDetails().getRandomId();
                case "demoId"             -> cmd.getDetails().getRandomId();
                case "demoId2"            -> cmd.getDetails().getRandomId();
                default                   -> null;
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
                        .setTypedSearchAttributes(searchAttributesBuilder.build())
                        .build()
        );

        updateSession(cmd.getUserId(), BookingState.NOT_STARTED, cmd.getDetails());
        WorkflowClient.start(wf::bookTrip, cmd.getDetails());

        return "Booking started for: " + cmd.getUserId()
                + ". Default flow will auto-book flight in 5 seconds. "
                + "To choose an airline instead, call REQUEST_AIRLINE_SELECTION within 5 seconds.";
    }

    private String resumeBooking(String userId) {
        var progress = getProgress(userId);
        if (progress == null || progress.getWorkflowId() == null) {
            return "No booking to resume for: " + userId;
        }
        signalExistingBooking(userId, new ActionSignal(ActionType.RESUME, progress.getCurrentState().name()));
        return "Resumed from: " + progress.getCurrentState();
    }

    private String requestAirlineSelection(TravelCommand cmd) {
        try {
            TravelWorkflow wf = client.newWorkflowStub(
                    TravelWorkflow.class,
                    "travel_" + cmd.getUserId()
            );
            wf.requestAirlineSelection();
            log.info("Airline selection signal sent for user: {}", cmd.getUserId());
            return "Airline selection triggered for user: " + cmd.getUserId()
                    + ". Available airlines: "
                    + "Submit your choice within 5 seconds using SELECT_AIRLINE.";
        } catch (Exception e) {
            log.warn("Failed to send airline selection signal for user: {}. Reason: {}",
                    cmd.getUserId(), e.getMessage());
            return "Failed to trigger airline selection: " + e.getMessage();
        }
    }

    private String selectAirline(TravelCommand cmd) {
        try {
            FlightSelectionWorkflow child = client.newWorkflowStub(
                    FlightSelectionWorkflow.class,
                    "flight_selection_" + cmd.getUserId()
            );
            child.submitAirlineChoice(cmd.getPassword());
            return "Airline '" + cmd.getPassword() + "' submitted for user: " + cmd.getUserId();
        } catch (Exception e) {
            log.error("Failed to signal airline selection for user: {}", cmd.getUserId(), e);
            return "Failed to submit airline selection — booking may have already timed out.";
        }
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