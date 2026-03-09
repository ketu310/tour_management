package Tourism;

import java.util.*;
//----------------------------------------------------------------------------------------------------------------------
 class Main1 {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        Registration r = new Registration();

        while (true) {
            System.out.println("\n------ WELCOME TO WANDERWISE ------");
            System.out.println("1. Sign Up");
            System.out.println("2. Sign In");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            try {
                int ch = sc.nextInt();
                sc.nextLine(); // consume newline
                switch (ch) {
                    case 1:
                        r.signUp();
                        break;
                    case 2:
                        String[] userDetails = r.signIn();
                        if (userDetails != null) {
                            String userName = userDetails[0];
                            int userAge = Integer.parseInt(userDetails[1]);
                            String userMob = userDetails[2];
                            showMainMenu(sc, userName, userAge, userMob);
                        }
                        break;
                    case 3:
                        System.out.println("Thank you for using the system. Goodbye!");
                        sc.close();
                        return;
                    default:
                        System.out.println("Invalid choice. Please select 1, 2, or 3.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number Main File.");
                sc.nextLine();
            }
        }
    }
    //----------------------------------------------------------------------------------------------------------------------
    private static void showMainMenu(Scanner sc, String userName, int userAge, String userMob) throws Exception {
        destination dm = new destination();

        while (true) {
            System.out.println("\n------ MAIN MENU ------");
            System.out.println("1. Explore Destinations");
            System.out.println("2. Hotel Booking");
            System.out.println("3. Transport");
            System.out.println("4. My Bookings");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            try {
                int ch = sc.nextInt();
                sc.nextLine();
                switch (ch) {
                    case 1:
                        dm.exploreDestinations(userName, userAge, userMob);
                        break;
                    case 2:
                        HotelBookingSystem.startHotelBooking(sc, userMob,userName);
                        break;
                    case 3:
                        Transport.startTransportBooking(userMob);
                        break;
                    case 4:
                        MyBookings.showBookingsMenu(sc, userMob);
                        break;
                    case 5:
                        System.out.println("You have been signed out.");
                        return;
                    default:
                        System.out.println("Invalid choice. Please select a valid option.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
            }
        }
    }
}
//----------------------------------------------------------------------------------------------------------------------
