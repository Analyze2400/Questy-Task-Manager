package com.austin.taskdashboard.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CurrencyRepository {

    public int getBalance() throws SQLException {
        String sql = "SELECT amount FROM currency_balance WHERE id = 1";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            rs.next();
            return rs.getInt("amount");
        }
    }
}