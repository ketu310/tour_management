package Tourism;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
//----------------------------------------------------------------------------------------------------------------------
public class bookingHandler {

    public static List<String> getTourBookings(String userMob) {
        List<String> bookings = new ArrayList<>();
        String sql = "SELECT b.booking_id, d.name, d.location, b.booking_date, b.payment_method, d.price, b.status " +
                "FROM bookings b " +
                "JOIN destinations d ON b.destination_id = d.id " +
                "WHERE b.user_mobile = ? AND b.status = 'booked' " +
                "ORDER BY b.booking_id DESC";

        try (Connection con = dbc.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, userMob);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    int bookingId = rs.getInt("booking_id");
                    String name = rs.getString("name");
                    String location = rs.getString("location");
                    String date = rs.getString("booking_date");
                    String method = rs.getString("payment_method");
                    double price = rs.getDouble("price");
                    String status = rs.getString("status");

                    bookings.add("[#" + bookingId + "] " + name + " - " + location + " | Date: " + date + " | Paid via: "
                            + method + " | Rs." + String.format("%.2f", price) + " | Status: " + status.toUpperCase());
                }
            }
        } catch (Exception e) {
            System.out.println("Error: Could not fetch tour bookings from the database.");
            e.printStackTrace();
        }
        return bookings;
    }

//----------------------------------------------------------------------------------------------------------------------

    public static boolean cancelTourBooking(int bookingId, String userMob) {
        String sql = "UPDATE bookings SET status = 'cancelled' WHERE booking_id = ? AND user_mobile = ? AND status = 'booked'";
        try (Connection con = dbc.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, bookingId);
            pst.setString(2, userMob);

            int rowsAffected = pst.executeUpdate();

            return rowsAffected > 0;

        } catch (Exception e) {
            System.out.println("Error: Could not cancel booking due to a database issue.");
            e.printStackTrace();
            return false;
        }
    }

//----------------------------------------------------------------------------------------------------------------------

    public static List<String> getFlightBookings(String userMob) {
        List<String> bookings = new ArrayList<>();
        String sql = "SELECT b.book_id, f.source, f.destination, b.payment_method, b.book_date " +
                "FROM bookFlight b JOIN flight f ON b.flight_number = f.flight_number " +
                "WHERE b.user_mobile = ?";

        try (Connection con = dbc.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, userMob);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                bookings.add("[FLIGHT #" + rs.getInt("book_id") + "] " + rs.getString("source") +
                        " to " + rs.getString("destination") + " | Paid via: " + rs.getString("payment_method")
                        + " | Date: " + rs.getDate("book_date"));
            }
        } catch (Exception e) {
            System.out.println("Error: Could not fetch flight bookings.");
            e.printStackTrace();
        }
        return bookings;
    }

//----------------------------------------------------------------------------------------------------------------------

    public static List<String> getTrainBookings(String userMob) {
        List<String> bookings = new ArrayList<>();
        String sql = "SELECT b.book_id, t.source, t.destination, b.payment_method, b.book_date " +
                "FROM bookTrain b JOIN train t ON b.train_number = t.train_number " +
                "WHERE b.user_mobile = ?";

        try (Connection con = dbc.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, userMob);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                bookings.add("[TRAIN #" + rs.getInt("book_id") + "] " + rs.getString("source")
                        + " to " + rs.getString("destination") + " | Paid via: " + rs.getString("payment_method")
                        + " | Date: " + rs.getDate("book_date"));
            }
        } catch (Exception e) {
            System.out.println("Error: Could not fetch train bookings.");
            e.printStackTrace();
        }
        return bookings;
    }

//----------------------------------------------------------------------------------------------------------------------

    public static List<String> getHotelBookings(String userMob) {
        List<String> bookings = new ArrayList<>();
        String sql = "SELECT * FROM booking WHERE mob_no= ?";

        try (Connection con = dbc.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, userMob);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                bookings.add("[HOTEL #" + rs.getInt("id") + "] " + rs.getString("hotel_name")
                        + ", " + rs.getString("city") + " | Paid via: " + rs.getString("payment_method")
                        + " | Date: " + rs.getTimestamp("booking_date"));
            }
        } catch (Exception e) {
            System.out.println("Error: Could not fetch hotel bookings.");
            e.printStackTrace();
        }
        return bookings;
    }
}
//----------------------------------------------------------------------------------------------------------------------

