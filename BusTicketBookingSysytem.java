package bus.ticket.booking.sysytem;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Scanner;

public class BusTicketBookingSysytem {
    private static TravelAgencySystem system = new TravelAgencySystem();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
      boolean isRunning = true;

        while (isRunning) {
            System.out.println("\n==============================================");
            System.out.println("      WELCOME TO TRAVEL & TRANSPORT SYSTEM    ");
            System.out.println("==============================================");
            System.out.println("1. Login as Admin ");
            System.out.println("2. Login as Receptionist ");
            System.out.println("3. Login as Guest ");
            System.out.println("4. Exit & Save ");
            System.out.print("Choose option (1-4): ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    loginAdmin();
                    break;
                case "2":
                    loginReceptionist();
                    break;
                case "3":
                    loginGuest();
                    break;
                case "4":
                    system.saveData();
                    isRunning = false;
                    System.out.println("Data saved successfully. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option! Please enter a number between 1 and 4.");
            }
        }
    }

    // ==========================================
    // 1. ADMIN SECTION (تسجيل دخول الإداري)
    // ==========================================
    private static void loginAdmin() {
        System.out.print("Enter Admin ID (Default: U1): ");
        String id = scanner.nextLine();
        User user = system.findUserById(id);

        // التأكد من أن المستخدم موجود ووظيفته Admin
        if (user != null && user instanceof AdminUser) {
            System.out.println("Welcome Admin: " + user.getName());
            showAdminMenu();
        } else {
            System.out.println("Access Denied! Invalid Admin ID.");
        }
    }

    private static void showAdminMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- ADMIN DASHBOARD ---");
            System.out.println("1. Add Vehicle ");
            System.out.println("2. Show All Vehicles ");
            System.out.println("3. Add Trip ");
            System.out.println("4. Show All Trips ");
            System.out.println("5. Show All Users ");
            System.out.println("6. Show Revenue Reports ");
            System.out.println("7. Back to Main Menu ");
            System.out.print("Choose action: ");

            String option = scanner.nextLine();
            try {
                switch (option) {
                    case "1":
                        System.out.print("Enter Vehicle ID: "); String vId = scanner.nextLine();
                        System.out.print("Enter Model: "); String model = scanner.nextLine();
                        System.out.print("Enter Category: "); String cat = scanner.nextLine();
                        System.out.print("Enter Price: "); double price = Double.parseDouble(scanner.nextLine());
                        system.addVehicle(new BusVehicle(vId, model, cat, price, 50));
                        System.out.println("Vehicle added successfully!");
                        break;
                    case "2":
                        system.getVehicles().forEach(System.out::println);
                        break;
                    case "3":
                        System.out.print("Enter Trip ID: "); String tId = scanner.nextLine();
                        System.out.print("Enter Destination: "); String dest = scanner.nextLine();
                        System.out.print("Enter Category: "); String tCat = scanner.nextLine();
                        System.out.print("Enter Price: "); double tPrice = Double.parseDouble(scanner.nextLine());
                        system.addTrip(new Trip(tId, dest, tCat, tPrice, null));
                        System.out.println("Trip added successfully!");
                        break;
                    case "4":
                        system.getTrips().forEach(System.out::println);
                        break;
                    case "5":
                        system.getUsers().forEach(System.out::println);
                        break;
                    case "6":
                        LocalDate today = LocalDate.now();
                        system.generateRevenueReports(today.minusMonths(1), today);
                        break;
                    case "7":
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option!");
                }
            } catch (Exception e) {
                System.out.println("Error: Please check your input format!");
            }
        }
    }

    // ==========================================
    // 2. RECEPTIONIST SECTION (تسجيل دخول الاستقبال)
    // ==========================================
    private static void loginReceptionist() {
        System.out.print("Enter Receptionist ID (Default: U2): ");
        String id = scanner.nextLine();
        User user = system.findUserById(id);

        if (user != null && user instanceof ReceptionistUser) {
            System.out.println("Welcome Receptionist: " + user.getName());
            showReceptionistMenu((ReceptionistUser) user);
        } else {
            System.out.println("Access Denied! Invalid Receptionist ID.");
        }
    }

    private static void showReceptionistMenu(ReceptionistUser receptionist) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- RECEPTIONIST DASHBOARD ---");
            System.out.println("1. Create New Booking");
            System.out.println("2. Cancel Booking ");
            System.out.println("3. Show All Bookings ");
            System.out.println("4. Back to Main Menu ");
            System.out.print("Choose action: ");

            String option = scanner.nextLine();
            try {
                switch (option) {
                    case "1":
                        System.out.print("Enter Booking ID: "); String bId = scanner.nextLine();
                        System.out.print("Enter Guest ID (e.g., U3): "); String gId = scanner.nextLine();
                        User gUser = system.findUserById(gId);

                        if (gUser instanceof GuestUser) {
                            System.out.println("Available Trips:");
                            system.getTrips().forEach(System.out::println);
                            System.out.print("Enter Selected Trip ID: "); String tripId = scanner.nextLine();
                            Trip selectedTrip = system.findTripById(tripId);

                            if (selectedTrip != null) {
                                Booking newBooking = new Booking(bId, (GuestUser) gUser, receptionist, selectedTrip, LocalDate.now());
                                system.addBooking(newBooking);
                                System.out.println("Booking created successfully!");
                                System.out.println("Total Price: $" + newBooking.calculateTotalCost());
                            } else {
                                System.out.println("Trip not found!");
                            }
                        } else {
                            System.out.println("Invalid Guest ID!");
                        }
                        break;
                    case "2":
                        System.out.print("Enter Booking ID to cancel: "); String cancelId = scanner.nextLine();
                        Booking b = system.findBookingById(cancelId);
                        if (b != null) {
                            b.setStatus("CANCELLED");
                            System.out.println("Booking cancelled successfully.");
                        } else {
                            System.out.println("Booking not found!");
                        }
                        break;
                    case "3":
                        system.getBookings().forEach(System.out::println);
                        break;
                    case "4":
                        back = true;
                        break;
                    default:
                        System.out.println("Invalid option!");
                }
            } catch (Exception e) {
                System.out.println("Error processing request!");
            }
        }
    }

    // ==========================================
    // 3. GUEST SECTION (تسجيل دخول العميل/الضيف)
    // ==========================================
    private static void loginGuest() {
        System.out.print("Enter Guest ID (Default: U3): ");
        String id = scanner.nextLine();
        User user = system.findUserById(id);

        if (user != null && user instanceof GuestUser) {
            System.out.println("Welcome Guest: " + user.getName());
            showGuestMenu((GuestUser) user);
        } else {
            System.out.println("Access Denied! Invalid Guest ID.");
        }
    }

    private static void showGuestMenu(GuestUser guest) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- GUEST PORTAL ---");
            System.out.println("1. View My Booking History ");
            System.out.println("2. Rate a Booking ");
            System.out.println("3. Back to Main Menu ");
            System.out.print("Choose action: ");

            String option = scanner.nextLine();
            switch (option) {
                case "1":
                    List<Booking> myBookings = system.getBookingsByGuest(guest.getId());
                    if (myBookings.isEmpty()) {
                        System.out.println("You have no previous bookings.");
                    } else {
                        myBookings.forEach(System.out::println);
                    }
                    break;
                case "2":
                    System.out.print("Enter Booking ID to rate: "); String bId = scanner.nextLine();
                    Booking b = system.findBookingById(bId);
                    if (b != null && b.getGuest().getId().equals(guest.getId())) {
                        System.out.print("Enter Rating (1 to 5 Stars): ");
                        int stars = Integer.parseInt(scanner.nextLine());
                        b.setRating(stars);
                        System.out.println("Thank you! Your rating has been saved.");
                    } else {
                        System.out.println("Booking not found or doesn't belong to you!");
                    }
                    break;
                case "3":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }
}