package com.sdc.server.dao;

import com.sdc.server.tx.TransactionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Statement;

public class DbBootstrap {

    private static final Logger log = LoggerFactory.getLogger(DbBootstrap.class);

    private final TransactionManager tx;

    public DbBootstrap(TransactionManager tx) {
        this.tx = tx;
    }

    public void init() {
        try {
            tx.begin();

            try (Statement st = tx.connection().createStatement()) {

                // 1. ВИМКНУТИ перевірку зовнішніх ключів (H2)
                st.execute("SET REFERENTIAL_INTEGRITY FALSE");

                // 2. Виконати schema.sql (DROP + CREATE)
                String schema = SqlUtil.resourceToString("schema.sql");
                for (String sql : schema.split(";\s*\n")) {
                    String s = sql.trim();
                    if (!s.isBlank()) {
                        st.execute(s);
                    }
                }

                // 3. УВІМКНУТИ перевірку зовнішніх ключів
                st.execute("SET REFERENTIAL_INTEGRITY TRUE");

                // 4. Заповнити початкові дані
                String seed = SqlUtil.resourceToString("seed.sql");
                for (String sql : seed.split(";\s*\n")) {
                    String s = sql.trim();
                    if (!s.isBlank()) {
                        st.execute(s);
                    }
                }
            }

            tx.commit();
            log.info("DB initialized successfully (schema + seed).");

        } catch (Exception e) {
            tx.rollbackQuietly();
            log.error("DB initialization failed", e);
            throw new RuntimeException("DB init failed", e);
        }
    }
}
