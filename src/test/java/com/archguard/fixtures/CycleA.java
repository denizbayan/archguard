package com.archguard.fixtures;

public class CycleA {

    public void start() {
        new CycleB().ping();
    }

    public void pong() {
        // Endpoint of the cycle
    }
}
