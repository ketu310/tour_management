package Tourism;

import java.util.Calendar;
import java.util.*;
//----------------------------------------------------------------------------------------------------------------------
public class payment {
    public static String paymentMethod(Scanner sc) {
        System.out.println("\n--- Choose Payment Method ---");
        System.out.println("{1} UPI");
        System.out.println("{2} Card");
        System.out.println("{3} Cancel Payment");
        System.out.print("Choice: ");

        int ch = sc.nextInt();
        sc.nextLine();

        switch (ch) {
            case 1:
                return handleUPI(sc);
            case 2:
                return handleCard(sc);
            case 3:
                System.out.println("Payment cancelled.");
                return null;
            default:
                System.out.println("Invalid choice. Defaulting to Card.");
                return handleCard(sc);
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    private static String handleUPI(Scanner sc) {
        while (true) {
            System.out.print("Enter UPI ID (like name@bank) or type 'exit' to cancel: ");
            String upi = sc.nextLine().trim();

            if (upi.equalsIgnoreCase("exit")) {
                System.out.println("UPI payment cancelled.");
                return null;
            }

            if (upi.matches("^[a-zA-Z0-9.-]+@[a-zA-Z0-9.-]+$")) {
                System.out.println("UPI ID validated.");
                return "UPI";
            } else {
                System.out.println("Invalid UPI format. Please try again.");
            }
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    private static String handleCard(Scanner sc) {
        while (true) {
            System.out.print("Enter 16-digit Card Number (or type 'exit' to cancel): ");
            String card = sc.nextLine().trim();
            if (card.equalsIgnoreCase("exit")) {
                System.out.println("Card payment cancelled.");
                return null;
            }
            if (!card.matches("\\d{16}")) {
                System.out.println("Invalid format. Card number must be exactly 16 digits.");
                continue;
            }

            System.out.print("Enter 3-digit CVV: ");
            String cvv = sc.nextLine().trim();
            if (!cvv.matches("\\d{3}")) {
                System.out.println("Invalid format. CVV must be exactly 3 digits.");
                continue;
            }

            System.out.print("Enter Expiry Date (MMYY format): ");
            String rawExpiry = sc.nextLine().trim();
            if (!rawExpiry.matches("\\d{4}")) {
                System.out.println("Invalid format. Please enter exactly 4 digits (e.g., 0828 for Aug 2028).");
                continue;
            }

            try {
                int month = Integer.parseInt(rawExpiry.substring(0, 2));
                int year = Integer.parseInt("20" + rawExpiry.substring(2));

                if (month < 1 || month > 12) {
                    System.out.println("Invalid month in expiry date. It must be between 01 and 12.");
                    continue;
                }

                Calendar today = Calendar.getInstance();
                int currentYear = today.get(Calendar.YEAR);
                int currentMonth = today.get(Calendar.MONTH) + 1;

                if (year < currentYear || (year == currentYear && month < currentMonth)) {
                    System.out.println("This card has expired.");
                    continue;
                }

                System.out.println("Card details validated.");
                return "Card";

            } catch (NumberFormatException e) {
                System.out.println("Invalid date format. Please try again.");
            }
        }
    }
}
//----------------------------------------------------------------------------------------------------------------------
