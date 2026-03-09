package Tourism;

import java.util.List;
import java.util.*;
//----------------------------------------------------------------------------------------------------------------------
public class MyBookings {

    public static void showBookingsMenu(Scanner sc, String userMob) {
        while (true) {
            System.out.println("\n------ MY BOOKINGS ------");
            System.out.println("1. View All My Bookings");
            System.out.println("2. Cancel a Tour Booking");
            System.out.println("3. Back to Main Menu");
            System.out.print("Enter your choice: ");

            try {
                int ch = sc.nextInt();
                sc.nextLine();

                switch (ch) {
                    case 1:
                        viewBookings(userMob);
                        break;
                    case 2:
                        cancelBookings(sc, userMob);
                        break;
                    case 3:
                        return;
                    default:
                        System.out.println("Invalid choice. Please select 1, 2, or 3.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number.");
                System.out.println(e);
                sc.nextLine();
            }
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    private static void viewBookings(String userMob) {
        boolean hasAnyBookings = false;

        List<String> tourBookings = bookingHandler.getTourBookings(userMob);
        if (!tourBookings.isEmpty()) {
            hasAnyBookings = true;
            System.out.println("\n--- Your Tour Bookings ---");
            for (String booking : tourBookings) {
                System.out.println(booking);
            }
            System.out.println("--------------------------");
        }

        List<String> flightBookings = bookingHandler.getFlightBookings(userMob);
        if (!flightBookings.isEmpty()) {
            hasAnyBookings = true;
            System.out.println("\n--- Your Flight Bookings ---");
            for (String booking : flightBookings) {
                System.out.println(booking);
            }
            System.out.println("----------------------------");
        }


        List<String> trainBookings = bookingHandler.getTrainBookings(userMob);
        if (!trainBookings.isEmpty()) {
            hasAnyBookings = true;
            System.out.println("\n--- Your Train Bookings ---");
            for (String booking : trainBookings) {
                System.out.println(booking);
            }
            System.out.println("---------------------------");
        }

        List<String> hotelBookings = bookingHandler.getHotelBookings(userMob);
        if (!hotelBookings.isEmpty()) {
            hasAnyBookings = true;
            System.out.println("\n--- Your Hotel Bookings ---");
            for (String booking : hotelBookings) {
                System.out.println(booking);
            }
            System.out.println("---------------------------");
        }

        if (!hasAnyBookings) {
            System.out.println("\nYou have no active bookings yet.");
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    private static void cancelBookings(Scanner sc, String userMob) {
        List<String> bookings = bookingHandler.getTourBookings(userMob);

        if (bookings.isEmpty()) {
            System.out.println("\nYou have no active tour bookings to cancel.");
            return;
        }

        System.out.println("\n--- Your Active Tour Bookings ---");
        for (String booking : bookings) {
            System.out.println(booking);
        }
        System.out.println("----------------------------");

        try {
            System.out.print("Enter the Tour Booking ID (#) you wish to cancel: ");
            int bookingId = sc.nextInt();
            sc.nextLine();

            boolean cancelled = bookingHandler.cancelTourBooking(bookingId, userMob);

            if (cancelled) {
                System.out.println("Booking #" + bookingId + " has been cancelled successfully.");
                System.out.println("A refund of 80% of the total amount will be processed to your original payment method within 5-7 business days.");
            } else {
                System.out.println("Failed to cancel. The Booking ID may be incorrect, already cancelled, or does not belong to you.");
            }
        } catch (Exception e) {
            System.out.println("Invalid input. Please enter a valid numeric booking ID.");
            sc.nextLine();
        }
    }
}

