package Tourism;

import java.sql.*;
import java.util.*;

class HotelBookingSystem {
    static Connection con;
    static String currentUserMobile;

    //----------------------------------------------------------------------------------------------------------------------
    public static void startHotelBooking(Scanner sc, String userMob, String userName) throws Exception {
        currentUserMobile = userMob;
        String userName1 = userName;
        con = dbc.getConnection();

        int ch;
        do {
            System.out.println("\n------ HOTEL BOOKING ------");
            System.out.println("1. List Hotels");
            System.out.println("2. Book Hotel");
            System.out.println("3. View My Bookings");
            System.out.println("4. Back To Main Menu");
            System.out.print("Enter your choice: ");
            ch = sc.nextInt();
            sc.nextLine();

            switch (ch) {
                case 1:
                    listHotelDetails(sc);
                    break;
                case 2:
                    bookHotel(sc, userName1);
                    break;
                case 3:
                    viewMyBookings();
                    break;
                case 4:
                    System.out.println("Returning to main menu...");
                    break;
                default:
                    System.out.println("Please Enter A Valid Choice");
                    break;
            }
        } while (ch != 4);
    }

    //----------------------------------------------------------------------------------------------------------------------
    static void listHotelDetails(Scanner sc) throws Exception {
        System.out.print("Enter a City (Delhi, Ahmedabad, Mumbai, Bangalore): ");
        String city = sc.nextLine();
        String sql = "SELECT * FROM hotel WHERE city = ?";
        PreparedStatement pst = con.prepareStatement(sql);
        pst.setString(1, city);

        ResultSet rs = pst.executeQuery();
        boolean h_available = false;
        System.out.println("\n--- Hotels in " + city + " ---");
        while (rs.next()) {
            h_available = true;
            System.out.println("Hotel name: " + rs.getString("h_name"));
            System.out.println("Location: " + rs.getString("location"));
            System.out.println("Price For 1 Day/Night: " + rs.getDouble("price"));
            System.out.println("Rating: " + rs.getDouble("rating"));
            System.out.println("Available Rooms: " + rs.getInt("available_rooms"));
            System.out.println("------------------------------------------------------------");
        }
        if (!h_available) {
            System.out.println("No hotels are available in this city.");
        }
    }

    //----------------------------------------------------------------------------------------------------------------------
    static void bookHotel(Scanner sc, String userName1) throws Exception {
        System.out.print("Enter a City to book a hotel in (Delhi, Ahmedabad, Mumbai, Bangalore): ");
        String city = sc.nextLine();

        String sql = "SELECT * FROM hotel WHERE city = ?";
        PreparedStatement pst = con.prepareStatement(sql);
        pst.setString(1, city);

        ResultSet rs = pst.executeQuery();
        boolean h_available = false;
        System.out.println("\n--- Available Hotels ---");
        while (rs.next()) {
            h_available = true;
            System.out.println("Hotel Name: " + rs.getString("h_name"));
            System.out.println("Price For 1 Day/Night: " + rs.getDouble("price"));
            System.out.println("Available Rooms: " + rs.getInt("available_rooms"));
            System.out.println("-------------------------------------------------------------");
        }

        if (h_available) {
            String hotel_name;
            while (true) {
                System.out.print("Enter the Hotel Name you would like to stay in: ");
                hotel_name = sc.nextLine().trim();


                String checkSql = "SELECT * FROM hotel WHERE city = ? AND h_name = ?";
                PreparedStatement checkPst = con.prepareStatement(checkSql);
                checkPst.setString(1, city);
                checkPst.setString(2, hotel_name);
                ResultSet checkRs = checkPst.executeQuery();

                if (checkRs.next()) {
                    break;
                } else {
                    System.out.println("Invalid hotel name. Please select from the list above.");
                }
            }

            String paymentMethod = payment.paymentMethod(sc);
            if (paymentMethod == null) {
                System.out.println("Booking cancelled as payment was aborted.");
                return;
            }

            String sql2 = "INSERT INTO booking(name,mob_no, city, hotel_name, payment_method) VALUES(?,?,?,?,?)";
            PreparedStatement pst1 = con.prepareStatement(sql2);
            pst1.setString(1, userName1);
            pst1.setString(2, currentUserMobile);
            pst1.setString(3, city);
            pst1.setString(4, hotel_name);
            pst1.setString(5, paymentMethod);
            pst1.executeUpdate();
            System.out.println("Booking Successful!");

            String sql4 = "UPDATE hotel SET available_rooms = available_rooms - 1 WHERE h_name = ?";
            PreparedStatement pst3 = con.prepareStatement(sql4);
            pst3.setString(1, hotel_name);
            pst3.executeUpdate();

        } else {
            System.out.println("Hotels are not available in the selected city.");
        }
    }

    //----------------------------------------------------------------------------------------------------------------------
    static void viewMyBookings() throws Exception {
        String sql5 = "SELECT * FROM booking WHERE mob_no = ?";
        PreparedStatement pst4 = con.prepareStatement(sql5);
        pst4.setString(1, currentUserMobile);
        ResultSet rs = pst4.executeQuery();

        boolean found = false;
        System.out.println("\n--- Your Hotel Bookings ---");
        while (rs.next()) {
            found = true;
            System.out.println("Booking ID is: " + rs.getInt("id"));
            System.out.println("City: " + rs.getString("city"));
            System.out.println("Hotel Name: " + rs.getString("hotel_name"));
            System.out.println("Paid Via: " + rs.getString("payment_method"));
            System.out.println("---------------------------");
        }
        if (!found) {
            System.out.println("No hotel bookings found for your mobile number.");
        }
    }
}