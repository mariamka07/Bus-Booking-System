package bus.ticket.booking.sysytem;
public class AdminUser extends User {
 public AdminUser(String id, String name, String email) {
        super(id, name, email, "ADMIN");
    }
    
}