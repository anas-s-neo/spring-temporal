package com.mydemo.spring_temporal.controller;

import com.mydemo.spring_temporal.dto.TravelCommand;
import com.mydemo.spring_temporal.starter.TravelBookingWorkflowStarter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/travel")
public class TravelWorkflowController {

    private final TravelBookingWorkflowStarter starter;

    public TravelWorkflowController(TravelBookingWorkflowStarter starter) {
        this.starter = starter;
    }

    @PostMapping("/execute")
    public ResponseEntity<String> execute(@RequestBody TravelCommand command) {
        starter.handleCommand(command);
        return ResponseEntity.ok("Action " + command.getType() + " processed for: " + command.getUserId());
    }
}