package Tourism;

import java.sql.*;
import java.util.*;

//----------------------------------------------------------------------------------------------------------------------
public class Registration {
    Scanner sc = new Scanner(System.in);

    public Registration() {
    }

    public void signUp() throws Exception {

        // --- Name: keep asking until valid ---
        String name;
        while (true) {
            System.out.print("Enter your full name: ");
            name = sc.nextLine();
            if (name.matches("[a-zA-Z ]+")) {
                break;
            }
            System.out.println("Invalid name format. Please use letters and spaces only.");
        }

        // --- Mobile: keep asking until valid ---
        String mob;
        while (true) {
            System.out.print("Enter your 10-digit mobile number: ");
            mob = sc.nextLine();
            if (mob.matches("\\d{10}")) {
                break;
            }
            System.out.println("Invalid mobile number format. Please enter exactly 10 digits.");
        }

        try (Connection con = dbc.getConnection()) {
            String sqlCheck = "SELECT * FROM users WHERE mobile = ?";
            try (PreparedStatement pstCheck = con.prepareStatement(sqlCheck)) {
                pstCheck.setString(1, mob);
                ResultSet rs = pstCheck.executeQuery();
                if (rs.next()) {
                    System.out.println("User with this mobile number already exists. Please sign in instead.");
                    return;
                }
            }

            // --- OTP: keep asking until correct ---
            String otp = String.valueOf((int) (Math.random() * 900000 + 100000));
            System.out.println("Your OTP is: " + otp);

            String enteredOtp;
            while (true) {
                System.out.print("Enter OTP to complete sign up: ");
                enteredOtp = sc.nextLine();
                if (otp.equals(enteredOtp)) {
                    break;
                }
                System.out.println("Invalid OTP. Please try again.");
            }

            // --- Age: keep asking until valid ---
            int age;
            while (true) {
                System.out.print("Enter your age: ");
                try {
                    age = sc.nextInt();
                    sc.nextLine();
                    if (age < 0 || age > 100) {
                        System.out.println("Age cannot be negative or above 100. Please enter a valid age.");
                    } else {
                        break;
                    }
                } catch (Exception e) {
                    System.out.println("Invalid age. Please enter a number.");
                    sc.nextLine();
                }
            }

            String sqlInsert = "INSERT INTO users(name, mobile, age) VALUES(?, ?, ?)";
            try (PreparedStatement pstInsert = con.prepareStatement(sqlInsert)) {
                pstInsert.setString(1, name);
                pstInsert.setString(2, mob);
                pstInsert.setInt(3, age);
                pstInsert.executeUpdate();
            }

            System.out.println("Sign up successful. Now sign in to continue as " + name);

        } catch (Exception e) {
            System.out.println("Database error during sign up. Please try again later.");
            e.printStackTrace();
        }
    }

    //----------------------------------------------------------------------------------------------------------------------
    public String[] signIn() throws Exception {
        // --- Mobile: keep asking until valid ---
        String mob;
        while (true) {
            System.out.print("Enter your mobile number: ");
            mob = sc.nextLine();
            if (mob.matches("\\d{10}")) {
                break;
            }
            System.out.println("Invalid mobile number format. Please enter exactly 10 digits.");
        }

        String sql = "SELECT * FROM users WHERE mobile = ?";
        try (Connection con = dbc.getConnection()) {
            try (PreparedStatement pst = con.prepareStatement(sql)) {
                pst.setString(1, mob);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    String name = rs.getString("name");
                    int age = rs.getInt("age");

                    String otp = String.valueOf((int) (Math.random() * 900000 + 100000));
                    System.out.println("Your OTP is: " + otp);

                    // --- OTP: keep asking until correct ---
                    while (true) {
                        System.out.print("Enter OTP to login: ");
                        String enteredOtp = sc.nextLine();
                        if (otp.equals(enteredOtp)) {
                            System.out.println("Login successful. Welcome back, " + name);
                            return new String[]{name, String.valueOf(age), mob};
                        }
                        System.out.println("Invalid OTP. Please try again.");
                    }

                } else {
                    System.out.println("Mobile number not found. Please sign up first.");
                    return null;
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error during sign in. Please try again later.");
            e.printStackTrace();
            return null;
        }
    }
}
//----------------------------------------------------------------------------------------------------------------------