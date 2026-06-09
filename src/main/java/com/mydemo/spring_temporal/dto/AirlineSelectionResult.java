package com.mydemo.spring_temporal.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AirlineSelectionResult {

    private String selectedAirline;
    private boolean timedOut;
    public boolean isSelected() {
        return selectedAirline != null && !timedOut;
    }
}