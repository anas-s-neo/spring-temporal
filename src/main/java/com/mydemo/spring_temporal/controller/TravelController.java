package com.mydemo.spring_temporal.controller;

import com.mydemo.spring_temporal.dto.ActionType;
import com.mydemo.spring_temporal.dto.TravelCommand;
import com.mydemo.spring_temporal.starter.TravelBookingWorkflowStarter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/travel")
public class TravelController {

    private final TravelBookingWorkflowStarter starter;

    public TravelController(TravelBookingWorkflowStarter starter) {
        this.starter = starter;
    }

    @PostMapping
    public ResponseEntity< ?> handleTravelAction(@RequestBody TravelCommand command) {
        if (command.getType() == null) {
            command.setType(ActionType.START);
        }
        return ResponseEntity.ok(starter.execute(command));
    }
}