package com.archguard.fixtures;

public class CycleB {

    public void ping() {
        new CycleA().pong();
    }
}
