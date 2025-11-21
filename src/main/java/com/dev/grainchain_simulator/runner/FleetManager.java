package com.dev.grainchain_simulator.runner;

import com.dev.grainchain_simulator.model.VirtualTruck;
import com.dev.grainchain_simulator.service.DataSender;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;

@Component
public class FleetManager implements CommandLineRunner {

    private final DataSender dataSender;

    public FleetManager(DataSender dataSender) {
        this.dataSender = dataSender;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("🚀 Starting Fleet Simulation...");

        // --- THE JAVA 21 MAGIC ---
        // VirtualThreadPerTaskExecutor handles thousands of threads with minimal RAM.
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {

            // 1. Spin up 50 "Healthy" trucks
            for (int i = 0; i < 50; i++) {
                VirtualTruck truck = new VirtualTruck(
                        "TRUCK-" + i,
                        "ROUTE-A",
                        6.9271, 79.8612, // Colombo
                        -5.0,
                        false, // Healthy
                        dataSender
                );
                executor.submit(truck);
            }

            // 2. Spin up 5 "Broken" trucks (To test alerts later)
            for (int i = 50; i < 55; i++) {
                VirtualTruck badTruck = new VirtualTruck(
                        "BAD-TRUCK-" + i,
                        "ROUTE-B",
                        6.9271, 79.8612,
                        -4.0,
                        true, // FAILING COOLING SYSTEM
                        dataSender
                );
                executor.submit(badTruck);
            }

            System.out.println("✅ FLEET LAUNCHED: 55 Trucks are now live on Virtual Threads!");

            // Keep the main thread alive so the virtual threads don't die immediately
            // In a real server, Spring keeps this alive, but for CLI we wait.
            Thread.currentThread().join();
        }
    }
}