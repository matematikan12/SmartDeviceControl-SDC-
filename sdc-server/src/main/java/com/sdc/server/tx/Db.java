package com.sdc.server.tx;

import org.h2.jdbcx.JdbcDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class Db {
    private final DataSource ds;

    public Db(String jdbcUrl) {
        JdbcDataSource h2 = new JdbcDataSource();
        h2.setURL(jdbcUrl);
        h2.setUser("sa");
        h2.setPassword("");
        this.ds = h2;
    }

    public Connection getConnection() throws SQLException {
        return ds.getConnection();
    }
}