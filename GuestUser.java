package bus.ticket.booking.sysytem;

/**
 *
 * @author ElQasaby
 */
public class GuestUser extends User {
    public GuestUser(String id, String name, String email) {
        super(id, name, email, "GUEST");
    }
}
