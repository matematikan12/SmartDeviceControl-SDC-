package com.sdc.server.mq;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {
    private final AtomicInteger seq;

    public IdGenerator(int start) {
        this.seq = new AtomicInteger(start);
    }

    public int nextId() {
        return seq.incrementAndGet();
    }
}