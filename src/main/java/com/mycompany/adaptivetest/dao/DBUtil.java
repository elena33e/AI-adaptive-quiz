package com.mycompany.adaptivetest.dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.io.File;

public class DBUtil {
    private static final HikariDataSource dataSource;

    static {
        HikariConfig config = new HikariConfig();

        // Calea către baza de date va fi un fișier în folderul proiectului tău
        
        String dbPath = "C:\\Users\\elena\\OneDrive\\Documente\\NetBeansProjects\\AdaptiveTest\\adaptive_test.db";
        config.setJdbcUrl("jdbc:sqlite:" + dbPath);
        config.setDriverClassName("org.sqlite.JDBC");

        config.setPoolName("SQLitePool");
        config.setMaximumPoolSize(5); 

        dataSource = new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    private DBUtil() {
    }
}