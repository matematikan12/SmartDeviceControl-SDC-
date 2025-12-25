package com.sdc.server.model;

public class LockLease {
    public int lockId;
    public String resourceType; // DEVICE/ZONE
    public String resourceId;   // deviceId or zoneId
    public String ownerSessionId;
    public String lockToken;
    public long expiresAt;
}