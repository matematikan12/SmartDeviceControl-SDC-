package com.sdc.server.mq;

import com.sdc.server.model.Command;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class CommandQueue {
    private final BlockingQueue<Command> q = new LinkedBlockingQueue<>();

    public void enqueue(Command c) {
        q.add(c);
    }

    public Command take() throws InterruptedException {
        return q.take();
    }
}