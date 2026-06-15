package com.mydemo.spring_temporal.service;

import com.mydemo.spring_temporal.dto.BookingProgress;
import com.mydemo.spring_temporal.dto.DashboardEntry;
import com.mydemo.spring_temporal.entity.User;
import com.mydemo.spring_temporal.repository.UserRepository;
import com.mydemo.spring_temporal.workflow.SessionWorkflow;
import io.temporal.client.WorkflowClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final WorkflowClient workflowClient;
    private final UserRepository userRepository;

    public List<DashboardEntry> getAllEntries() {
        List<User> users = userRepository.findAll();
        List<DashboardEntry> entries = new ArrayList<>();

        for (User user : users) {
            DashboardEntry.DashboardEntryBuilder builder = DashboardEntry.builder()
                    .userId(user.getUserId())
                    .username(user.getUsername())
                    .loggedIn(user.isLoggedIn())
                    .bookingState("NO_BOOKING")
                    .destination("-")
                    .travelDate("-")
                    .workflowId("-");

            try {
                SessionWorkflow session = workflowClient.newWorkflowStub(
                        SessionWorkflow.class,
                        "session_" + user.getUserId()
                );
                BookingProgress progress = session.getCurrentProgress();

                if (progress != null) {
                    builder.bookingState(
                            progress.getCurrentState() != null
                                    ? progress.getCurrentState().name()
                                    : "UNKNOWN"
                    );
                    builder.workflowId(
                            progress.getWorkflowId() != null ? progress.getWorkflowId() : "-"
                    );

                    if (progress.getTravelRequest() != null) {
                        String dest = progress.getTravelRequest().getDestination();
                        String date = progress.getTravelRequest().getTravelDate();
                        builder.destination(dest != null && !dest.isBlank() ? dest : "-");
                        builder.travelDate(date != null && !date.isBlank() ? date : "-");
                    }
                }
            } catch (Exception e) {
                log.debug("No active session for user '{}': {}", user.getUserId(), e.getMessage());
            }

            entries.add(builder.build());
        }

        return entries;
    }
}
