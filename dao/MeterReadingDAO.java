package dao;

import model.MeterReading;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * DAO Pattern demonstrating Database abstraction and exception handling.
 */
public class MeterReadingDAO {

    public boolean insertReading(Connection conn, MeterReading reading) {
        String sql = "INSERT INTO meter_readings (meter_id, extraction_volume, reading_timestamp) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, reading.getMeterId());
            pstmt.setDouble(2, reading.getExtractionVolume());
            pstmt.setTimestamp(3, Timestamp.valueOf(reading.getTimestamp()));
            
            int rowsInserted = pstmt.executeUpdate();
            return rowsInserted > 0;
        } catch (SQLException e) {
            System.err.println("Database Exception: " + e.getMessage());
            return false;
        }
    }
}