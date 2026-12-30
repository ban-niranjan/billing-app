import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.*;

public class minibilling {

    private static final String URL = "jdbc:postgresql://localhost:5432/billing_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "Bandi123"; 

    private static final Scanner scanner = new Scanner(System.in);
    private static final Map<String, String> queries = new HashMap<>();

    static class OrderItem {
        String productName;
        int quantity;
        BigDecimal unitPrice;

        OrderItem(String productName, int quantity, BigDecimal unitPrice) {
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        BigDecimal getTotal() {
            return unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    public static void main(String[] args) {
        try {
            loadQueries("queries.sql");
            System.out.println("Loaded " + queries.size() + " SQL queries from queries.sql.");
        } catch (IOException e) {
            System.out.println("Could not read queries.sql: " + e.getMessage());
            return;
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("Connected to PostgreSQL (billing_db).");

            while (true) {
                System.out.println("\n===== ONLINE BILLING =====");
                System.out.println("1. Add Customer        (CREATE)");
                System.out.println("2. View Customers      (READ)");
                System.out.println("3. Update Customer     (UPDATE)");
                System.out.println("4. Delete Customer     (DELETE)");
                System.out.println("5. Create Order        (CREATE)");
                System.out.println("6. View All Orders     (READ)");
                System.out.println("7. View Order Items    (READ)");
                System.out.println("8. Update Order Status (UPDATE)");
                System.out.println("9. Delete Order        (DELETE)");
                System.out.println("0. Exit");
                System.out.print("Enter choice: ");

                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1":
                            createCustomer(conn);
                            break;
                        case "2":
                            viewCustomers(conn);
                            break;
                        case "3":
                            updateCustomer(conn);
                            break;
                        case "4":
                            deleteCustomer(conn);
                            break;
                        case "5":
                            createOrder(conn);
                            break;
                        case "6":
                            viewOrders(conn);
                            break;
                        case "7":
                            viewOrderItems(conn);
                            break;
                        case "8":
                            updateOrderStatus(conn);
                            break;
                        case "9":
                            deleteOrder(conn);
                            break;
                        case "0":
                            System.out.println("Exiting billing application.");
                            return;
                        default:
                            System.out.println("Invalid choice!");
                    }
                } catch (SQLException | IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

    // Reads queries.sql and stores each "-- @name: key" section inside the HashMap
    private static void loadQueries(String filePath) throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(filePath), StandardCharsets.UTF_8);
        String currentName = null;
        StringBuilder currentSql = new StringBuilder();

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("-- @name:")) {
                if (currentName != null) {
                    queries.put(currentName, currentSql.toString().trim());
                }
                currentName = trimmed.substring("-- @name:".length()).trim();
                currentSql.setLength(0);
            } else if (currentName != null && !trimmed.startsWith("--") && !trimmed.isEmpty()) {
                currentSql.append(line).append("\n");
            }
        }

        if (currentName != null) {
            queries.put(currentName, currentSql.toString().trim());
        }
    }

    private static String getQuery(String name) {
        String sql = queries.get(name);
        if (sql == null) {
            throw new IllegalArgumentException("Query not found in queries.sql: " + name);
        }
        return sql;
    }

