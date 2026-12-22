package bus.ticket.booking.sysytem;
public class ReceptionistUser extends User {
    public ReceptionistUser(String id, String name, String email) {
        super(id, name, email, "RECEPTIONIST");
    }
}