package com.ltc.weatherservice;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class WeatherService {

    private final Map<String, String> cache = new HashMap<>();
    private final CircuitBreaker circuitBreaker;

    public WeatherService() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
                .slidingWindowSize(5)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofSeconds(5))
                .build();

        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(config);
        this.circuitBreaker = registry.circuitBreaker("weatherCB");
    }

    public String getWeather(String city) {
        Supplier<String> decoratedSupplier = CircuitBreaker.decorateSupplier(circuitBreaker, () -> simulateExternalApi(city));

        try {
            String result = decoratedSupplier.get();
            cache.put(city, result); 
            return result;
        } catch (Exception e) {
            return fallbackGetWeather(city, e);
        }
    }

    private String simulateExternalApi(String city) {
        if (Math.random() < 0.6) {
            throw new RuntimeException("XƏTA — API cavab vermir");
        }
        return city + ": 28°C";
    }


    private String fallbackGetWeather(String city, Throwable t) {
        if (cache.containsKey(city)) {
            return cache.get(city) + " (cache)";
        }

        if (t instanceof CallNotPermittedException) {
            return "Məlumat əlçatan deyil";
        }

        return t.getMessage();
    }

    public String getCircuitBreakerState() {
        return circuitBreaker.getState().toString();
    }

    public static void main(String[] args) throws InterruptedException {
        WeatherService weatherService = new WeatherService();



        for (int i = 1; i <= 10; i++) {
            String result = weatherService.getWeather("Bakı");
            String state = weatherService.getCircuitBreakerState();

            System.out.printf("Sorğu %d: %s  [CB: %s]%n", i, result, state);
            Thread.sleep(1200);
        }
    }
}