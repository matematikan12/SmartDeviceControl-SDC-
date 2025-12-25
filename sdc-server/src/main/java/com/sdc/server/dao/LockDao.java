package com.sdc.server.dao;

import com.sdc.server.model.LockLease;
import com.sdc.server.tx.TransactionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LockDao {
    private final TransactionManager tx;

    public LockDao(TransactionManager tx) {
        this.tx = tx;
    }

    public LockLease findValidDeviceLock(int deviceId, long now) throws Exception {
        String sql = "SELECT lockId,resourceType,resourceId,ownerSessionId,lockToken,expiresAt FROM LockLease " +
                "WHERE resourceType='DEVICE' AND resourceId=? AND expiresAt>?";
        try (PreparedStatement ps = tx.connection().prepareStatement(sql)) {
            ps.setString(1, String.valueOf(deviceId));
            ps.setLong(2, now);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                LockLease l = new LockLease();
                l.lockId = rs.getInt("lockId");
                l.resourceType = rs.getString("resourceType");
                l.resourceId = rs.getString("resourceId");
                l.ownerSessionId = rs.getString("ownerSessionId");
                l.lockToken = rs.getString("lockToken");
                l.expiresAt = rs.getLong("expiresAt");
                return l;
            }
        }
    }

    public void insert(LockLease l) throws Exception {
        String sql = "INSERT INTO LockLease(lockId,resourceType,resourceId,ownerSessionId,lockToken,expiresAt) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = tx.connection().prepareStatement(sql)) {
            ps.setInt(1, l.lockId);
            ps.setString(2, l.resourceType);
            ps.setString(3, l.resourceId);
            ps.setString(4, l.ownerSessionId);
            ps.setString(5, l.lockToken);
            ps.setLong(6, l.expiresAt);
            ps.executeUpdate();
        }
    }

    public boolean deleteByToken(String token) throws Exception {
        String sql = "DELETE FROM LockLease WHERE lockToken=?";
        try (PreparedStatement ps = tx.connection().prepareStatement(sql)) {
            ps.setString(1, token);
            return ps.executeUpdate() > 0;
        }
    }
}