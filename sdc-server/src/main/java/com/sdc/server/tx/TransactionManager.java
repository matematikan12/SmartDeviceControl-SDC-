package com.sdc.server.tx;

import java.sql.Connection;
import java.sql.SQLException;

public class TransactionManager {
    private final Db db;
    private final ThreadLocal<Connection> txConn = new ThreadLocal<>();

    public TransactionManager(Db db) {
        this.db = db;
    }

    public void begin() throws SQLException {
        Connection c = db.getConnection();
        c.setAutoCommit(false);
        txConn.set(c);
    }

    public Connection connection() throws SQLException {
        Connection c = txConn.get();
        if (c == null) {
            // fallback for read-only non-tx operations
            return db.getConnection();
        }
        return c;
    }

    public void commit() throws SQLException {
        Connection c = txConn.get();
        if (c != null) {
            c.commit();
            c.close();
            txConn.remove();
        }
    }

    public void rollbackQuietly() {
        Connection c = txConn.get();
        if (c != null) {
            try { c.rollback(); } catch (Exception ignored) {}
            try { c.close(); } catch (Exception ignored) {}
            txConn.remove();
        }
    }
}