package Tourism;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Date;
import java.io.FileWriter;
import java.io.File;
import java.text.DecimalFormat;

//----------------------------------------------------------------------------------------------------------------------
public class destination {
    Connection con = dbc.getConnection();
    Scanner sc = new Scanner(System.in);
    boolean hii = false;

    //DS-------------------------------------------------------------------------------------------------------------------
    Node recentlyViewedHead;

    static class Node {
        int destinationId;
        String destinationName;
        Node next;

        Node(int id, String name) {
            this.destinationId = id;
            this.destinationName = name;
            this.next = null;
        }
    }

    public void addRecentlyViewed(int id, String name) {
        Node newNode = new Node(id, name);
        if (recentlyViewedHead == null) {
            recentlyViewedHead = newNode;
            return;
        }
        Node last = recentlyViewedHead;
        while (last.next != null) {
            last = last.next;
        }
        last.next = newNode;
    }

    public void printRecentlyViewed() {
        Node currentNode = recentlyViewedHead;
        System.out.print("Recently Viewed: ");
        while (currentNode != null) {
            System.out.print("[" + currentNode.destinationId + ": " + currentNode.destinationName + "] -> ");
            currentNode = currentNode.next;
        }
        System.out.println("END");
    }

    void showRecentlyViewed() {
        System.out.println("\n--- Your Recently Viewed Destinations ---");
        if (recentlyViewedHead == null) {
            System.out.println("You haven't viewed any destinations yet.");
        } else {
            printRecentlyViewed();
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    public destination() throws Exception {
    }

    public void exploreDestinations(String userName, int userAge, String userMobile) throws Exception {
        while (true) {
            System.out.println("\n==============================");
            if (!hii) {
                System.out.println(" Welcome, " + userName);
                hii = true;
            }
            System.out.println(" Explore Menu");
            System.out.println("==============================");
            System.out.println("{1} Spots");
            System.out.println("{2} Sort (Price/Rating)");
            System.out.println("{3} Personalised picks");
            System.out.println("{4} Package deals");
            System.out.println("{5} Book a destination");
            System.out.println("{6} Recently viewed");
            System.out.println("{7} Back ");

            System.out.print("Enter your choice: ");

            try {
                int choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {
                    case 1:
                        System.out.print("Select (1-National / 2-International): ");
                        int spotType = sc.nextInt();
                        sc.nextLine();
                        if (spotType == 1) {
                            region("National", userAge);
                        } else if (spotType == 2) {
                            region("International", userAge);
                        } else {
                            System.out.println("Invalid choice. Enter 1 or 2.");
                        }
                        break;

                    case 2:
                        sortBy(userAge);
                        break;
                    case 3:
                        personalizedPicks(userAge);
                        break;
                    case 4:
                        packages(userAge);
                        break;
                    case 5:
                        bookDestination(userMobile, userAge);
                        break;
                    case 6:
                        showRecentlyViewed();
                        return;
                    case 7:
                        return;
                    default:
                        System.out.println("Invalid choice. Choose 1 to 7.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
            }
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    void region(String type, int userAge) throws Exception {
        String sql = "SELECT * FROM destinations WHERE type = ?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, type);
            try (ResultSet rs = pst.executeQuery()) {
                boolean found = false;
                System.out.println("\n--- " + type + " Spots ---");
                while (rs.next()) {
                    if (userAge >= rs.getInt("age_limit")) {
                        found = true;
                        print(rs);
                    }
                }
                if (!found) System.out.println("No results for your age in " + type + ".");
            }
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    void sortBy(int userAge) throws Exception {
        System.out.println("\n--- Sort Options ---");
        System.out.println("{1} Price Low to High");
        System.out.println("{2} Price High to Low");
        System.out.println("{3} Rating High to Low");
        System.out.println("{4} Rating Low to High");
        System.out.print("Enter your choice: ");

        int choice = sc.nextInt();
        sc.nextLine();

        String orderBy;
        switch (choice) {
            case 1: orderBy = "price ASC"; break;
            case 2: orderBy = "price DESC"; break;
            case 3: orderBy = "rating DESC"; break;
            case 4: orderBy = "rating ASC"; break;
            default:
                System.out.println("Invalid option.");
                return;
        }

        String query = "SELECT * FROM destinations ORDER BY " + orderBy;
        try (PreparedStatement pst = con.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {
            boolean found = false;
            System.out.println("\n--- Sorted Results ---");
            while (rs.next()) {
                if (userAge >= rs.getInt("age_limit")) {
                    found = true;
                    print(rs);
                }
            }
            if (!found) System.out.println("No matches found for your age.");
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    void bookDestination(String userMobile, int userAge) throws Exception {

        // --- CHANGE: Show all available packages/destinations first ---
        System.out.println("\n--- All Available Tour Packages ---");
        String listSql = "SELECT * FROM destinations ORDER BY id ASC";
        try (PreparedStatement listPst = con.prepareStatement(listSql);
             ResultSet listRs = listPst.executeQuery()) {
            boolean anyFound = false;
            while (listRs.next()) {
                if (userAge >= listRs.getInt("age_limit")) {
                    anyFound = true;
                    print(listRs);
                }
            }
            if (!anyFound) {
                System.out.println("No destinations available for your age group.");
                return;
            }
        }

        // --- Now ask for the ID ---
        int destinationId;
        try {
            System.out.print("\nEnter the ID of the destination you want to book: ");
            destinationId = sc.nextInt();
            sc.nextLine();
        } catch (InputMismatchException e) {
            System.out.println("Invalid ID. Please enter a number.");
            sc.nextLine();
            return;
        }

        String dName = "";
        double basePrice = 0.0;

        con.setAutoCommit(false);

        try {
            String sql = "SELECT * FROM destinations WHERE id = ? FOR UPDATE";
            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setInt(1, destinationId);
                try (ResultSet rs = pst.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Destination not found.");
                        con.rollback();
                        return;
                    }

                    int ageLimit = rs.getInt("age_limit");
                    int seatsLeft = rs.getInt("seats");
                    dName = rs.getString("name");
                    basePrice = rs.getDouble("price");

                    if (userAge < ageLimit) {
                        System.out.println("You are too young for this destination.");
                        con.rollback();
                        return;
                    }
                    if (seatsLeft <= 0) {
                        System.out.println("Sorry, no seats left for this destination.");
                        con.rollback();
                        return;
                    }
                    System.out.println("\nYou selected:");
                    print(rs);
                }
            }

            System.out.print("\nDo you want to confirm booking? (y/n): ");
            String confirm = sc.nextLine();

            if (!confirm.equalsIgnoreCase("y")) {
                System.out.println("Booking cancelled.");
                con.rollback();
                return;
            }

            String paymentMethod = payment.paymentMethod(sc);
            if (paymentMethod == null) {
                System.out.println("Booking cancelled as payment was aborted.");
                con.rollback();
                return;
            }

            String sqlInsert = "INSERT INTO bookings(user_mobile, destination_id, payment_method, booking_date, status) VALUES (?, ?, ?, NOW(), 'booked')";
            try (PreparedStatement pstInsert = con.prepareStatement(sqlInsert)) {
                pstInsert.setString(1, userMobile);
                pstInsert.setInt(2, destinationId);
                pstInsert.setString(3, paymentMethod);
                pstInsert.executeUpdate();
            }

            String sqlUpdate = "UPDATE destinations SET seats = seats - 1 WHERE id = ?";
            try (PreparedStatement pstUpdate = con.prepareStatement(sqlUpdate)) {
                pstUpdate.setInt(1, destinationId);
                pstUpdate.executeUpdate();
            }

            con.commit();
            System.out.println("\nBooking confirmed!");

            String userName = "";
            String userQuery = "SELECT name FROM users WHERE mobile = ?";
            try (PreparedStatement pstUser = con.prepareStatement(userQuery)) {
                pstUser.setString(1, userMobile);
                try (ResultSet rsUser = pstUser.executeQuery()) {
                    if (rsUser.next()) {
                        userName = rsUser.getString("name");
                    }
                }
            }

            String bookingId = "TRIP" + System.currentTimeMillis();
            String travelDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            String bookingDate = travelDate;

            generateReceipt(bookingId, userName, bookingDate, travelDate, dName, "Custom Tour",
                    paymentMethod, basePrice, 5.0, "07GPHDK4506VK18", "+91-9876543210");

        } catch (Exception e) {
            con.rollback();
            System.out.println("Booking failed due to a database error. Please try again.");
            e.printStackTrace();
        } finally {
            con.setAutoCommit(true);
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    void generateReceipt(String bookingId, String customerName,
                         String bookingDate, String travelDate,
                         String destination, String packageName,
                         String paymentMethod, double basePrice,
                         double gstRate, String gstin, String supportContact) {

        double gstAmount = (gstRate / 100) * basePrice;
        double totalPaid = basePrice + gstAmount;

        DecimalFormat df = new DecimalFormat("0.00");
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        File receiptsDir = new File("receipts");
        if (!receiptsDir.exists()) {
            receiptsDir.mkdir();
        }

        String fileName = "receipts/" + bookingId + "_receipt.txt";

        try (FileWriter fw = new FileWriter(fileName)) {
            fw.write("========= WANDERWISE TOUR RECEIPT =========\n");
            fw.write("Booking ID: " + bookingId + "\n");
            fw.write("Customer Name: " + customerName + "\n");
            fw.write("Date of Booking: " + bookingDate + "\n");
            fw.write("Destination: " + destination + "\n");
            fw.write("Package: " + packageName + "\n");
            fw.write("Payment Method: " + paymentMethod + "\n");
            fw.write("\n");
            fw.write("Base Price: Rs." + df.format(basePrice) + "\n");
            fw.write("GST (" + gstRate + "%): Rs." + df.format(gstAmount) + "\n");
            fw.write("Total Paid: ₹" + df.format(totalPaid) + "\n");
            fw.write("\n");
            fw.write("Company GSTIN: " + gstin + "\n");
            fw.write("Support: " + supportContact + "\n");
            fw.write("Generated At: " + timestamp + "\n");
            fw.write("\n");
            fw.write("Thank you for booking with WanderWise! \n");
            fw.write("===========================================\n");

            System.out.println("\nReceipt generated successfully and saved at: " + fileName);

            try (FileWriter log = new FileWriter("booking.log", true)) {
                log.write(timestamp + " - Booking ID: " + bookingId + " for " + customerName + "\n");
            }
        } catch (Exception e) {
            System.out.println("Error generating receipt file: " + e.getMessage());
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    void personalizedPicks(int userAge) throws Exception {
        String sql = "SELECT * FROM destinations WHERE age_limit <= ? ORDER BY rating DESC, price ASC LIMIT 3";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, userAge);
            try (ResultSet rs = pst.executeQuery()) {
                System.out.println("\n--- Personalized Picks Just for You ---");
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    print(rs);
                }
                if (!found) {
                    System.out.println("No recommendations at this moment. Try exploring more!");
                }
            }
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    void packages(int userAge) throws Exception {
        String sql = "SELECT * FROM destinations WHERE type IN ('National', 'International') AND category IS NOT NULL";
        try (PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            System.out.println("\n--- Package Deals ---");
            boolean found = false;
            while (rs.next()) {
                if (userAge >= rs.getInt("age_limit")) {
                    found = true;
                    System.out.println("ID: " + rs.getInt("id") +
                            " | Package: " + rs.getString("name") +
                            " | Location: " + rs.getString("location") +
                            " | Includes: Tour + Hotel + Transport" +
                            " | Highlights: " + rs.getString("highlights") +
                            " | Duration: " + rs.getInt("days") + " Days / " + rs.getInt("nights") + " Nights" +
                            " | Price: Rs." + rs.getInt("price") +
                            " | Rating: " + rs.getDouble("rating") +
                            " | Seats Left: " + rs.getInt("seats") +
                            " | Age Limit: " + rs.getInt("age_limit"));
                }
            }
            if (!found) {
                System.out.println("No deals available for your age group.");
            }
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    void print(ResultSet rs) throws Exception {
        addRecentlyViewed(rs.getInt("id"), rs.getString("name"));
        System.out.println("ID: " + rs.getInt("id") +
                " | Name: " + rs.getString("name") +
                " | Location: " + rs.getString("location") +
                " | Highlights: " + rs.getString("highlights") +
                " | Duration: " + rs.getInt("days") + " Days / " + rs.getInt("nights") + " Nights" +
                " | Price: Rs." + rs.getInt("price") +
                " | Rating: " + rs.getDouble("rating") +
                " | Seats Left: " + rs.getInt("seats") +
                " | Age Limit: " + rs.getInt("age_limit"));
    }
}
//----------------------------------------------------------------------------------------------------------------------