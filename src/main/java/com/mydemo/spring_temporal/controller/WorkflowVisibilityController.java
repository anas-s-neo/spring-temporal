package com.mydemo.spring_temporal.controller;

import com.mydemo.spring_temporal.dto.WorkflowVisibilityEntry;
import io.temporal.api.common.v1.Payload;
import io.temporal.api.enums.v1.WorkflowExecutionStatus;
import io.temporal.api.workflow.v1.WorkflowExecutionInfo;
import io.temporal.api.workflowservice.v1.ListWorkflowExecutionsRequest;
import io.temporal.api.workflowservice.v1.ListWorkflowExecutionsResponse;
import io.temporal.serviceclient.WorkflowServiceStubs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workflows")
@RequiredArgsConstructor
@Slf4j
public class WorkflowVisibilityController {

    private final WorkflowServiceStubs serviceStubs;

    private static final String NAMESPACE = "default";
    private static final DateTimeFormatter FMT = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(ZoneId.systemDefault());

    @GetMapping
    public ResponseEntity<List<WorkflowVisibilityEntry>> listWorkflows(
            @RequestParam(defaultValue = "WorkflowType = \"TravelWorkflow\"") String query) {

        List<WorkflowVisibilityEntry> results = new ArrayList<>();

        try {
            ListWorkflowExecutionsRequest request = ListWorkflowExecutionsRequest.newBuilder()
                    .setNamespace(NAMESPACE)
                    .setQuery(query)
                    .setPageSize(100)
                    .build();

            ListWorkflowExecutionsResponse response =
                    serviceStubs.blockingStub().listWorkflowExecutions(request);

            for (WorkflowExecutionInfo info : response.getExecutionsList()) {
                Map<String, Payload> attrs = info.getSearchAttributes().getIndexedFieldsMap();

                WorkflowVisibilityEntry entry = WorkflowVisibilityEntry.builder()
                        .workflowId(info.getExecution().getWorkflowId())
                        .runId(info.getExecution().getRunId())
                        .status(humanStatus(info.getStatus()))
                        .startTime(formatTimestamp(info.getStartTime().getSeconds()))
                        .closeTime(info.hasCloseTime()
                                ? formatTimestamp(info.getCloseTime().getSeconds())
                                : "-")
                        .userId(extractString(attrs, "userId"))
                        .bookingState(extractString(attrs, "bookingState"))
                        .userDetails(extractString(attrs, "userDetails"))
                        .randomId(extractString(attrs, "randomId"))
                        .build();

                results.add(entry);
            }

        } catch (Exception e) {
            log.error("Failed to list workflow executions from Temporal visibility store", e);
        }

        return ResponseEntity.ok(results);
    }

    private String extractString(Map<String, Payload> attrs, String key) {
        if (attrs == null || !attrs.containsKey(key)) return "-";
        String raw = attrs.get(key).getData().toStringUtf8();
        if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
            return raw.substring(1, raw.length() - 1);
        }
        return raw.isBlank() ? "-" : raw;
    }

    private String formatTimestamp(long epochSeconds) {
        if (epochSeconds == 0) return "-";
        return FMT.format(Instant.ofEpochSecond(epochSeconds));
    }

    private String humanStatus(WorkflowExecutionStatus status) {
        return switch (status) {
            case WORKFLOW_EXECUTION_STATUS_RUNNING           -> "RUNNING";
            case WORKFLOW_EXECUTION_STATUS_COMPLETED         -> "COMPLETED";
            case WORKFLOW_EXECUTION_STATUS_FAILED            -> "FAILED";
            case WORKFLOW_EXECUTION_STATUS_CANCELED          -> "CANCELLED";
            case WORKFLOW_EXECUTION_STATUS_TERMINATED        -> "TERMINATED";
            case WORKFLOW_EXECUTION_STATUS_CONTINUED_AS_NEW  -> "CONTINUED";
            case WORKFLOW_EXECUTION_STATUS_TIMED_OUT         -> "TIMED_OUT";
            default                                          -> status.name();
        };
    }
}
