package bus.ticket.booking.sysytem;
import java.io.*;

public abstract class Vehicle implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String model;
    private String category;
    private double basePrice;

    public Vehicle(String id, String model, String category, double basePrice) {
        this.id = id;
        this.model = model;
        this.category = category;
        this.basePrice = basePrice;
    }

    @Override
    public String getId() { return id; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }

    public abstract String getVehicleType();

    @Override
    public String toString() {
        return String.format("ID: %s | Type: %s | Model: %s | Category: %s | Base Rate: $%.2f", 
                id, getVehicleType(), model, category, basePrice);
    }
}