package bus.ticket.booking.sysytem;
import java.io.*;

public abstract class User implements Identifiable, Serializable  {
    private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private String email;
    private String role;

    public User(String id, String name, String email, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    @Override
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s | Email: %s | Role: %s", id, name, email, role);
    }
}