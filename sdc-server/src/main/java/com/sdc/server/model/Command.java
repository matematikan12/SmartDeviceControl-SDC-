package com.sdc.server.model;

public class Command {
    public int commandId;
    public int deviceId;
    public String commandType;
    public String payload;
    public String status; // NEW/QUEUED/IN_PROGRESS/DONE/FAILED
    public long createdAt;
    public String createdBy;
    public String correlationId;
    public String replyToAddress;
    public long lastUpdatedAt;
}