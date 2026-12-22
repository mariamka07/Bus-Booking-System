package bus.ticket.booking.sysytem;

public class BusVehicle extends Vehicle {
    private int seatingCapacity;

    public BusVehicle(String id, String model, String category, double basePrice, int seatingCapacity) {
        super(id, model, category, basePrice);
        this.seatingCapacity = seatingCapacity;
    }

    public int getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(int capacity) { this.seatingCapacity = capacity; }

    @Override
    public String getVehicleType() { return "Bus"; }

    @Override
    public String toString() {
        return super.toString() + " | Seats: " + seatingCapacity;
    }
    
}