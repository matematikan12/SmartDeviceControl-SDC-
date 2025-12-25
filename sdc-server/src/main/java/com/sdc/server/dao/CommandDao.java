package com.sdc.server.dao;

import com.sdc.server.model.Command;
import com.sdc.server.tx.TransactionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CommandDao {
    private final TransactionManager tx;

    public CommandDao(TransactionManager tx) {
        this.tx = tx;
    }

    public void insert(Command c) throws Exception {
        String sql = "INSERT INTO Command(commandId,deviceId,commandType,payload,status,createdAt,createdBy,correlationId,replyToAddress,lastUpdatedAt) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = tx.connection().prepareStatement(sql)) {
            ps.setInt(1, c.commandId);
            ps.setInt(2, c.deviceId);
            ps.setString(3, c.commandType);
            ps.setString(4, c.payload);
            ps.setString(5, c.status);
            ps.setLong(6, c.createdAt);
            ps.setString(7, c.createdBy);
            ps.setString(8, c.correlationId);
            ps.setString(9, c.replyToAddress);
            ps.setLong(10, c.lastUpdatedAt);
            ps.executeUpdate();
        }
    }

    public Command findById(int commandId) throws Exception {
        String sql = "SELECT commandId,deviceId,commandType,payload,status,createdAt,createdBy,correlationId,replyToAddress,lastUpdatedAt " +
                "FROM Command WHERE commandId=?";
        try (PreparedStatement ps = tx.connection().prepareStatement(sql)) {
            ps.setInt(1, commandId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Command c = new Command();
                c.commandId = rs.getInt("commandId");
                c.deviceId = rs.getInt("deviceId");
                c.commandType = rs.getString("commandType");
                c.payload = rs.getString("payload");
                c.status = rs.getString("status");
                c.createdAt = rs.getLong("createdAt");
                c.createdBy = rs.getString("createdBy");
                c.correlationId = rs.getString("correlationId");
                c.replyToAddress = rs.getString("replyToAddress");
                c.lastUpdatedAt = rs.getLong("lastUpdatedAt");
                return c;
            }
        }
    }

    public void updateStatus(int commandId, String status, long ts) throws Exception {
        String sql = "UPDATE Command SET status=?, lastUpdatedAt=? WHERE commandId=?";
        try (PreparedStatement ps = tx.connection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, ts);
            ps.setInt(3, commandId);
            ps.executeUpdate();
        }
    }
}