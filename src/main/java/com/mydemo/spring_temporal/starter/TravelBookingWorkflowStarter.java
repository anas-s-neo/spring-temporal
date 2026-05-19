package com.mydemo.spring_temporal.starter;

import com.mydemo.spring_temporal.activities.UserActivities;
import com.mydemo.spring_temporal.dto.*;
import com.mydemo.spring_temporal.workflow.TravelWorkflow;
import com.mydemo.spring_temporal.workflow.SessionWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.springframework.stereotype.Component;

@Component
public class TravelBookingWorkflowStarter {

    private final WorkflowClient client;
    private final UserActivities userActivities;

    public TravelBookingWorkflowStarter(WorkflowClient client, UserActivities userActivities) {
        this.client = client;
        this.userActivities = userActivities;
    }

    public Object handleCommand(TravelCommand command) {
        switch (command.getType()) {
            case SIGNUP: {
                AuthRequest authRequest = new AuthRequest(command.getUserId(), command.getPassword());
                AuthResponse response = userActivities.signUp(authRequest);
                if (response.isSuccess()) {
                    createSessionWorkflow(response.getUserId());
                }
                return response;
            }

            case LOGIN: {
                AuthRequest authRequest = new AuthRequest(command.getUserId(), command.getPassword());
                AuthResponse response = userActivities.login(authRequest);
                if (response.isSuccess()) {
                    createSessionWorkflow(response.getUserId());
                }
                return response;
            }

            case LOGOUT: {
                userActivities.logout(command.getUserId());
                safelyEndSession(command.getUserId());
                return "User " + command.getUserId() + " logged out successfully";
            }

            case START:
                return startBookingWorkflow(command);

            case RESUME:
                return resumeBookingWorkflow(command.getUserId());

            default:
                sendSignalToWorkflow(command);
                return "Signal " + command.getType() + " sent to workflow: travel_" + command.getUserId();
        }
    }

    private void createSessionWorkflow(String userId) {
        try {
            SessionWorkflow sessionWorkflow = client.newWorkflowStub(
                    SessionWorkflow.class,
                    WorkflowOptions.newBuilder()
                            .setTaskQueue("SESSION_TASK_QUEUE")
                            .setWorkflowId("session_" + userId)
                            .build()
            );
            WorkflowClient.start(sessionWorkflow::manageSession, userId);
        } catch (Exception e) {

        }
    }

    private void safelyEndSession(String userId) {
        try {
            SessionWorkflow sessionWorkflow = client.newWorkflowStub(
                    SessionWorkflow.class, "session_" + userId);
            sessionWorkflow.endSession();
        } catch (Exception e) {

        }
    }

    private void safelyUpdateSessionProgress(String userId, BookingState state,
                                             TravelRequest request, String workflowId) {
        try {
            SessionWorkflow sessionWorkflow = client.newWorkflowStub(
                    SessionWorkflow.class, "session_" + userId);

            BookingProgress progress = new BookingProgress();
            progress.setUserId(userId);
            progress.setCurrentState(state);
            progress.setTravelRequest(request);
            progress.setWorkflowId(workflowId);

            sessionWorkflow.updateBookingProgress(progress);
        } catch (Exception e) {
            createSessionWorkflow(userId);
            try {
                Thread.sleep(500);
                SessionWorkflow sessionWorkflow = client.newWorkflowStub(
                        SessionWorkflow.class, "session_" + userId);

                BookingProgress progress = new BookingProgress();
                progress.setUserId(userId);
                progress.setCurrentState(state);
                progress.setTravelRequest(request);
                progress.setWorkflowId(workflowId);

                sessionWorkflow.updateBookingProgress(progress);
            } catch (Exception ex) {
                System.err.println("Could not update session progress: " + ex.getMessage());
            }
        }
    }

    private String startBookingWorkflow(TravelCommand command) {
        String workflowId = "travel_" + command.getUserId();
        TravelWorkflow workflow = client.newWorkflowStub(
                TravelWorkflow.class,
                WorkflowOptions.newBuilder()
                        .setTaskQueue("TRAVEL_TASK_QUEUE")
                        .setWorkflowId(workflowId)
                        .build()
        );

        safelyUpdateSessionProgress(command.getUserId(), BookingState.NOT_STARTED,
                command.getDetails(), workflowId);

        WorkflowClient.start(workflow::bookTrip, command.getDetails());
        return "Booking started for user: " + command.getUserId();
    }

    private String resumeBookingWorkflow(String userId) {
        try {
            SessionWorkflow sessionWorkflow = client.newWorkflowStub(
                    SessionWorkflow.class, "session_" + userId);
            BookingProgress progress = sessionWorkflow.getCurrentProgress();

            if (progress == null || progress.getWorkflowId() == null) {
                return "No booking to resume for user: " + userId;
            }

            TravelWorkflow travelWorkflow = client.newWorkflowStub(
                    TravelWorkflow.class, progress.getWorkflowId());
            travelWorkflow.onAction(new ActionSignal(
                    ActionType.RESUME, progress.getCurrentState().name()));

            return "Resuming booking from state: " + progress.getCurrentState();
        } catch (Exception e) {
            return "No session found. Please login first.";
        }
    }

    private void sendSignalToWorkflow(TravelCommand command) {
        TravelWorkflow workflow = client.newWorkflowStub(
                TravelWorkflow.class, "travel_" + command.getUserId());
        workflow.onAction(new ActionSignal(command.getType(), null));
    }
}