package com.dev.grainchain_simulator.model;


import com.dev.grainchain_simulator.service.DataSender;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Duration;

@Data
@AllArgsConstructor
public class VirtualTruck implements Runnable {

    private String truckId;
    private String routeId;
    private double currentLat;
    private double currentLon;
    private double currentTemp;
    private boolean isCoolingSystemFailing;

    private final DataSender dataSender;

    @Override
    public void run() {
        while (true) {
            try {
                // 1. Simulate Physics (Move and change temp)
                updateState();

                // 2. Send Data via the strategy provided
                dataSender.send(this);

                // 3. Sleep for random time (5-6 seconds) to create "Jitter"
                long jitter = (long)(Math.random() * 1000);
                Thread.sleep(Duration.ofSeconds(5).toMillis() + jitter);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void updateState() {
        // PHYSICS 1: Move the truck slightly (approx 1km hops)
        this.currentLat += (Math.random() - 0.5) * 0.001;
        this.currentLon += (Math.random() - 0.5) * 0.001;

        // PHYSICS 2: Temperature Fluctuation
        if (isCoolingSystemFailing) {
            // If broken, temp rises fast
            this.currentTemp += 0.5;
        } else {
            // If working, temp fluctuates naturally around -5.0
            // Random walk: Current +/- 0.2
            double fluctuation = (Math.random() - 0.5) * 0.4;
            this.currentTemp += fluctuation;

            // Thermostat logic: self-correct if it drifts too far
            if (this.currentTemp < -6.0) this.currentTemp += 0.1;
            if (this.currentTemp > -4.0) this.currentTemp -= 0.1;
        }
    }
}