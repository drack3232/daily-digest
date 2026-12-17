package com.dailydigest.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)

 public record WeatherResponse( Weather current
) {
 @JsonIgnoreProperties(ignoreUnknown = true)
 public record Weather(
         @JsonProperty("temperature_2m")
         double temperature,
                @JsonProperty("weather_code")
                      int weatherCode){

}
}
