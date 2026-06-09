package com.ltc.weatherservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


public class WeatherServiceApplication {

    public static void main(String[] args) {
        WeatherService  weatherService = new WeatherService();
        weatherService.getWeather("Baku");
        weatherService.getWeather("Baku");
        weatherService.getWeather("Baku");
        weatherService.getWeather("Baku");
    }

}
