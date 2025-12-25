package com.sdc.server.dao;

import com.sdc.server.model.Device;
import com.sdc.server.tx.TransactionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DeviceDao {
    private final TransactionManager tx;

    public DeviceDao(TransactionManager tx) {
        this.tx = tx;
    }

    public Device findById(int deviceId) throws Exception {
        String sql = "SELECT deviceId,name,type,zoneId,lastState,lastSeenAt,isActive FROM Device WHERE deviceId=?";
        try (PreparedStatement ps = tx.connection().prepareStatement(sql)) {
            ps.setInt(1, deviceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Device d = new Device();
                d.deviceId = rs.getInt("deviceId");
                d.name = rs.getString("name");
                d.type = rs.getString("type");
                d.zoneId = rs.getString("zoneId");
                d.lastState = rs.getString("lastState");
                d.lastSeenAt = rs.getLong("lastSeenAt");
                d.isActive = rs.getBoolean("isActive");
                return d;
            }
        }
    }

    public void updateState(int deviceId, String newState, long ts) throws Exception {
        String sql = "UPDATE Device SET lastState=?, lastSeenAt=? WHERE deviceId=?";
        try (PreparedStatement ps = tx.connection().prepareStatement(sql)) {
            ps.setString(1, newState);
            ps.setLong(2, ts);
            ps.setInt(3, deviceId);
            ps.executeUpdate();
        }
    }
}