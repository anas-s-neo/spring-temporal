//package com.mydemo.spring_temporal.controller;
//
//import com.mydemo.spring_temporal.dto.*;
//import com.mydemo.spring_temporal.starter.TravelBookingWorkflowStarter;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/travel")
//public class TravelWorkflowController {
//
//    private final TravelBookingWorkflowStarter starter;
//
//    public TravelWorkflowController(TravelBookingWorkflowStarter starter) {
//        this.starter = starter;
//    }
//
//    @PostMapping("/signup")
//    public ResponseEntity<?> signUp(@RequestBody TravelCommand command) {
//        command.setType(ActionType.SIGNUP);
//        return ResponseEntity.ok(starter.handleCommand(command));
//    }
//
//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody TravelCommand command) {
//        command.setType(ActionType.LOGIN);
//        return ResponseEntity.ok(starter.handleCommand(command));
//    }
//
//    @PostMapping("/logout")
//    public ResponseEntity<String> logout(@RequestBody TravelCommand command) {
//        command.setType(ActionType.LOGOUT);
//        return ResponseEntity.ok((String) starter.handleCommand(command));
//    }
//
//    @PostMapping("/execute")
//    public ResponseEntity<?> execute(@RequestBody TravelCommand command) {
//        Object result = starter.handleCommand(command);
//        return ResponseEntity.ok(result);
//    }
//
//    @PostMapping("/resume/{userId}")
//    public ResponseEntity<String> resumeBooking(@PathVariable String userId) {
//        TravelCommand command = new TravelCommand();
//        command.setType(ActionType.RESUME);
//        command.setUserId(userId);
//        return ResponseEntity.ok((String) starter.handleCommand(command));
//    }
//
//}