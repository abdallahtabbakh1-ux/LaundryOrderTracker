import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Scanner;
import java.util.NoSuchElementException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class LaundryOrderTracker {
    static Scanner input = new Scanner(System.in);
    static SecureRandom random = new SecureRandom();

    static final int MAX_ORDERS = 500;
    static final int MAX_USERS = 50;
    static final int HASH_ITERATIONS = 120000;

    static Order[] orders = new Order[MAX_ORDERS];
    static User[] users = new User[MAX_USERS];
    static int orderCount = 0;
    static int userCount = 0;
    static int nextOrderId = 1001;

    public static void main(String[] args) {
        addInitialUser("owner", "Owner123!", "OWNER");
        addInitialUser("staff", "Staff123!", "STAFF");

        System.out.println("====================================");
        System.out.println("       WHITE CLEAN - ORDER TRACKER");
        System.out.println("====================================");
        System.out.println("Demo owner login: owner / Owner123!");
        System.out.println("Demo staff login: staff / Staff123!");
        System.out.println("These are demonstration accounts. Change them before real use.\n");

        try {
            while (true) {
                User currentUser = login();

                if (currentUser == null) {
                    System.out.println("Program closed.");
                    break;
                }

                boolean loggedIn = true;

                while (loggedIn) {
                    showMenu(currentUser);
                    int maximumChoice = currentUser.role.equals("OWNER") ? 9 : 5;
                    int choice = readInt("Choose an option: ", 0, maximumChoice);

                    switch (choice) {
                        case 1:
                            createOrder();
                            break;
                        case 2:
                            searchOrders();
                            break;
                        case 3:
                            updateOrderStatus();
                            break;
                        case 4:
                            showReadyAndUnpaidOrders();
                            break;
                        case 5:
                            recordPayment();
                            break;
                        case 6:
                            if (currentUser.role.equals("OWNER")) {
                                deleteOrder();
                            }
                            break;
                        case 7:
                            if (currentUser.role.equals("OWNER")) {
                                showDailyRevenue();
                            }
                            break;
                        case 8:
                            if (currentUser.role.equals("OWNER")) {
                                addStaff();
                            }
                            break;
                        case 9:
                            if (currentUser.role.equals("OWNER")) {
                                removeStaff();
                            }
                            break;
                        case 0:
                            System.out.println("Logged out successfully.\n");
                            loggedIn = false;
                            break;
                        default:
                            System.out.println("Invalid menu option.");
                    }
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nNo more input was available. Program closed safely.");
        }
    }

    // -------------------- LOGIN AND USER ACCOUNTS --------------------

    static User login() {
        int attempts = 0;

        while (attempts < 3) {
            System.out.println("\n--- LOGIN ---");
            String username = readNonEmpty("Username: ");
            System.out.print("Password: ");
            char[] password = input.nextLine().toCharArray();

            User foundUser = findUser(username);
            boolean correctPassword = false;

            if (foundUser != null) {
                byte[] enteredHash = hashPassword(password, foundUser.salt);
                if (enteredHash != null) {
                    correctPassword = MessageDigest.isEqual(foundUser.passwordHash, enteredHash);
                }
            }

            Arrays.fill(password, '\0');

            if (foundUser != null && correctPassword) {
                System.out.println("Login successful. Welcome, " + foundUser.username + "!");
                return foundUser;
            } else {
                attempts++;
                System.out.println("Invalid username or password.");
                System.out.println("Attempts remaining: " + (3 - attempts));
            }
        }

        System.out.println("Too many failed login attempts.");
        return null;
    }

    static void addInitialUser(String username, String password, String role) {
        createUser(username, password.toCharArray(), role);
    }

    static boolean createUser(String username, char[] password, String role) {
        if (userCount >= MAX_USERS) {
            Arrays.fill(password, '\0');
            System.out.println("Cannot add another user. The user limit has been reached.");
            return false;
        }

        byte[] salt = new byte[16];
        random.nextBytes(salt);
        byte[] passwordHash = hashPassword(password, salt);
        Arrays.fill(password, '\0');

        if (passwordHash == null) {
            System.out.println("The security service is unavailable. The account was not created.");
            return false;
        }

        users[userCount] = new User(username, role, salt, passwordHash);
        userCount++;
        return true;
    }

    static byte[] hashPassword(char[] password, byte[] salt) {
        PBEKeySpec passwordSpec = new PBEKeySpec(password, salt, HASH_ITERATIONS, 256);

        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(passwordSpec).getEncoded();
        } catch (GeneralSecurityException e) {
            return null;
        } finally {
            passwordSpec.clearPassword();
        }
    }

    static User findUser(String username) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].username.equalsIgnoreCase(username)) {
                return users[i];
            }
        }
        return null;
    }

    // -------------------- MENUS --------------------

    static void showMenu(User currentUser) {
        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("Logged in as: " + currentUser.username + " (" + currentUser.role + ")");
        System.out.println("1. Create a new order");
        System.out.println("2. Search for an order");
        System.out.println("3. Update order status");
        System.out.println("4. View ready and unpaid orders");
        System.out.println("5. Record a payment");

        if (currentUser.role.equals("OWNER")) {
            System.out.println("6. Delete an order");
            System.out.println("7. View today's revenue");
            System.out.println("8. Add a staff account");
            System.out.println("9. Remove a staff account");
        }

        System.out.println("0. Logout");
        System.out.println("===============================");
    }

    // -------------------- ORDER FEATURES --------------------

    static void createOrder() {
        if (orderCount >= MAX_ORDERS) {
            System.out.println("Cannot create an order. The order limit has been reached.");
            return;
        }

        System.out.println("\n--- CREATE NEW ORDER ---");
        String name = readNonEmpty("Customer name: ");
        String phone = readPhone();
        int itemCount = readInt("Number of items (1-50): ", 1, 50);

        System.out.println("Service options:");
        System.out.println("1. Washing");
        System.out.println("2. Dry Cleaning");
        System.out.println("3. Ironing");
        int service = readInt("Choose service (1-3): ", 1, 3);
        double totalPrice = readPositiveAmount("Total price in EGP: ");

        orders[orderCount] = new Order(nextOrderId, name, phone, itemCount,
                service, totalPrice, LocalDate.now());

        System.out.println("Order created successfully.");
        System.out.println("Your order ID is: " + nextOrderId);
        System.out.println("Starting status: Received | Payment: Unpaid");

        orderCount++;
        nextOrderId++;
    }

    static void searchOrders() {
        System.out.println("\n--- SEARCH ORDERS ---");
        String searchText = readNonEmpty("Enter an order ID or customer name: ").toLowerCase();
        boolean found = false;

        for (int i = 0; i < orderCount; i++) {
            boolean idMatches = String.valueOf(orders[i].id).equals(searchText);
            boolean nameMatches = orders[i].customerName.toLowerCase().contains(searchText);

            if (idMatches || nameMatches) {
                showOrder(orders[i]);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching orders were found.");
        }
    }

    static void updateOrderStatus() {
        System.out.println("\n--- UPDATE ORDER STATUS ---");
        int orderId = readInt("Enter order ID: ", 1, Integer.MAX_VALUE);
        Order selectedOrder = findOrder(orderId);

        if (selectedOrder == null) {
            System.out.println("No order exists with that ID.");
            return;
        }

        System.out.println("1. Received");
        System.out.println("2. Washing");
        System.out.println("3. Ready");
        System.out.println("4. Collected");
        int statusChoice = readInt("Choose the new status (1-4): ", 1, 4);

        switch (statusChoice) {
            case 1:
                selectedOrder.status = "Received";
                break;
            case 2:
                selectedOrder.status = "Washing";
                break;
            case 3:
                selectedOrder.status = "Ready";
                break;
            case 4:
                selectedOrder.status = "Collected";
                break;
            default:
                System.out.println("Invalid status.");
                return;
        }

        System.out.println("Order status updated successfully.");
        showOrder(selectedOrder);
    }

    static void showReadyAndUnpaidOrders() {
        System.out.println("\n--- READY ORDERS: " + countOrdersRecursive(0, 1) + " ---");
        boolean readyFound = false;

        for (int i = 0; i < orderCount; i++) {
            if (orders[i].status.equals("Ready")) {
                showOrder(orders[i]);
                readyFound = true;
            }
        }

        if (!readyFound) {
            System.out.println("There are no ready orders.");
        }

        System.out.println("\n--- UNPAID ORDERS: " + countOrdersRecursive(0, 2) + " ---");
        boolean unpaidFound = false;

        for (int i = 0; i < orderCount; i++) {
            if (!orders[i].paid) {
                showOrder(orders[i]);
                unpaidFound = true;
            }
        }

        if (!unpaidFound) {
            System.out.println("There are no unpaid orders.");
        }
    }

    // This small recursive method counts orders that match a filter.
    // Filter 1 means Ready orders. Filter 2 means Unpaid orders.
    static int countOrdersRecursive(int index, int filter) {
        if (index >= orderCount) {
            return 0;
        }

        boolean matches = false;

        if (filter == 1 && orders[index].status.equals("Ready")) {
            matches = true;
        } else if (filter == 2 && !orders[index].paid) {
            matches = true;
        }

        int currentOrder = matches ? 1 : 0;
        return currentOrder + countOrdersRecursive(index + 1, filter);
    }

    static void recordPayment() {
        System.out.println("\n--- RECORD PAYMENT ---");
        int orderId = readInt("Enter order ID: ", 1, Integer.MAX_VALUE);
        Order selectedOrder = findOrder(orderId);

        if (selectedOrder == null) {
            System.out.println("No order exists with that ID.");
        } else if (selectedOrder.paid) {
            System.out.println("This order has already been paid.");
        } else {
            selectedOrder.paid = true;
            selectedOrder.paidDate = LocalDate.now();
            System.out.println("Payment recorded successfully: " + selectedOrder.totalPrice + " EGP.");
        }
    }

    static void deleteOrder() {
        System.out.println("\n--- DELETE ORDER ---");
        int orderId = readInt("Enter order ID to delete: ", 1, Integer.MAX_VALUE);
        int orderIndex = findOrderIndex(orderId);

        if (orderIndex == -1) {
            System.out.println("No order exists with that ID.");
            return;
        }

        for (int i = orderIndex; i < orderCount - 1; i++) {
            orders[i] = orders[i + 1];
        }

        orders[orderCount - 1] = null;
        orderCount--;
        System.out.println("Order deleted successfully.");
    }

    static void showDailyRevenue() {
        double revenue = 0;
        int paidOrders = 0;
        LocalDate today = LocalDate.now();

        for (int i = 0; i < orderCount; i++) {
            if (orders[i].paid && today.equals(orders[i].paidDate)) {
                revenue = revenue + orders[i].totalPrice;
                paidOrders++;
            }
        }

        System.out.println("\n--- TODAY'S REVENUE ---");
        System.out.println("Date: " + today);
        System.out.println("Paid orders today: " + paidOrders);
        System.out.printf("Total revenue: %.2f EGP%n", revenue);
    }

    static Order findOrder(int orderId) {
        int index = findOrderIndex(orderId);
        if (index == -1) {
            return null;
        }
        return orders[index];
    }

    static int findOrderIndex(int orderId) {
        for (int i = 0; i < orderCount; i++) {
            if (orders[i].id == orderId) {
                return i;
            }
        }
        return -1;
    }

    static void showOrder(Order order) {
        System.out.println("------------------------------");
        System.out.println("Order ID: " + order.id);
        System.out.println("Customer: " + order.customerName);
        System.out.println("Phone: " + order.phone);
        System.out.println("Number of items: " + order.itemCount);
        System.out.println("Service: " + getServiceName(order.service));
        System.out.println("Status: " + order.status);
        System.out.printf("Price: %.2f EGP%n", order.totalPrice);
        System.out.println("Payment: " + (order.paid ? "Paid" : "Unpaid"));
        System.out.println("Created: " + order.createdDate);
        System.out.println("------------------------------");
    }

    static String getServiceName(int service) {
        switch (service) {
            case 1:
                return "Washing";
            case 2:
                return "Dry Cleaning";
            case 3:
                return "Ironing";
            default:
                return "Unknown";
        }
    }

    // -------------------- OWNER STAFF MANAGEMENT --------------------

    static void addStaff() {
        System.out.println("\n--- ADD STAFF ACCOUNT ---");

        if (userCount >= MAX_USERS) {
            System.out.println("Cannot add another user. The user limit has been reached.");
            return;
        }

        String username = readValidUsername();

        if (findUser(username) != null) {
            System.out.println("That username is already in use.");
            return;
        }

        System.out.print("New password (at least 8 characters): ");
        char[] password = input.nextLine().toCharArray();

        if (password.length < 8) {
            Arrays.fill(password, '\0');
            System.out.println("Password must contain at least 8 characters.");
            return;
        }

        if (createUser(username, password, "STAFF")) {
            System.out.println("Staff account created successfully.");
        }
    }

    static void removeStaff() {
        System.out.println("\n--- REMOVE STAFF ACCOUNT ---");
        boolean staffFound = false;

        for (int i = 0; i < userCount; i++) {
            if (users[i].role.equals("STAFF")) {
                System.out.println("- " + users[i].username);
                staffFound = true;
            }
        }

        if (!staffFound) {
            System.out.println("There are no staff accounts to remove.");
            return;
        }

        String username = readNonEmpty("Enter the staff username to remove: ");
        int userIndex = -1;

        for (int i = 0; i < userCount; i++) {
            if (users[i].username.equalsIgnoreCase(username) && users[i].role.equals("STAFF")) {
                userIndex = i;
                break;
            }
        }

        if (userIndex == -1) {
            System.out.println("No staff account was found with that username.");
            return;
        }

        for (int i = userIndex; i < userCount - 1; i++) {
            users[i] = users[i + 1];
        }

        users[userCount - 1] = null;
        userCount--;
        System.out.println("Staff account removed successfully.");
    }

    // -------------------- INPUT VALIDATION --------------------

    static String readNonEmpty(String message) {
        while (true) {
            System.out.print(message);
            String value = input.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("This field cannot be empty. Please try again.");
        }
    }

    static String readPhone() {
        while (true) {
            System.out.print("Customer phone (11 digits): ");
            String phone = input.nextLine().trim();

            if (phone.matches("[0-9]{11}")) {
                return phone;
            }

            System.out.println("Please enter a phone number containing exactly 11 digits.");
        }
    }

    static String readValidUsername() {
        while (true) {
            System.out.print("New username (3-20 letters, numbers or _): ");
            String username = input.nextLine().trim();

            if (username.matches("[A-Za-z0-9_]{3,20}")) {
                return username;
            }

            System.out.println("Username must be 3-20 characters and use only letters, numbers or _.");
        }
    }

    static int readInt(String message, int minimum, int maximum) {
        while (true) {
            System.out.print(message);
            String value = input.nextLine().trim();

            try {
                int number = Integer.parseInt(value);
                if (number >= minimum && number <= maximum) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // Show a safe message instead of a Java error or stack trace.
            }

            System.out.println("Please enter a whole number from " + minimum + " to " + maximum + ".");
        }
    }

    static double readPositiveAmount(String message) {
        while (true) {
            System.out.print(message);
            String value = input.nextLine().trim();

            try {
                double amount = Double.parseDouble(value);
                if (Double.isFinite(amount) && amount > 0) {
                    return amount;
                }
            } catch (NumberFormatException e) {
                // Show a safe message instead of a Java error or stack trace.
            }

            System.out.println("Please enter a valid amount greater than zero.");
        }
    }
}

class Order {
    int id;
    String customerName;
    String phone;
    int itemCount;
    int service;
    String status;
    double totalPrice;
    boolean paid;
    LocalDate createdDate;
    LocalDate paidDate;

    Order(int id, String customerName, String phone, int itemCount,
          int service, double totalPrice, LocalDate createdDate) {
        this.id = id;
        this.customerName = customerName;
        this.phone = phone;
        this.itemCount = itemCount;
        this.service = service;
        this.totalPrice = totalPrice;
        this.createdDate = createdDate;
        this.status = "Received";
        this.paid = false;
        this.paidDate = null;
    }
}

class User {
    String username;
    String role;
    byte[] salt;
    byte[] passwordHash;

    User(String username, String role, byte[] salt, byte[] passwordHash) {
        this.username = username;
        this.role = role;
        this.salt = salt;
        this.passwordHash = passwordHash;
    }
}
