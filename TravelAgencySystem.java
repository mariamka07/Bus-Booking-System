package bus.ticket.booking.sysytem;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TravelAgencySystem implements Reportable {
    private List<User> users = new ArrayList<>();
    private List<Vehicle> vehicles = new ArrayList<>();
    private List<Trip> trips = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();
    private static final String DATA_FILE = "agency_data.dat";

    public TravelAgencySystem() {
        loadData();
        if (users.isEmpty()) {
            // Seed Default Users
            users.add(new AdminUser("U1", "Default Admin", "admin@system.com"));
            users.add(new ReceptionistUser("U2", "Sarah (Receptionist)", "sarah@system.com"));
            users.add(new GuestUser("U3", "John Doe (Guest)", "john@gmail.com"));
        }
    }

    // --- USER MANAGEMENT ---
    public void addUser(User user) { users.add(user); }
    public void removeUser(String id) throws SystemException {
        User u = findUserById(id);
        if (u == null) throw new SystemException("User with ID " + id + " not found.");
        users.remove(u);
    }
    public User findUserById(String id) {
        for (User u : users) {                                              
            if (u.getId().equalsIgnoreCase(id)) return u;
        }
        return null;
    }
    public List<User> searchUsers(String query) {
        String q = query.toLowerCase();
        return users.stream().filter(u -> u.getId().toLowerCase().contains(q) || 
                u.getName().toLowerCase().contains(q) || 
                u.getEmail().toLowerCase().contains(q) || 
                u.getRole().toLowerCase().contains(q)).collect(Collectors.toList());
    }

    // --- VEHICLE MANAGEMENT ---
    public void addVehicle(Vehicle v) { vehicles.add(v); }
    public void removeVehicle(String id) throws SystemException {
        Vehicle v = findVehicleById(id);
        if (v == null) throw new SystemException("Vehicle not found.");
        vehicles.remove(v);
    }
    public Vehicle findVehicleById(String id) {
        for (Vehicle v : vehicles) {
            if (v.getId().equalsIgnoreCase(id)) return v;
        }
        return null;
    }
    public List<Vehicle> searchVehicles(String query) {
        String q = query.toLowerCase();
        return vehicles.stream().filter(v -> v.getId().toLowerCase().contains(q) || 
                v.getModel().toLowerCase().contains(q) || 
                v.getCategory().toLowerCase().contains(q) ||
                v.getVehicleType().toLowerCase().contains(q)).collect(Collectors.toList());
    }

    // --- TRIP MANAGEMENT ---
    public void addTrip(Trip t) { trips.add(t); }
    public void removeTrip(String id) throws SystemException {
        Trip t = findTripById(id);
        if (t == null) throw new SystemException("Trip not found.");
        trips.remove(t);
    }
    public Trip findTripById(String id) {
        for (Trip t : trips) {
            if (t.getId().equalsIgnoreCase(id)) return t;
        }
        return null;
    }
    public List<Trip> searchTrips(String query) {
        String q = query.toLowerCase();
        return trips.stream().filter(t -> t.getId().toLowerCase().contains(q) || 
                t.getDestination().toLowerCase().contains(q) || 
                t.getCategory().toLowerCase().contains(q)).collect(Collectors.toList());
    }

    // --- BOOKING MANAGEMENT ---
    public void addBooking(Booking b) { bookings.add(b); }
    public Booking findBookingById(String id) {
        for (Booking b : bookings) {
            if (b.getId().equalsIgnoreCase(id)) return b;
        }
        return null;
    }
    public List<Booking> getBookingsByGuest(String guestId) {
        List<Booking> guestBookings = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getGuest() != null && b.getGuest().getId().equalsIgnoreCase(guestId)) {
                guestBookings.add(b);
            }
        }
        return guestBookings;
    }

    // --- REPORTS ---
    public void generateVehicleReports(LocalDate start, LocalDate end) {
        new Thread(new AnalyticsThread("Vehicle Analytics")).start();
        System.out.println("\n--- VEHICLE PERFORMANCE REPORT ---");
        for (Vehicle v : vehicles) {
            long count = bookings.stream()
                .filter(b -> b.getBookingDate() != null && !b.getBookingDate().isBefore(start) && !b.getBookingDate().isAfter(end))
                .filter(b -> b.getTrip() != null && b.getTrip().getAssignedVehicle() != null && b.getTrip().getAssignedVehicle().getId().equals(v.getId()))
                .count();
            System.out.printf("Vehicle: %s (%s) | Category: %s | Trips/Bookings: %d\n", v.getModel(), v.getId(), v.getCategory(), count);
        }
    }

    public void generateTripReports(LocalDate start, LocalDate end) {
        new Thread(new AnalyticsThread("Trip Analytics")).start();
        System.out.println("\n--- TRIP PERFORMANCE REPORT ---");
        for (Trip t : trips) {
            long count = bookings.stream()
                .filter(b -> b.getBookingDate() != null && !b.getBookingDate().isBefore(start) && !b.getBookingDate().isAfter(end))
                .filter(b -> b.getTrip() != null && b.getTrip().getId().equals(t.getId()))
                .count();
            System.out.printf("Trip ID: %s | Destination: %s | Category: %s | Total Bookings: %d\n", t.getId(), t.getDestination(), t.getCategory(), count);
        }
    }

    public void generateUserReports() {
        System.out.println("\n--- RECEPTIONIST & GUEST PERFORMANCE REPORT ---");
        for (User u : users) {
            if (u instanceof ReceptionistUser) {
                long bCount = bookings.stream().filter(b -> b.getReceptionist() != null && b.getReceptionist().getId().equals(u.getId())).count();
                System.out.println("Receptionist: " + u.getName() + " | Handled Bookings: " + bCount);
            } else if (u instanceof GuestUser) {
                long gCount = bookings.stream().filter(b -> b.getGuest() != null && b.getGuest().getId().equals(u.getId())).count();
                System.out.println("Guest: " + u.getName() + " | Total Bookings: " + gCount);
            }
        }
    }

    public void generateRevenueReports(LocalDate start, LocalDate end) {
        double total = 0.0;
        int count = 0;
        for (Booking b : bookings) {
            if (b.getBookingDate() != null && !b.getBookingDate().isBefore(start) && !b.getBookingDate().isAfter(end) && "CONFIRMED".equals(b.getStatus())) {
                total += b.calculateTotalCost();
                count++;
            }
        }
        double avg = (count > 0) ? total / count : 0;
        System.out.println("\n--- REVENUE ANALYTICS ---");
        System.out.printf("Total Bookings: %d | Total Revenue: $%.2f | Average Revenue: $%.2f\n", count, total, avg);
    }

    @Override
    public String generateReport() {
        return "System Summary: " + users.size() + " Users, " + vehicles.size() + " Vehicles, " + trips.size() + " Trips.";
    }

    // --- FILE I/O ---
    public void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(users);
            oos.writeObject(vehicles);
            oos.writeObject(trips);
            oos.writeObject(bookings);
            System.out.println("Data saved successfully!");
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void loadData() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            users = (List<User>) ois.readObject();
            vehicles = (List<Vehicle>) ois.readObject();
            trips = (List<Trip>) ois.readObject();
            bookings = (List<Booking>) ois.readObject();
            System.out.println("Data loaded successfully!");
        } catch (Exception e) {
            System.err.println("Error loading data: " + e.getMessage());
        }
    }

    public List<User> getUsers() { return users; }
    public List<Vehicle> getVehicles() { return vehicles; }
    public List<Trip> getTrips() { return trips; }
    public List<Booking> getBookings() { return bookings; }
}