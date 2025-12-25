package com.sdc.server.dao;

import com.sdc.server.model.CommandResult;
import com.sdc.server.tx.TransactionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CommandResultDao {
    private final TransactionManager tx;

    public CommandResultDao(TransactionManager tx) {
        this.tx = tx;
    }

    public void insert(CommandResult r) throws Exception {
        String sql = "INSERT INTO CommandResult(resultId,commandId,executedAt,resultCode,resultMessage,deviceStateAfter) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = tx.connection().prepareStatement(sql)) {
            ps.setInt(1, r.resultId);
            ps.setInt(2, r.commandId);
            ps.setLong(3, r.executedAt);
            ps.setString(4, r.resultCode);
            ps.setString(5, r.resultMessage);
            ps.setString(6, r.deviceStateAfter);
            ps.executeUpdate();
        }
    }

    public CommandResult findByCommandId(int commandId) throws Exception {
        String sql = "SELECT resultId,commandId,executedAt,resultCode,resultMessage,deviceStateAfter FROM CommandResult WHERE commandId=?";
        try (PreparedStatement ps = tx.connection().prepareStatement(sql)) {
            ps.setInt(1, commandId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                CommandResult r = new CommandResult();
                r.resultId = rs.getInt("resultId");
                r.commandId = rs.getInt("commandId");
                r.executedAt = rs.getLong("executedAt");
                r.resultCode = rs.getString("resultCode");
                r.resultMessage = rs.getString("resultMessage");
                r.deviceStateAfter = rs.getString("deviceStateAfter");
                return r;
            }
        }
    }
}