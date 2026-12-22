package bus.ticket.booking.sysytem;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.List;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class BusFx extends Application implements EventHandler<ActionEvent> {
    TravelAgencySystem system = new TravelAgencySystem();

    TextField txtLogin;
    Button btnAdmin, btnReceptionist, btnGuest;
    Label lblMessage;

    static final String BUTTON_STYLE = "-fx-background-color: #1F3864; -fx-text-fill: white; -fx-font-size: 13px;";
    static final String PAGE_STYLE = "-fx-background-color: #F4F6FA;";

    interface Task {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        txtLogin = field("Your ID (U1, U2 or U3)");
        txtLogin.setMaxWidth(300);
        btnAdmin = styled(new Button("Admin"));
        btnReceptionist = styled(new Button("Receptionist"));
        btnGuest = styled(new Button("Guest"));
        lblMessage = new Label();
        lblMessage.setTextFill(Color.RED);

        btnAdmin.setOnAction(this);
        btnReceptionist.setOnAction(this);
        btnGuest.setOnAction(this);

        HBox buttons = new HBox(10, btnAdmin, btnReceptionist, btnGuest);
        buttons.setAlignment(Pos.CENTER);
        VBox root = new VBox(12, title("Bus Ticket Booking System"),
                new Label("Enter your ID and choose your role"), txtLogin, buttons, lblMessage);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setStyle(PAGE_STYLE);

        primaryStage.setScene(new Scene(root, 600, 380));
        primaryStage.setTitle("Bus Ticket Booking System");
        primaryStage.show();
    }

    @Override
    public void handle(ActionEvent e) {
        User u = system.findUserById(txtLogin.getText().trim());
        lblMessage.setText("");
        if (e.getSource() == btnAdmin && u instanceof AdminUser) {
            adminWindow();
        } else if (e.getSource() == btnReceptionist && u instanceof ReceptionistUser) {
            receptionistWindow((ReceptionistUser) u);
        } else if (e.getSource() == btnGuest && u instanceof GuestUser) {
            guestWindow((GuestUser) u);
        } else {
            lblMessage.setText("Invalid ID for this role");
        }
    }

    // save the data when the program is closed
    @Override
    public void stop() {
        system.saveData();
    }

    // ---------- small helpers ----------

    Button styled(Button b) {
        b.setStyle(BUTTON_STYLE);
        return b;
    }

    Label title(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        l.setTextFill(Color.web("#1F3864"));
        return l;
    }

    TextField field(String prompt) {
        TextField txt = new TextField();
        txt.setPromptText(prompt);
        return txt;
    }

    TextArea output() {
        TextArea out = new TextArea();
        out.setEditable(false);
        out.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px;");
        VBox.setVgrow(out, Priority.ALWAYS);
        return out;
    }

    // green message for success, red message for errors
    void say(Label msg, String text, boolean ok) {
        msg.setTextFill(ok ? Color.web("#2E7D32") : Color.web("#C62828"));
        msg.setText(text == null ? "Please check your input" : text);
    }

    String read(TextField field) throws SystemException {
        String s = field.getText().trim();
        if (s.isEmpty()) throw new SystemException("Please fill: " + field.getPromptText());
        return s;
    }

    double number(TextField field) throws SystemException {
        try {
            return Double.parseDouble(read(field));
        } catch (NumberFormatException e) {
            throw new SystemException(field.getPromptText() + " must be a number");
        }
    }

    Button button(String text, Label msg, Task task) {
        Button btn = styled(new Button(text));
        btn.setOnAction(e -> {
            try {
                task.run();
            } catch (NumberFormatException ex) {
                say(msg, "Please enter a valid number", false);
            } catch (Exception ex) {
                say(msg, ex.getMessage(), false);
            }
        });
        return btn;
    }

    void show(TextArea out, List<?> list) {
        out.setText(list.isEmpty() ? "Nothing found" : "");
        for (Object o : list) out.appendText(o + "\n");
    }

    void openWindow(String title, VBox root) {
        root.setPadding(new Insets(15));
        root.setStyle(PAGE_STYLE);
        Stage stage = new Stage();
        stage.setScene(new Scene(root, 1100, 750));
        stage.setTitle(title);
        stage.show();
    }

    // the reports print to the console, so we redirect the output to the text area
    void report(TextArea out, Task task) throws Exception {
        PrintStream old = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        System.setOut(new PrintStream(bytes));
        try {
            task.run();
        } finally {
            System.setOut(old);
        }
        out.setText(bytes.toString());
    }

    // ---------- admin ----------

    void adminWindow() {
        TextArea out = output();
        Label msg = new Label();

        ComboBox<String> what = new ComboBox<>();
        what.getItems().addAll("Vehicle", "Trip", "User");
        what.setValue("Vehicle");
        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Bus", "VIP Car");
        type.setValue("Bus");

        TextField id = field("ID");
        TextField name = field("Model");
        TextField info = field("Category");
        TextField price = field("Price");
        TextField extra = field("Seating capacity");
        DatePicker from = new DatePicker(LocalDate.now().minusMonths(1));
        DatePicker to = new DatePicker(LocalDate.now());

        // changes the hints and disables the fields that are not needed
        Runnable refresh = () -> {
            String w = what.getValue();
            String t = type.getValue();
            price.setDisable(w.equals("User"));
            extra.setDisable(w.equals("User"));
            type.setDisable(w.equals("Trip"));
            if (w.equals("Vehicle")) {
                name.setPromptText("Model");
                info.setPromptText("Category");
                extra.setPromptText("Bus".equals(t) ? "Seating capacity" : "Luxury (true/false)");
            } else if (w.equals("Trip")) {
                name.setPromptText("Destination");
                info.setPromptText("Category");
                extra.setPromptText("Vehicle ID");
            } else {
                name.setPromptText("Name");
                info.setPromptText("Email");
            }
        };
        what.setOnAction(e -> {
            type.getItems().clear();
            if (what.getValue().equals("Vehicle")) type.getItems().addAll("Bus", "VIP Car");
            else if (what.getValue().equals("User")) type.getItems().addAll("Admin", "Receptionist", "Guest");
            if (!type.getItems().isEmpty()) type.setValue(type.getItems().get(0));
            refresh.run();
        });
        type.setOnAction(e -> refresh.run());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.addRow(0, new Label("Manage:"), what, new Label("Type:"), type);
        form.addRow(1, new Label("ID:"), id, new Label("Name:"), name);
        form.addRow(2, new Label("Details:"), info, new Label("Price:"), price);
        form.addRow(3, new Label("Extra:"), extra);

        Button add = button("Add", msg, () -> {
            String i = read(id), n = read(name), c = read(info), t = type.getValue();
            if (what.getValue().equals("Vehicle")) {
                if (t.equals("Bus"))
                    system.addVehicle(new BusVehicle(i, n, c, number(price), Integer.parseInt(read(extra))));
                else
                    system.addVehicle(new VIPCarVehicle(i, n, c, number(price), Boolean.parseBoolean(read(extra))));
                show(out, system.getVehicles());
            } else if (what.getValue().equals("Trip")) {
                Vehicle v = system.findVehicleById(read(extra));
                if (v == null) throw new SystemException("Vehicle not found");
                system.addTrip(new Trip(i, n, c, number(price), v));
                show(out, system.getTrips());
            } else {
                if (t.equals("Admin")) system.addUser(new AdminUser(i, n, c));
                else if (t.equals("Receptionist")) system.addUser(new ReceptionistUser(i, n, c));
                else system.addUser(new GuestUser(i, n, c));
                show(out, system.getUsers());
            }
            say(msg, "Added successfully", true);
        });

        Button edit = button("Edit", msg, () -> {
            String i = read(id), n = read(name), c = read(info);
            if (what.getValue().equals("Vehicle")) {
                Vehicle v = system.findVehicleById(i);
                if (v == null) throw new SystemException("Vehicle not found");
                v.setBasePrice(number(price));
                v.setModel(n);
                v.setCategory(c);
                show(out, system.getVehicles());
            } else if (what.getValue().equals("Trip")) {
                Trip t = system.findTripById(i);
                if (t == null) throw new SystemException("Trip not found");
                t.setPrice(number(price));
                t.setDestination(n);
                t.setCategory(c);
                show(out, system.getTrips());
            } else {
                User u = system.findUserById(i);
                if (u == null) throw new SystemException("User not found");
                u.setName(n);
                u.setEmail(c);
                show(out, system.getUsers());
            }
            say(msg, "Updated successfully", true);
        });

        Button remove = button("Remove", msg, () -> {
            if (what.getValue().equals("Vehicle")) system.removeVehicle(read(id));
            else if (what.getValue().equals("Trip")) system.removeTrip(read(id));
            else system.removeUser(read(id));
            out.setText("");
            say(msg, "Removed successfully", true);
        });

        // an empty ID field lists everything
        Button search = button("Search / List", msg, () -> {
            String q = id.getText().trim();
            if (what.getValue().equals("Vehicle")) show(out, system.searchVehicles(q));
            else if (what.getValue().equals("Trip")) show(out, system.searchTrips(q));
            else show(out, system.searchUsers(q));
            say(msg, "Search finished", true);
        });

        Button clear = button("Clear Fields", msg, () -> {
            id.clear();
            name.clear();
            info.clear();
            price.clear();
            extra.clear();
            msg.setText("");
        });

        Button vehicles = button("Vehicle Report", msg,
                () -> report(out, () -> system.generateVehicleReports(from.getValue(), to.getValue())));
        Button trips = button("Trip Report", msg,
                () -> report(out, () -> system.generateTripReports(from.getValue(), to.getValue())));
        Button users = button("User Report", msg,
                () -> report(out, () -> system.generateUserReports()));
        Button revenue = button("Revenue Report", msg,
                () -> report(out, () -> system.generateRevenueReports(from.getValue(), to.getValue())));

        HBox row1 = new HBox(10, add, edit, remove, search, clear);
        HBox dates = new HBox(10, new Label("From:"), from, new Label("To:"), to);
        dates.setAlignment(Pos.CENTER_LEFT);
        HBox row2 = new HBox(10, vehicles, trips, users, revenue);

        openWindow("Admin", new VBox(10, title("Admin Dashboard"), form, row1, new Separator(),
                new Label("Reports"), dates, row2, msg, out));
    }

    // ---------- receptionist ----------

    void receptionistWindow(ReceptionistUser receptionist) {
        TextArea out = output();
        Label msg = new Label();
        TextField bookingId = field("Booking ID");
        TextField guestId = field("Guest ID");
        TextField tripId = field("Trip ID");

        Button create = button("Create Booking", msg, () -> {
            User g = system.findUserById(read(guestId));
            if (!(g instanceof GuestUser)) throw new SystemException("Invalid Guest ID");
            Trip t = system.findTripById(read(tripId));
            if (t == null) throw new SystemException("Trip not found");
            Booking b = new Booking(read(bookingId), (GuestUser) g, receptionist, t, LocalDate.now());
            system.addBooking(b);
            show(out, system.getBookings());
            say(msg, "Booking created. Total price: $" + b.calculateTotalCost(), true);
        });
        Button cancel = button("Cancel Booking", msg, () -> {
            Booking b = system.findBookingById(read(bookingId));
            if (b == null) throw new SystemException("Booking not found");
            b.setStatus("CANCELLED");
            show(out, system.getBookings());
            say(msg, "Booking cancelled", true);
        });
        Button pay = button("Calculate Payment", msg, () -> {
            Booking b = system.findBookingById(read(bookingId));
            if (b == null) throw new SystemException("Booking not found");
            say(msg, "Total cost to pay: $" + b.calculateTotalCost(), true);
        });
        Button trips = button("Show Trips", msg, () -> show(out, system.getTrips()));
        Button all = button("All Bookings", msg, () -> show(out, system.getBookings()));

        HBox fields = new HBox(10, bookingId, guestId, tripId);
        HBox row = new HBox(10, create, cancel, pay, trips, all);
        show(out, system.getTrips());
        openWindow("Receptionist - " + receptionist.getName(),
                new VBox(10, title("Welcome, " + receptionist.getName()), fields, row, msg, out));
    }

    // ---------- guest ----------

    void guestWindow(GuestUser guest) {
        TextArea out = output();
        Label msg = new Label();
        TextField bookingId = field("Booking ID");
        ComboBox<Integer> rating = new ComboBox<>();
        rating.getItems().addAll(1, 2, 3, 4, 5);
        rating.setValue(5);

        Button history = button("My Bookings", msg,
                () -> show(out, system.getBookingsByGuest(guest.getId())));
        Button rate = button("Rate Booking", msg, () -> {
            Booking b = system.findBookingById(read(bookingId));
            if (b == null || !b.getGuest().getId().equals(guest.getId()))
                throw new SystemException("Booking not found");
            b.setRating(rating.getValue());
            show(out, system.getBookingsByGuest(guest.getId()));
            say(msg, "Thank you for your rating", true);
        });

        show(out, system.getBookingsByGuest(guest.getId()));
        openWindow("Guest - " + guest.getName(),
                new VBox(10, title("Welcome, " + guest.getName()),
                        new HBox(10, bookingId, new Label("Rating:"), rating),
                        new HBox(10, history, rate), msg, out));
    }
}