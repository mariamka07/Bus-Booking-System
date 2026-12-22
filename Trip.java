package bus.ticket.booking.sysytem;

import java.io.*;
import java.time.LocalDate;
import java.util.*;


public class Trip implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String destination;
    private String category;
    private double price;
    private Vehicle assignedVehicle;

    public Trip(String id, String destination, String category, double price, Vehicle assignedVehicle) {
        this.id = id;
        this.destination = destination;
        this.category = category;
        this.price = price;
        this.assignedVehicle = assignedVehicle;
    }

    @Override
    public String getId() { return id; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public Vehicle getAssignedVehicle() { return assignedVehicle; }
    public void setAssignedVehicle(Vehicle vehicle) { this.assignedVehicle = vehicle; }

    // دالة مساعدة لحساب التكلفة الإجمالية للرحلة شاملة المركبة
    public double getTripTotalCost() {
        double vehicleCost = (assignedVehicle != null) ? assignedVehicle.getBasePrice() : 0.0;
        return price + vehicleCost;
    }

    @Override
    public String toString() {
        String vehicleStr = (assignedVehicle != null) ? assignedVehicle.getModel() : "Unassigned";
        return String.format("Trip ID: %s | Destination: %s | Category: %s | Price: $%.2f | Vehicle: %s",
                id, destination, category, price, vehicleStr);
    }
}