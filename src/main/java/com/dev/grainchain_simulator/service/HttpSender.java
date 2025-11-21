package com.dev.grainchain_simulator.service;


import com.dev.grainchain_simulator.model.VirtualTruck;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@Service
@Profile("http") // This allows us to switch modes in application.properties
public class HttpSender implements DataSender {

    private final RestTemplate restTemplate = new RestTemplate();

    // Point this to your actual API (Component 2)
    private final String API_URL = "http://localhost:8080/api/ingest";

    @Override
    public void send(VirtualTruck truck) {
        try {
            Map<String, Object> payload = Map.of(
                    "truckId", truck.getTruckId(),
                    "temperature", truck.getCurrentTemp(),
                    "location", truck.getCurrentLat() + "," + truck.getCurrentLon(),
                    "timestamp", System.currentTimeMillis()
            );

            // In a real app, don't print every request, but for dev, it helps
            System.out.println("📤 Sending HTTP: " + truck.getTruckId());
            // sending logic commented out until you have a backend to catch it
            // restTemplate.postForEntity(API_URL, payload, Void.class);

        } catch (Exception e) {
            System.err.println("❌ Failed to send data: " + e.getMessage());
        }
    }
}