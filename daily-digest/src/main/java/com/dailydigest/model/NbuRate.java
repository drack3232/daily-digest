package com.dailydigest.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NbuRate(
        String txt,
        String cc,
        Double rate
    
){}
