package com.revup;


import com.revup.config.DBConnection;
import com.revup.dao.*;
import com.revup.model. *;
import com.revup.service.*;
import org.mindrot.jbcrypt.BCrypt;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Scanner;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    static Scanner input = new Scanner(System.in);
    static UserDAO users = new UserDAO();
    static VehicleDAO vehicles = new VehicleDAO();
    static CustomerDAO customers = new CustomerDAO();
    static SaleDAO sales = new SaleDAO();
    static AuthService auth = new AuthService();
    static CarStore store = new CarStore();
    static ReportService reports = new ReportService();
    static User currentUser;

    public static void main(String[] args) {
        System.out.println("\n========== WELCOME TO REVUP ==========");
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("[OK] Database Connected Successfully!");
        } catch (SQLException e) {
            System.out.println("[ERROR] Database Connection Failed!");
            System.out.println(e.getMessage());
            return;
        }
        while (true){
            try {
                if (currentUser == null) {
                    boolean firstTime = users.getAllUsers().isEmpty();
                    System.out.println("\n========== START MENU ==========");
                    if (firstTime) System.out.println("1.Register FIRST Manager");
                    else System.out.println("1.Login");
                    System.out.println("2.View available vehicles");
                    if (!firstTime) System.out.println("3. Register ");
                    System.out.println("0.Exit");
                    int option = number("Choose:");
                    if (option == 0) break;
                    if (option == 1) {
                        if (firstTime) firstManager(); else login();
                    } else if (option == 2) showVehicles();
                    else if (option == 3 && !firstTime) register();
                    else System.out.println("Invalid choice.");
                } else {
                    menu();
                }
            } catch (IllegalArgumentException e) {
                System.out.println("[VALIDATION ERROR] " + e.getMessage());
            } catch (SecurityException e) {
                System.out.println("[PERMISSION ERROR] " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("[DATABASE ERROR] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
        System.out.println("Goodbye from RevUP!");
    }

    static String ask(String message) {
        System.out.print(message);
        return input.nextLine().trim();
    }

    static int number(String message) {
        return Integer.parseInt(ask(message));
    }

    static BigDecimal money(String message) {
        return new BigDecimal(ask(message));
    }

    static void firstManager() throws SQLException {
        if (!users.getAllUsers().isEmpty()) {
            System.out.println("First Manager already exists.");
            return;
        }
        System.out.println("\n--- FIRST MANAGER SETUP ---");
        String username = ask("Username: ");
        String fullName = ask("Full name: ");
        String password = ask("Password: ");
        if (password.length() < 8 || password.length() > 72)
            throw new IllegalArgumentException("Password must be 8 to 72 characters.");
        Manager manager = new Manager(0, username,
                BCrypt.hashpw(password, BCrypt.gensalt(12)), fullName);
        users.addUser(manager);
        System.out.println("[SUCCESS] First Manager created. Please login.");
    }

    static void login() throws SQLException {
        System.out.println("\n--- LOGIN ---");
        User user = auth.login(ask("Username: "), ask("Password: "));
        if (user == null) System.out.println("Wrong username or password.");
        else {
            currentUser = user;
            System.out.println("Welcome " + user.getFullName() + " (" + user.getRole() + ")");
        }
    }

    static void register() throws SQLException {
        System.out.println("\n--- REGISTER (MANAGER APPROVAL) ---");
        String managerName = ask("Manager username: ");
        String managerPassword = ask("Manager password: ");
        // Check manager authentication first
        User manager = auth.login(managerName, managerPassword);
        if (!auth.isManager(manager)) {
            throw new SecurityException(
                    "Invalid manager username or password, or account is not a manager."
            );
        }
        System.out.println("[SUCCESS] Manager authenticated.");
        // Get new user information
        String role = ask("New account role (MANAGER / SALES_EMPLOYEE): ").trim().toUpperCase();

        String username = ask("New username: ");
        String fullName = ask("Full name: ");
        String password = ask("New password: ");

        User newUser;
        if (role.equals("MANAGER")) {
            newUser = new Manager(0, username, null, fullName);
        }
        else if (role.equals("SALES_EMPLOYEE")) {
            newUser = new SalesEmployee(0, username, null, fullName);
        }
        else {
            throw new IllegalArgumentException("Invalid role.");
        }

        auth.registerByManager(managerName, managerPassword, newUser, password);
        System.out.println("[SUCCESS] Account registered: " + username);
    }

    static void menu() throws SQLException {
        boolean manager = auth.isManager(currentUser);
        System.out.println("\n========== REVUP MAIN MENU ==========");
        System.out.println("Logged in: " + currentUser.getFullName() + " | " + currentUser.getRole());
        System.out.println("1. View vehicles");
        System.out.println("2. Search vehicles");
        System.out.println("3. View customers");
        System.out.println("4. View sales");
        if (auth.isSalesEmployee(currentUser)) System.out.println("5. Make sale");
        if (manager) {
            System.out.println("6. Manage vehicles");
            System.out.println("7. Manage customers");
            System.out.println("8. Manage users / Register");
            System.out.println("9. Reports");
        }
        System.out.println("0. Logout");
        int option = number("Choose: ");
        switch (option) {
            case 0: currentUser = null; System.out.println("Logged out."); break;
            case 1: showVehicles(); break;
            case 2: searchVehicles(); break;
            case 3: showCustomers(); break;
            case 4: showSales(); break;
            case 5: if (auth.isSalesEmployee(currentUser)) makeSale(); else denied(); break;
            case 6: if (manager) manageVehicles(); else denied(); break;
            case 7: if (manager) manageCustomers(); else denied(); break;
            case 8: if (manager) manageUsers(); else denied(); break;
            case 9: if (manager) reportMenu(); else denied(); break;
            default: System.out.println("Invalid choice.");
        }
    }

    static void denied() { System.out.println("[DENIED] You do not have permission."); }

    static void showVehicles() throws SQLException {
        System.out.println("\n--- VEHICLES ---");
        for (Vehicle v : vehicles.getAllVehicles()) System.out.println(v.displayDetails());
    }

    static void searchVehicles() throws SQLException {
        System.out.println("\n--- SEARCH VEHICLES (leave blank to skip) ---");
        SearchCriteria criteria = new SearchCriteria();
        String brand = ask("Brand: ");
        if (!brand.isEmpty()) criteria.setBrand(brand);
        String type = ask("Type (CAR / BIKE / MOTORBIKE): ");
        if (!type.isEmpty()) criteria.setVehicleType(type.toUpperCase());
        String minPrice = ask("Minimum price: ");
        if (!minPrice.isEmpty()) criteria.setMinPrice(new BigDecimal(minPrice));
        String maxPrice = ask("Maximum price: ");
        if (!maxPrice.isEmpty()) criteria.setMaxPrice(new BigDecimal(maxPrice));
        String minYear = ask("Minimum year: ");
        if (!minYear.isEmpty()) criteria.setMinYear(Integer.parseInt(minYear));
        String maxYear = ask("Maximum year: ");
        if (!maxYear.isEmpty()) criteria.setMaxYear(Integer.parseInt(maxYear));
        String available = ask("Available only? (yes/no/blank): ");
        if (available.equalsIgnoreCase("yes")) criteria.setAvailable(true);
        if (available.equalsIgnoreCase("no")) criteria.setAvailable(false);
        int count = 0;
        for (Vehicle v : vehicles.getAllVehicles()) {
            if (criteria.matches(v)) { System.out.println(v.displayDetails()); count++; }
        }
        System.out.println("Found " + count + " vehicle(s).");
    }

    static void showCustomers() throws SQLException {
        System.out.println("\n--- CUSTOMERS ---");
        for (Customer c : customers.getAllCustomers()) System.out.println(c.displayDetails());
    }

    static void showSales() throws SQLException {
        System.out.println("\n--- SALES HISTORY ---");
        for (Sale s : sales.getAllSales()) System.out.println(s.displaySaleDetails());
    }

    static void makeSale() throws SQLException {
        System.out.println("\n--- MAKE SALE ---");
        showCustomers();
        showVehicles();
        int customerId = number("Customer ID: ");
        int vehicleId = number("Vehicle ID: ");
        if (!ask("Confirm sale? (yes/no): ").equalsIgnoreCase("yes")) return;
        Sale sale = store.makeSale(customerId, vehicleId, currentUser.getUserId());
        System.out.println("[SUCCESS] Sale completed!");
        System.out.println(sale.displaySaleDetails());
    }

    static void manageVehicles() throws SQLException {
        System.out.println("\n--- MANAGE VEHICLES ---");
        System.out.println("1. Add  2. Update  3. Delete  4. View");
        int option = number("Choose: ");
        if (option == 1) {
            Vehicle v = readVehicle(0, true);
            vehicles.addVehicle(v);
            System.out.println("[SUCCESS] Added vehicle ID: " + v.getVehicleId());
        } else if (option == 2) {
            showVehicles();
            int id = number("Vehicle ID to update: ");
            Vehicle old = vehicles.getVehicleById(id);
            if (old == null) { System.out.println("Vehicle not found."); return; }
            Vehicle v = readVehicle(id, old.isAvailable());
            System.out.println(vehicles.updateVehicle(v) ? "[SUCCESS] Updated." : "Not found.");
        } else if (option == 3) {
            int id = number("Vehicle ID to delete: ");
            if (ask("Confirm? (yes/no): ").equalsIgnoreCase("yes"))
                System.out.println(vehicles.deleteVehicle(id) ? "[SUCCESS] Deleted." : "Not found.");
        } else if (option == 4) showVehicles();
    }

    static Vehicle readVehicle(int id, boolean available) {
        String type = ask("Type (CAR / BIKE / MOTORBIKE): ").toUpperCase();
        String brand = ask("Brand: ");
        String model = ask("Model: ");
        int year = number("Year: ");
        BigDecimal price = money("Price: ");
        String color = ask("Color: ");
        if (type.equals("CAR")) {
            int passengers = number("Passengers: ");
            String transmission = ask("Transmission (Automatic/Manual/Electric) : ");
            String fuel = ask("Fuel type (Petrol/Diesel/Gas/Electric) : ");
            return new Car(id, brand, model, year, price, color, available,
                    passengers, transmission, fuel);
        }
        if (type.equals("BIKE")) {
            String bikeType = ask("Bike type: ");
            boolean gears = ask("Has gears? (yes/no): ").equalsIgnoreCase("yes");
            int gearCount = number("Number of gears (0 if none): ");
            return new Bike(id, brand, model, year, price, color, available,
                    bikeType, gears, gearCount);
        }
        if (type.equals("MOTORBIKE")) {
            int engine = number("Engine capacity: ");
            String transmission = ask("Transmission: ");
            return new Motorbike(id, brand, model, year, price, color, available,
                    engine, transmission);
        }
        throw new IllegalArgumentException("Invalid vehicle type.");
    }

    static void manageCustomers() throws SQLException {
        System.out.println("\n--- MANAGE CUSTOMERS ---");
        System.out.println("1. Add  2. Update  3. Delete  4. View");
        int option = number("Choose: ");
        if (option == 1) {
            Customer c = new Customer(0, ask("Name: "), ask("Phone: "),
                    ask("Email: "), BigDecimal.ZERO);
            customers.addCustomer(c);
            System.out.println("[SUCCESS] Customer ID: " + c.getCustomerId());
        } else if (option == 2) {
            showCustomers();
            Customer c = customers.getCustomerById(number("Customer ID: "));
            if (c == null) { System.out.println("Customer not found."); return; }
            c.setName(ask("New name: "));
            c.setPhone(ask("New phone: "));
            c.setEmail(ask("New email: "));
            System.out.println(customers.updateCustomer(c) ? "[SUCCESS] Updated." : "Not found.");
        } else if (option == 3) {
            int id = number("Customer ID to delete: ");
            if (ask("Confirm? (yes/no): ").equalsIgnoreCase("yes"))
                System.out.println(customers.deleteCustomer(id) ? "[SUCCESS] Deleted." : "Not found.");
        } else if (option == 4) showCustomers();
    }

    static void manageUsers() throws SQLException {
        System.out.println("\n--- MANAGE USERS ---");
        System.out.println("1. Register  2. View  3. Update name  4. Delete");
        int option = number("Choose: ");
        if (option == 1) register();
        else if (option == 2) {
            for (User u : users.getAllUsers()) System.out.println(u.displayDetails());
        } else if (option == 3) {
            User u = users.getUserById(number("User ID: "));
            if (u == null) { System.out.println("User not found."); return; }
            u.setFullName(ask("New full name: "));
            System.out.println(users.updateUser(u) ? "[SUCCESS] Updated." : "Not found.");
        } else if (option == 4) {
            int id = number("User ID to delete: ");
            User u = users.getUserById(id);
            if (u == null) { System.out.println("User not found."); return; }
            if (u.getUserId() == currentUser.getUserId()) {
                System.out.println("Cannot delete your own logged-in account."); return;
            }
            if (u.getRole().equals("MANAGER")) {
                int managerCount = 0;
                for (User other : users.getAllUsers())
                    if (other.getRole().equals("MANAGER")) managerCount++;
                if (managerCount <= 1) { System.out.println("Cannot delete the last Manager."); return; }
            }
            if (ask("Confirm? (yes/no): ").equalsIgnoreCase("yes"))
                System.out.println(users.deleteUser(id) ? "[SUCCESS] Deleted." : "Not found.");
        }
    }

    static void reportMenu() throws SQLException {
        System.out.println("\n--- MANAGER REPORTS ---");
        System.out.println("1. Inventory  2. Sales  3. Revenue  4. Top customers");
        int option = number("Choose: ");
        switch (option) {
            case 1: reports.inventoryReport(currentUser); break;
            case 2: reports.salesReport(currentUser); break;
            case 3: reports.revenueReport(currentUser); break;
            case 4: reports.topCustomersReport(currentUser); break;
            default: System.out.println("Invalid choice.");
        }
    }
}

