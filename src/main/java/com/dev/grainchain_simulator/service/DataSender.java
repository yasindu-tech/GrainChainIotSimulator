package com.dev.grainchain_simulator.service;

import com.dev.grainchain_simulator.model.VirtualTruck;

public interface DataSender {
    void send(VirtualTruck truck);
}