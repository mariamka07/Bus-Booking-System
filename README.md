# Bus Ticket Booking System

**SWE211 – Object Oriented Programming**

**Team members:** Joumana Mamdouh, Mariam Mohamed Ali, Yousra Aly, AbdelRahman Mohamed, Raghad Hossameldin

## Introduction

Bus Ticket Booking System is a Java application for a travel agency. It manages users, vehicles, trips and bookings, produces reports, and saves its data to a file. It has a console menu and a JavaFX graphical interface.

## User Roles

| Role | What the user can do |
|---|---|
| Admin | Add, edit, remove and search vehicles, trips and users; view vehicle, trip, user and revenue reports |
| Receptionist | Create and cancel bookings, calculate payments, list all bookings |
| Guest | View booking history and rate a booking |

## Class Design

| Type | Kind | Responsibility |
|---|---|---|
| Identifiable | Interface | Provides `getId()` |
| Payable | Interface | Provides `calculateTotalCost()` |
| Reportable | Interface | Provides `generateReport()` |
| User | Abstract class | ID, name, email and role |
| AdminUser, ReceptionistUser, GuestUser | Subclasses of User | One class for each role |
| Vehicle | Abstract class | ID, model, category, base price; declares `getVehicleType()` |
| BusVehicle | Subclass of Vehicle | Adds seating capacity |
| VIPCarVehicle | Subclass of Vehicle | Adds a luxury features flag |
| Trip | Class | Destination, category, price and assigned vehicle |
| Booking | Class | Links a guest, receptionist and trip with date, status and rating |
| TravelAgencySystem | Class | Holds all lists; management, reports and file handling |
| SystemException | Exception | Custom error messages |
| AnalyticsThread | Runnable | Background message while a report is prepared |
| BusTicketBookingSysytem | Main class | Console menus |
| BusFX | JavaFX Application | Graphical interface |

### Relationships

- **Inheritance:** the three user classes extend User; BusVehicle and VIPCarVehicle extend Vehicle.
- **Association:** a Trip has an optional Vehicle; a Booking has a GuestUser, a ReceptionistUser and a Trip.
- **Composition of the system:** TravelAgencySystem keeps a list each of users, vehicles, trips and bookings.

## OOP Concepts Used

- **Encapsulation:** fields are private and accessed through getters and setters.
- **Inheritance:** shared data lives in User and Vehicle.
- **Polymorphism:** `getVehicleType()` and `toString()` behave differently for each vehicle.
- **Abstraction:** abstract classes and interfaces define what objects must do.
- **Exception handling:** SystemException reports cases such as a missing trip or an invalid ID.
- **Collections and streams:** ArrayList stores the objects; streams search and count them.
- **Multithreading:** AnalyticsThread runs on its own thread.
- **Serialization:** objects are written to `agency_data.dat`.

## Main Operations

### Pricing

The cost of a trip is its price plus the base price of its vehicle. A cancelled booking costs 0.

```java
public double getTripTotalCost() {
    double vehicleCost = (assignedVehicle != null) ? assignedVehicle.getBasePrice() : 0.0;
    return price + vehicleCost;
}
```

### Booking

The receptionist enters a booking ID, a guest ID and a trip ID. The booking is created with today's date and the status CONFIRMED. Cancelling changes the status to CANCELLED.

### Reports

| Report | Content |
|---|---|
| Vehicle | Number of bookings per vehicle in a date range |
| Trip | Number of bookings per trip in a date range |
| User | Bookings handled by each receptionist and made by each guest |
| Revenue | Count, total and average of confirmed bookings in a date range |

### Saving and Loading

Data is loaded when the program starts and saved on exit (Save & Exit in the console, or closing the JavaFX window). If no users exist, three default accounts are added.

## User Guide

1. Add the JavaFX SDK to the project and set the VM options: `--module-path <javafx lib> --add-modules javafx.controls`.
2. Run `BusFX` (or `BusTicketBookingSysytem` for the console version).
3. Enter an ID and choose the matching role: `U1` (Admin), `U2` (Receptionist), `U3` (Guest).
4. As Admin, add a vehicle first, then a trip that uses it.
5. As Receptionist, create a booking for a guest.
6. As Guest, view the booking and rate it.

## Future Improvements

- Password login for each user.
- Seat selection that respects bus capacity.
- A database instead of a data file.
