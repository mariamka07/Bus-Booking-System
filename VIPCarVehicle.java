package bus.ticket.booking.sysytem;

public class VIPCarVehicle extends Vehicle {
    private boolean luxuryFeatures;

    public VIPCarVehicle(String id, String model, String category, double basePrice, boolean luxuryFeatures) {
        super(id, model, category, basePrice);
        this.luxuryFeatures = luxuryFeatures;
    }

    @Override
    public String getVehicleType() { return "VIP Car"; }

    @Override
    public String toString() {
        return super.toString() + " | Luxury: " + (luxuryFeatures ? "Yes" : "No");
    }
    
}