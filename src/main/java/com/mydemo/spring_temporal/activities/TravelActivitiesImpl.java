package com.mydemo.spring_temporal.activities;

import com.mydemo.spring_temporal.dto.TravelRequest;
import com.mydemo.spring_temporal.repository.BookingProgressRepository;
import com.mydemo.spring_temporal.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TravelActivitiesImpl implements TravelActivities {

    public TravelActivitiesImpl(UserRepository userRepository, BookingProgressRepository progressRepository) {
    }

    @Override
    public void bookFlight(TravelRequest travelRequest) {
        log.info("Flight booked for user: {} to destination: {} on date: {}",
                travelRequest.getUserId(),
                travelRequest.getDestination(),
                travelRequest.getTravelDate());

    }

    @Override
    public void cancelFlight(TravelRequest travelRequest) {
        log.info("Cancelling flight for user {} because of failure",
                travelRequest.getUserId());
    }

    @Override
    public void bookHotel(TravelRequest travelRequest) {
        log.info("Hotel booked for user: {} at destination: {} on date: {}",
                travelRequest.getUserId(),
                travelRequest.getDestination(),
                travelRequest.getTravelDate());
    }

    @Override
    public void cancelHotel(TravelRequest travelRequest) {
        log.info("Cancelling hotel for user {} because of failure",
                travelRequest.getUserId());
    }

    @Override
    public void arrangeTransport(TravelRequest travelRequest) {

        log.info("Transport arranged for user: {} at destination: {} on date: {}",
                travelRequest.getUserId(),
                travelRequest.getDestination(),
                travelRequest.getTravelDate());

        //failure scenario
//        throw new RuntimeException("Simulated transport arrangement failure!");
    }

    @Override
    public void cancelTransport(TravelRequest travelRequest) {
        log.info("Cancelling transport for user {}",
                travelRequest.getUserId());
    }

    @Override
    public void cancelBooking(TravelRequest travelRequest) {
        log.info("Cancelling booking for user: {} at destination: {} on date: {}",
                travelRequest.getUserId(),
                travelRequest.getDestination(),
                travelRequest.getTravelDate());
    }

    @Override
    public void confirmBooking(TravelRequest travelRequest) {
        log.info("Booking confirmed for user: {} at destination: {} on date: {}",
                travelRequest.getUserId(),
                travelRequest.getDestination(),
                travelRequest.getTravelDate());
    }
}