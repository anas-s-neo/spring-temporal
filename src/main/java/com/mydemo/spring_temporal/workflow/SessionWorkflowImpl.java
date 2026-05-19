package com.mydemo.spring_temporal.workflow;

import com.mydemo.spring_temporal.dto.BookingProgress;
import com.mydemo.spring_temporal.dto.BookingState;
import io.temporal.workflow.Workflow;

import java.time.Duration;

public class SessionWorkflowImpl implements SessionWorkflow {

    private BookingProgress currentProgress;
    private boolean endSession = false;

    @Override
    public void manageSession(String userId) {
        currentProgress = new BookingProgress();
        currentProgress.setUserId(userId);
        currentProgress.setCurrentState(BookingState.NOT_STARTED);

        Workflow.getLogger(SessionWorkflowImpl.class)
                .info("Session started for user: {}", userId);

//        Workflow.await(Duration.ofHours(1), () -> endSession);
        Workflow.await(Duration.ofSeconds(15), () -> endSession);

        Workflow.getLogger(SessionWorkflowImpl.class)
                .info("Session ended for user: {}", userId);
    }

    @Override
    public void updateBookingProgress(BookingProgress progress) {
        this.currentProgress = progress;
        Workflow.getLogger(SessionWorkflowImpl.class)
                .info("Progress updated for user: {} to state: {}",
                        progress.getUserId(), progress.getCurrentState());
    }

    @Override
    public BookingProgress getCurrentProgress() {
        return currentProgress;
    }

    @Override
    public void endSession() {
        this.endSession = true;
    }
}