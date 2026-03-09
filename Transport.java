package Tourism;

import java.sql.*;
import java.util.*;

//----------------------------------------------------------------------------------------------------------------------
class Transport {
    static Connection con;
    static String currentUserMobile;

    public static void startTransportBooking(String userMob) throws Exception {
        con = dbc.getConnection();
        currentUserMobile = userMob;

        Statement st = con.createStatement();

        String trainTable = "CREATE TABLE IF NOT EXISTS train(" +
                "train_number INT PRIMARY KEY," +
                "source VARCHAR(100)," +
                "destination VARCHAR(100)," +
                "available_seats INT," +
                "price DECIMAL(10, 2))";
        st.executeUpdate(trainTable);

        String flightTable = "CREATE TABLE IF NOT EXISTS flight(" +
                "flight_number INT PRIMARY KEY," +
                "source VARCHAR(100)," +
                "destination VARCHAR(100)," +
                "available_seats INT," +
                "price DECIMAL(10, 2))";
        st.executeUpdate(flightTable);

        String bookTrain = "CREATE TABLE IF NOT EXISTS bookTrain(" +
                "book_id INT PRIMARY KEY AUTO_INCREMENT," +
                "train_number INT," +
                "seat_book INT," +
                "user_mobile VARCHAR(10)," +
                "payment_method VARCHAR(50)," +
                "book_date DATE)";
        st.executeUpdate(bookTrain);

        String bookFlight = "CREATE TABLE IF NOT EXISTS bookFlight(" +
                "book_id INT PRIMARY KEY AUTO_INCREMENT," +
                "flight_number INT," +
                "seat_book INT," +
                "user_mobile VARCHAR(10)," +
                "payment_method VARCHAR(50)," +
                "book_date DATE)";
        st.executeUpdate(bookFlight);

        Statement st1 = con.createStatement();

        ResultSet rsTrain = st1.executeQuery("SELECT COUNT(*) FROM train");
        rsTrain.next();
        if (rsTrain.getInt(1) == 0) {
            st1.executeUpdate("INSERT INTO train VALUES (101, 'Mumbai', 'Delhi', 100, 1250.00)");
            st1.executeUpdate("INSERT INTO train VALUES (102, 'Ahmedabad', 'Surat', 80, 450.50)");
            st1.executeUpdate("INSERT INTO train VALUES (103, 'Pune', 'Bangalore', 120, 1100.00)");
        }

        ResultSet rsFlight = st1.executeQuery("SELECT COUNT(*) FROM flight");
        rsFlight.next();
        if (rsFlight.getInt(1) == 0) {
            st1.executeUpdate("INSERT INTO flight VALUES (201, 'Mumbai', 'Dubai', 50, 8500.00)");
            st1.executeUpdate("INSERT INTO flight VALUES (202, 'Delhi', 'Singapore', 60, 15000.00)");
            st1.executeUpdate("INSERT INTO flight VALUES (203, 'Chennai', 'London', 40, 22000.00)");
        }

        Scanner sc = new Scanner(System.in);
        int choice;
        do {
            System.out.println("\nChoose Mode:");
            System.out.println("1. Flight Booking");
            System.out.println("2. Train Booking");
            System.out.println("3. Exit");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    flightMenu();
                    break;
                case 2:
                    trainMenu();
                    break;
            }
        } while (choice != 3);
    }

    //----------------------------------------------------------------------------------------------------------------------
    static void flightMenu() throws Exception {
        Scanner sc = new Scanner(System.in);
        int ch;
        do {
            System.out.println("\n--- Flight Booking Menu ---");
            System.out.println("1. View Available Flights");
            System.out.println("2. Book Flight");
            System.out.println("3. View My Flight Bookings");
            System.out.println("4. Back");
            ch = sc.nextInt();
            switch (ch) {
                case 1:
                    showFlights();
                    break;
                case 2:
                    bookFlight();
                    break;
                case 3:
                    viewFlightBooking();
                    break;
                default:
                    System.out.println("Please enter a valid number.");
            }
        } while (ch != 4);
    }

    //----------------------------------------------------------------------------------------------------------------------
    static void trainMenu() throws Exception {
        Scanner sc = new Scanner(System.in);
        int ch;
        do {
            System.out.println("\n--- Train Booking Menu ---");
            System.out.println("1. View Available Trains");
            System.out.println("2. Book Train");
            System.out.println("3. View My Train Bookings");
            System.out.println("4. Back");
            ch = sc.nextInt();
            switch (ch) {
                case 1:
                    showTrains();
                    break;
                case 2:
                    bookTrain();
                    break;
                case 3:
                    viewTrainBooking();
                    break;
            }
        } while (ch != 4);
    }

    //----------------------------------------------------------------------------------------------------------------------
    static void showFlights() throws Exception {
        System.out.println("\n--- Available Flights ---");
        ResultSet rs = con.createStatement().executeQuery("SELECT * FROM flight");
        while (rs.next()) {
            System.out.println("Flight No: " + rs.getInt(1) +
                    " | " + rs.getString(2) + " to " + rs.getString(3) +
                    " | Seats: " + rs.getInt(4) +
                    " | Price: Rs. " + rs.getDouble(5));
        }
    }

    //----------------------------------------------------------------------------------------------------------------------
    static void showTrains() throws Exception {
        System.out.println("\n--- Available Trains ---");
        ResultSet rs = con.createStatement().executeQuery("SELECT * FROM train");
        while (rs.next()) {
            System.out.println("Train No: " + rs.getInt(1) +
                    " | " + rs.getString(2) + " to " + rs.getString(3) +
                    " | Seats: " + rs.getInt(4) +
                    " | Price: Rs. " + rs.getDouble(5));
        }
    }

    //----------------------------------------------------------------------------------------------------------------------
    static void bookFlight() throws Exception {
        Scanner sc = new Scanner(System.in);

        // --- CHANGE: Show all flights first before asking flight number ---
        System.out.println("\n--- Available Flights ---");
        showFlights();

        try {
            System.out.print("\nEnter Flight Number: ");
            int flightNum = sc.nextInt();

            // Validate flight exists in DB
            String checkSql = "SELECT * FROM flight WHERE flight_number = ?";
            PreparedStatement checkPst = con.prepareStatement(checkSql);
            checkPst.setInt(1, flightNum);
            ResultSet checkRs = checkPst.executeQuery();

            if (!checkRs.next()) {
                System.out.println("Invalid flight number. Please select from the list above.");
                return;
            }

            int availableSeats = checkRs.getInt("available_seats");

            System.out.print("Enter number of Seats to Book: ");
            int seats = sc.nextInt();

            if (seats <= 0) {
                System.out.println("Number of seats must be greater than 0.");
                return;
            }

            if (availableSeats >= seats) {
                String paymentMethod = payment.paymentMethod(sc);
                if (paymentMethod == null) {
                    System.out.println("Payment cancelled. Booking aborted.");
                    return;
                }

                // Insert booking record
                String insertSQL = "INSERT INTO bookFlight(flight_number, seat_book, user_mobile, payment_method, book_date) " +
                        "VALUES (?, ?, ?, ?, CURDATE())";
                PreparedStatement insertPst = con.prepareStatement(insertSQL);
                insertPst.setInt(1, flightNum);
                insertPst.setInt(2, seats);
                insertPst.setString(3, currentUserMobile);
                insertPst.setString(4, paymentMethod);
                insertPst.executeUpdate();

                // --- CHANGE: Correctly decrease seats by the number booked ---
                String updateSQL = "UPDATE flight SET available_seats = available_seats - ? WHERE flight_number = ?";
                PreparedStatement updatePst = con.prepareStatement(updateSQL);
                updatePst.setInt(1, seats);
                updatePst.setInt(2, flightNum);
                updatePst.executeUpdate();

                System.out.println("Flight booked successfully! " + seats + " seat(s) reserved.");
            } else {
                System.out.println("Not enough seats available! Only " + availableSeats + " seat(s) left.");
            }
        } catch (Exception e) {
            System.out.println("Invalid input. Please enter a valid flight number.");
            sc.nextLine();
        }
    }

    //----------------------------------------------------------------------------------------------------------------------
    static void bookTrain() throws Exception {
        Scanner sc = new Scanner(System.in);

        // --- CHANGE: Show all trains first before asking train number ---
        System.out.println("\n--- Available Trains ---");
        showTrains();

        try {
            System.out.print("\nEnter Train Number: ");
            int trainNum = sc.nextInt();

            // Validate train exists in DB
            String checkSql = "SELECT * FROM train WHERE train_number = ?";
            PreparedStatement checkPst = con.prepareStatement(checkSql);
            checkPst.setInt(1, trainNum);
            ResultSet checkRs = checkPst.executeQuery();

            if (!checkRs.next()) {
                System.out.println("Invalid train number. Please select from the list above.");
                return;
            }

            int availableSeats = checkRs.getInt("available_seats");

            System.out.print("Enter number of Seats to Book: ");
            int seats = sc.nextInt();

            if (seats <= 0) {
                System.out.println("Number of seats must be greater than 0.");
                return;
            }

            if (availableSeats >= seats) {
                String paymentMethod = payment.paymentMethod(sc);
                if (paymentMethod == null) {
                    System.out.println("Payment cancelled. Booking aborted.");
                    return;
                }

                // Insert booking record
                String insertSQL = "INSERT INTO bookTrain(train_number, seat_book, user_mobile, payment_method, book_date) " +
                        "VALUES (?, ?, ?, ?, CURDATE())";
                PreparedStatement insertPst = con.prepareStatement(insertSQL);
                insertPst.setInt(1, trainNum);
                insertPst.setInt(2, seats);
                insertPst.setString(3, currentUserMobile);
                insertPst.setString(4, paymentMethod);
                insertPst.executeUpdate();

                // --- CHANGE: Correctly decrease seats by the number booked ---
                String updateSQL = "UPDATE train SET available_seats = available_seats - ? WHERE train_number = ?";
                PreparedStatement updatePst = con.prepareStatement(updateSQL);
                updatePst.setInt(1, seats);
                updatePst.setInt(2, trainNum);
                updatePst.executeUpdate();

                System.out.println("Train booked successfully! " + seats + " seat(s) reserved.");
            } else {
                System.out.println("Not enough seats available! Only " + availableSeats + " seat(s) left.");
            }
        } catch (Exception e) {
            System.out.println("Invalid input. Please enter a valid train number.");
            sc.nextLine();
        }
    }

    //----------------------------------------------------------------------------------------------------------------------
    static void viewFlightBooking() throws Exception {
        System.out.println("\n--- Your Flight Bookings ---");
        String sql = "SELECT * FROM bookFlight WHERE user_mobile = ?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, currentUserMobile);
            ResultSet rs = pst.executeQuery();
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("Booking ID: " + rs.getInt(1) +
                        " | Flight No: " + rs.getInt(2) +
                        " | Seats: " + rs.getInt(3) +
                        " | Paid via: " + rs.getString(5) +
                        " | Date: " + rs.getDate(6));
            }
            if (!found) {
                System.out.println("You have no flight bookings.");
            }
        }
    }

    //----------------------------------------------------------------------------------------------------------------------
    static void viewTrainBooking() throws Exception {
        System.out.println("\n--- Your Train Bookings ---");
        String sql = "SELECT * FROM bookTrain WHERE user_mobile = ?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, currentUserMobile);
            ResultSet rs = pst.executeQuery();
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("Booking ID: " + rs.getInt(1) +
                        " | Train No: " + rs.getInt(2) +
                        " | Seats: " + rs.getInt(3) +
                        " | Paid via: " + rs.getString(5) +
                        " | Date: " + rs.getDate(6));
            }
            if (!found) {
                System.out.println("You have no train bookings.");
            }
        }
    }
}
//----------------------------------------------------------------------------------------------------------------------