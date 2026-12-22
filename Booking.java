package bus.ticket.booking.sysytem;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors; 

public class Booking implements Identifiable, Payable, Serializable {
    private static final long serialVersionUID = 1L;
    private String bookingId;
    private GuestUser guest;
    private ReceptionistUser receptionist;
    private Trip trip;
    private LocalDate bookingDate;
    private String status; // "CONFIRMED", "CANCELLED"
    private int rating; // 1-5

    public Booking(String bookingId, GuestUser guest, ReceptionistUser receptionist, Trip trip, LocalDate bookingDate) {
        this.bookingId = bookingId;
        this.guest = guest;
        this.receptionist = receptionist;
        this.trip = trip;
        this.bookingDate = bookingDate;
        this.status = "CONFIRMED";
        this.rating = 0;
    }

    @Override
    public String getId() { return bookingId; }
    public GuestUser getGuest() { return guest; }
    public ReceptionistUser getReceptionist() { return receptionist; }
    public Trip getTrip() { return trip; }
    public LocalDate getBookingDate() { return bookingDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    // تطبيق دالة Payable الصحيحة باستدعاء دالة Trip
    @Override
    public double calculateTotalCost() {
        if ("CANCELLED".equals(status) || trip == null) {
            return 0.0;
        }
        return trip.getTripTotalCost(); // استدعاء آمن ومباشر من Trip
    }

    @Override
    public String toString() {
        String tripInfo = (trip != null) ? trip.getDestination() : "N/A";
        return String.format("Booking ID: %s | Guest: %s | Receptionist: %s | Trip: %s | Date: %s | Status: %s | Rating: %s | Total: $%.2f",
                bookingId, 
                (guest != null ? guest.getName() : "Unknown"), 
                (receptionist != null ? receptionist.getName() : "Self/Online"),
                tripInfo, 
                bookingDate, 
                status, 
                (rating > 0 ? rating + "/5" : "N/A"), 
                calculateTotalCost());
    }
}