package com.apisentinel.automation.utils;

import com.apisentinel.automation.config.TestConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public final class DbHelper {

    private DbHelper() {}

    public static Connection openConnection() throws SQLException {
        return DriverManager.getConnection(
                TestConfig.dbUrl(),
                TestConfig.dbUsername(),
                TestConfig.dbPassword()
        );
    }

    public static boolean isReachable() {
        if (!TestConfig.dbEnabled()) {
            return false;
        }
        try (Connection conn = openConnection()) {
            return conn.isValid(2);
        } catch (SQLException ex) {
            return false;
        }
    }

    public static Map<String, Object> findEmployeeById(Connection conn, long id) throws SQLException {
        String sql = "SELECT id, first_name, last_name, email, phone, job_title, salary, status, department_id " +
                "FROM employees WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new HashMap<>();
                row.put("id", rs.getLong("id"));
                row.put("first_name", rs.getString("first_name"));
                row.put("last_name", rs.getString("last_name"));
                row.put("email", rs.getString("email"));
                row.put("phone", rs.getString("phone"));
                row.put("job_title", rs.getString("job_title"));
                row.put("salary", rs.getBigDecimal("salary"));
                row.put("status", rs.getString("status"));
                row.put("department_id", rs.getLong("department_id"));
                return row;
            }
        }
    }

    public static int countScalar(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