    private static void createCustomer(Connection conn) throws SQLException {
        System.out.print("Customer name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("City: ");
        String city = scanner.nextLine().trim();

        try (PreparedStatement ps = conn.prepareStatement(getQuery("insert_customer"))) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, city);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Customer created. ID: " + rs.getInt("customer_id"));
                }
            }
        }
    }

    private static void viewCustomers(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(getQuery("select_customers"))) {

            System.out.printf("%-5s %-20s %-25s %-15s %-15s%n", "ID", "Name", "Email", "Phone", "City");
            System.out.println(repeatChar('-', 82));

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-5d %-20s %-25s %-15s %-15s%n",
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("city"));
            }

            if (!found) {
                System.out.println("No customers found.");
            }
        }
    }

    private static void updateCustomer(Connection conn) throws SQLException {
        System.out.print("Enter Customer ID to update: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("New Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("New City: ");
        String city = scanner.nextLine().trim();

        try (PreparedStatement ps = conn.prepareStatement(getQuery("update_customer"))) {
            ps.setString(1, phone);
            ps.setString(2, city);
            ps.setInt(3, id);

            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Customer #" + id + " updated." : "Customer not found!");
        }
    }

    private static void deleteCustomer(Connection conn) throws SQLException {
        System.out.print("Enter Customer ID to delete: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        try (PreparedStatement ps = conn.prepareStatement(getQuery("delete_customer"))) {
            ps.setInt(1, id);

            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Customer #" + id + " deleted." : "Customer not found!");
        }
    }

    private static void createOrder(Connection conn) throws SQLException {
        System.out.print("Enter customer ID: ");
        int customerId = Integer.parseInt(scanner.nextLine().trim());

        String customerName;
        try (PreparedStatement ps = conn.prepareStatement(getQuery("find_customer_by_id"))) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Customer not found!");
                    return;
                }
                customerName = rs.getString("customer_name");
            }
        }

        List<OrderItem> items = new ArrayList<>();
        BigDecimal grandTotal = BigDecimal.ZERO;
        System.out.println("\nEnter products. Press Enter to finish.");

        while (true) {
            System.out.print("Product name: ");
            String product = scanner.nextLine().trim();
            if (product.isEmpty()) {
                break;
            }

            System.out.print("Quantity: ");
            int quantity = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Price: ");
            BigDecimal price = new BigDecimal(scanner.nextLine().trim());

            if (quantity <= 0 || price.compareTo(BigDecimal.ZERO) < 0) {
                System.out.println("Invalid quantity or price!");
                continue;
            }

            OrderItem item = new OrderItem(product, quantity, price);
            items.add(item);
            grandTotal = grandTotal.add(item.getTotal());
            System.out.println("Product added!");
        }

        if (items.isEmpty()) {
            System.out.println("No products entered. Order cancelled.");
            return;
        }

        int orderId;
        try (PreparedStatement ps = conn.prepareStatement(getQuery("insert_order"))) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                orderId = rs.getInt("order_id");
            }
        }

        try (PreparedStatement itemPs = conn.prepareStatement(getQuery("insert_order_item"))) {
            for (OrderItem item : items) {
                itemPs.setInt(1, orderId);
                itemPs.setString(2, item.productName);
                itemPs.setInt(3, item.quantity);
                itemPs.setBigDecimal(4, item.unitPrice);
                itemPs.executeUpdate();
            }
        }

        System.out.println("\n========== INVOICE ==========");
        System.out.println("Customer: " + customerName);
        System.out.println("Order ID: " + orderId);
        System.out.printf("Grand Total: Rs. %.2f%n", grandTotal);
        System.out.println("=============================");
    }

    private static void viewOrders(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(getQuery("select_orders_summary"))) {

            System.out.printf("%-20s %-10s %-12s %12s%n", "Customer", "Order ID", "Status", "Total (Rs.)");
            System.out.println(repeatChar('-', 58));

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-20s %-10d %-12s %12.2f%n",
                        rs.getString("customer_name"),
                        rs.getInt("order_id"),
                        rs.getString("status"),
                        rs.getBigDecimal("total"));
            }

            if (!found) {
                System.out.println("No orders found.");
            }
        }
    }

    private static void viewOrderItems(Connection conn) throws SQLException {
        System.out.print("Enter Order ID: ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());

        try (PreparedStatement ps = conn.prepareStatement(getQuery("select_order_items"))) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.printf("%-8s %-24s %-8s %12s %12s%n", "Item ID", "Product", "Qty", "Unit Price",
                        "Line Total");
                System.out.println(repeatChar('-', 68));

                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("%-8d %-24s %-8d %12.2f %12.2f%n",
                            rs.getInt("item_id"),
                            rs.getString("product_name"),
                            rs.getInt("quantity"),
                            rs.getBigDecimal("unit_price"),
                            rs.getBigDecimal("line_total"));
                }

                if (!found) {
                    System.out.println("No items found for Order #" + orderId);
                }
            }
        }
    }

    private static void updateOrderStatus(Connection conn) throws SQLException {
        System.out.print("Enter Order ID: ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("New Status (PENDING / PAID / CANCELLED): ");
        String status = scanner.nextLine().trim().toUpperCase();

        try (PreparedStatement ps = conn.prepareStatement(getQuery("update_order_status"))) {
            ps.setString(1, status);
            ps.setInt(2, orderId);

            int rows = ps.executeUpdate();
            System.out.println(
                    rows > 0 ? "Order #" + orderId + " status updated to " + status + "." : "Order not found!");
        }
    }

    private static void deleteOrder(Connection conn) throws SQLException {
        System.out.print("Enter Order ID to delete: ");
        int orderId = Integer.parseInt(scanner.nextLine().trim());

        try (PreparedStatement ps = conn.prepareStatement(getQuery("delete_order"))) {
            ps.setInt(1, orderId);

            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Order #" + orderId + " and its items deleted." : "Order not found!");
        }
    }

    public static String repeatChar(char ch, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }
}

// import java.math.BigDecimal;
// import java.util.*;

// public class minibilling {

// static class Customer {
// int id;
// String name;
// String email;
// String phone;
// String city;

// Customer(int id, String name, String email, String phone, String city) {
// this.id = id;
// this.name = name;
// this.email = email;
// this.phone = phone;
// this.city = city;
// }
// }

// static class OrderItem {
// String productName;
// int quantity;
// BigDecimal unitPrice;

// OrderItem(String productName, int quantity, BigDecimal unitPrice) {
// this.productName = productName;
// this.quantity = quantity;
// this.unitPrice = unitPrice;
// }

// BigDecimal getTotal() {
// return unitPrice.multiply(BigDecimal.valueOf(quantity));
// }
// }

// static class Order {
// int id;
// int customerId;
// String status;
// List<OrderItem> items = new ArrayList<>();

// Order(int id, int customerId, String status) {
// this.id = id;
// this.customerId = customerId;
// this.status = status;
// }

// BigDecimal getGrandTotal() {
// BigDecimal total = BigDecimal.ZERO;
// for (OrderItem item : items) {
// total = total.add(item.getTotal());
// }
// return total;
// }
// }

// private static final Scanner scanner = new Scanner(System.in);
// private static final Map<Integer, Customer> customers = new
// LinkedHashMap<>();
// private static final List<Order> orders = new ArrayList<>();
// private static int nextCustomerId = 1;
// private static int nextOrderId = 1;

// public static void main(String[] args) {
// while (true) {
// System.out.println("\n===== ONLINE BILLING =====");
// System.out.println("1. Add Customer");
// System.out.println("2. View Customers");
// System.out.println("3. Create Order");
// System.out.println("4. View Orders");
// System.out.println("0. Exit");
// System.out.print("Enter choice: ");

// String choice = scanner.nextLine().trim();

// try {
// switch (choice) {
// case "1":
// createCustomer();
// break;
// case "2":
// viewCustomers();
// break;
// case "3":
// createOrder();
// break;
// case "4":
// viewOrders();
// break;
// case "0":
// System.out.println("Exiting billing application.");
// return;
// default:
// System.out.println("Invalid choice!");
// }
// } catch (NumberFormatException e) {
// System.out.println("Error: Invalid number entered.");
// }
// }
// }

// private static void createCustomer() {
// System.out.print("Customer name: ");
// String name = scanner.nextLine().trim();
// System.out.print("Email: ");
// String email = scanner.nextLine().trim();
// System.out.print("Phone: ");
// String phone = scanner.nextLine().trim();
// System.out.print("City: ");
// String city = scanner.nextLine().trim();
// int id = nextCustomerId++;
// customers.put(id, new Customer(id, name, email, phone, city));
// System.out.println("Customer created. ID: " + id);
// }

// private static void viewCustomers() {
// if (customers.isEmpty()) {
// System.out.println("No customers found.");
// return;
// }

// System.out.printf("%-5s %-20s %-25s %-15s %-15s%n", "ID", "Name", "Email",
// "Phone", "City");
// System.out.println(repeatChar('-', 82));
// for (Customer c : customers.values()) {
// System.out.printf("%-5d %-20s %-25s %-15s %-15s%n",
// c.id, c.name, c.email, c.phone, c.city);
// }
// }

// private static void createOrder() {
// System.out.print("Enter customer ID: ");
// int customerId = Integer.parseInt(scanner.nextLine().trim());

// Customer customer = customers.get(customerId);
// if (customer == null) {
// System.out.println("Customer not found!");
// return;
// }

// Order order = new Order(nextOrderId++, customerId, "PENDING");
// System.out.println("\nEnter products. Press Enter to finish.");

// while (true) {
// System.out.print("Product name: ");
// String product = scanner.nextLine().trim();
// if (product.isEmpty()) {
// break;
// }

// System.out.print("Quantity: ");
// int quantity = Integer.parseInt(scanner.nextLine().trim());
// System.out.print("Price: ");
// BigDecimal price = new BigDecimal(scanner.nextLine().trim());

// if (quantity <= 0 || price.compareTo(BigDecimal.ZERO) < 0) {
// System.out.println("Invalid quantity or price!");
// continue;
// }

// order.items.add(new OrderItem(product, quantity, price));
// System.out.println("Product added!");
// }

// orders.add(order);

// System.out.println("\n========== INVOICE ==========");
// System.out.println("Customer: " + customer.name);
// System.out.println("Order ID: " + order.id);
// System.out.println("Grand Total: Rs. " + order.getGrandTotal());
// System.out.println("=============================");
// }

// private static void viewOrders() {
// if (orders.isEmpty()) {
// System.out.println("No orders found.");
// return;
// }

// System.out.printf("%-20s %-10s %-12s %12s%n", "Customer", "Order ID",
// "Status", "Total (Rs.)");
// System.out.println(repeatChar('-', 58));
// for (Order o : orders) {
// Customer c = customers.get(o.customerId);
// String customerName = (c != null) ? c.name : "Unknown";
// System.out.printf("%-20s %-10d %-12s %12.2f%n",
// customerName, o.id, o.status, o.getGrandTotal());
// }
// }
// public static String repeatChar(char ch, int count) {
// StringBuilder sb = new StringBuilder();

// for (int i = 0; i < count; i++) {
// sb.append(ch);
// }

// return sb.toString();
// }
// }
