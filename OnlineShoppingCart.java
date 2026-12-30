import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class OnlineShoppingCart extends JFrame {

    // USER ACCOUNT
    static class User {
        String name;
        String username;
        String email;
        String password;

        User(String name, String username,
             String email, String password) {
            this.name = name;
            this.username = username;
            this.email = email;
            this.password = password;
        }
    }

    // PRODUCT CLASS
    static class Product {
        int id;
        String name;
        double price;

        Product(int id, String name, double price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }
    }

    // CART ITEM
    static class CartItem {
        Product product;
        int quantity;

        CartItem(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }
    }

    static final String USER_FILE = "users.txt";

    static ArrayList<Product> products = new ArrayList<>();
    static HashMap<Integer, CartItem> cart = new HashMap<>();

    static String currentUser;

    DefaultTableModel productModel;
    DefaultTableModel cartModel;

    JTable productTable;
    JTable cartTable;

    JLabel totalLabel;

    // MAIN
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> showLogin());
    }

    // ================= LOGIN SCREEN =================

    static void showLogin() {

        JFrame frame = new JFrame("Customer Login");

        frame.setSize(450, 350);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(5, 2, 12, 15));

        panel.setBorder(BorderFactory.createEmptyBorder(
                35, 35, 35, 35));

        JLabel title = new JLabel("CUSTOMER LOGIN");

        title.setFont(new Font("Arial", Font.BOLD, 21));

        JTextField username = new JTextField();

        JPasswordField password = new JPasswordField();

        JButton loginButton = new JButton("LOGIN");

        JButton registerButton = new JButton("CREATE ACCOUNT");

        panel.add(title);
        panel.add(new JLabel(""));

        panel.add(new JLabel("Username:"));
        panel.add(username);

        panel.add(new JLabel("Password:"));
        panel.add(password);

        panel.add(loginButton);
        panel.add(registerButton);

        panel.add(new JLabel(""));

        frame.add(panel);

        loginButton.addActionListener(e -> {

            String user = username.getText().trim();

            String pass = new String(password.getPassword());

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "Please enter username and password.");
                return;
            }

            if (validateLogin(user, pass)) {

                currentUser = user;

                frame.dispose();

                cart.clear();

                new OnlineShoppingCart().setVisible(true);

            } else {

                JOptionPane.showMessageDialog(frame,
                        "Invalid username or password.");

            }
        });

        registerButton.addActionListener(e -> {
            frame.dispose();
            showRegistration();
        });

        frame.setVisible(true);
    }

    // ================= REGISTRATION SCREEN =================

    static void showRegistration() {

        JFrame frame = new JFrame("New User Registration");

        frame.setSize(480, 450);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 15));

        panel.setBorder(BorderFactory.createEmptyBorder(
                30, 30, 30, 30));

        JLabel title = new JLabel("CREATE NEW ACCOUNT");

        title.setFont(new Font("Arial", Font.BOLD, 19));

        JTextField name = new JTextField();

        JTextField username = new JTextField();

        JTextField email = new JTextField();

        JPasswordField password = new JPasswordField();

        JPasswordField confirmPassword = new JPasswordField();

        JButton registerButton = new JButton("REGISTER");

        JButton backButton = new JButton("BACK TO LOGIN");

        panel.add(title);
        panel.add(new JLabel(""));

        panel.add(new JLabel("Full Name:"));
        panel.add(name);

        panel.add(new JLabel("Username:"));
        panel.add(username);

        panel.add(new JLabel("Email:"));
        panel.add(email);

        panel.add(new JLabel("Password:"));
        panel.add(password);

        panel.add(new JLabel("Confirm Password:"));
        panel.add(confirmPassword);

        panel.add(registerButton);
        panel.add(backButton);

        frame.add(panel);

        registerButton.addActionListener(e -> {

            String n = name.getText().trim();

            String u = username.getText().trim();

            String em = email.getText().trim();

            String p = new String(password.getPassword());

            String cp = new String(confirmPassword.getPassword());

            if (n.isEmpty() || u.isEmpty() ||
                em.isEmpty() || p.isEmpty() || cp.isEmpty()) {

                JOptionPane.showMessageDialog(frame,
                        "Please fill all the fields.");

                return;
            }

            if (!em.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

                JOptionPane.showMessageDialog(frame,
                        "Enter a valid email address.");

                return;
            }

            if (p.length() < 6) {

                JOptionPane.showMessageDialog(frame,
                        "Password must contain at least 6 characters.");

                return;
            }

            if (!p.equals(cp)) {

                JOptionPane.showMessageDialog(frame,
                        "Passwords do not match.");

                return;
            }

            if (userExists(u)) {

                JOptionPane.showMessageDialog(frame,
                        "Username already exists.");

                return;
            }

            saveUser(new User(n, u, em, p));

            JOptionPane.showMessageDialog(frame,
                    "Registration Successful!");

            frame.dispose();

            showLogin();
        });

        backButton.addActionListener(e -> {

            frame.dispose();

            showLogin();
        });

        frame.setVisible(true);
    }

    // ================= SAVE USER =================

    static void saveUser(User user) {

        try {

            String encoded = Base64.getEncoder().encodeToString(
                    user.password.getBytes(StandardCharsets.UTF_8));

            FileWriter writer = new FileWriter(USER_FILE, true);

            writer.write(user.name + "|" +
                    user.username + "|" +
                    user.email + "|" +
                    encoded + "\n");

            writer.close();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(null,
                    "Unable to save account.");

        }
    }

    // ================= CHECK USER =================

    static boolean userExists(String username) {

        try (BufferedReader reader =
                new BufferedReader(new FileReader(USER_FILE))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 4 &&
                        data[1].equalsIgnoreCase(username)) {

                    return true;
                }
            }

        } catch (IOException e) {
            // File does not exist before the first registration.
        }

        return false;
    }

    // ================= VALIDATE LOGIN =================

    static boolean validateLogin(String username, String password) {

        try (BufferedReader reader =
                new BufferedReader(new FileReader(USER_FILE))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 4 &&
                        data[1].equals(username)) {

                    String savedPassword =
                            new String(Base64.getDecoder().decode(data[3]),
                                    StandardCharsets.UTF_8);

                    return savedPassword.equals(password);
                }
            }

        } catch (IOException e) {
            return false;
        }

        return false;
    }

    // ================= SHOPPING APPLICATION =================

    public OnlineShoppingCart() {

        setTitle("Online Shopping Cart Management System");

        setSize(1000, 650);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        loadProducts();

        createShoppingScreen();
    }

    // PRODUCTS
    void loadProducts() {

        products.clear();

        products.add(new Product(101, "Laptop", 45000));
        products.add(new Product(102, "Smartphone", 18000));
        products.add(new Product(103, "Headphones", 1500));
        products.add(new Product(104, "Keyboard", 900));
        products.add(new Product(105, "Mouse", 500));
        products.add(new Product(106, "Smart Watch", 2500));
        products.add(new Product(107, "Bluetooth Speaker", 2200));
        products.add(new Product(108, "USB Drive", 650));
    }

    // SHOPPING GUI
    void createShoppingScreen() {

        JPanel main = new JPanel(new BorderLayout(12, 12));

        main.setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        JLabel title = new JLabel(
                "ONLINE SHOPPING CART MANAGEMENT SYSTEM",
                SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 23));

        JLabel welcome = new JLabel(
                "Welcome, " + currentUser);

        welcome.setFont(new Font("Arial", Font.BOLD, 15));

        JPanel header = new JPanel(new BorderLayout());

        header.add(title, BorderLayout.CENTER);

        header.add(welcome, BorderLayout.SOUTH);

        main.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 15, 15));

        // PRODUCT PANEL

        JPanel productPanel = new JPanel(new BorderLayout());

        productPanel.setBorder(
                BorderFactory.createTitledBorder("AVAILABLE PRODUCTS"));

        productModel = new DefaultTableModel(
                new String[]{"ID", "Product", "Price"}, 0);

        productTable = new JTable(productModel);

        productTable.setRowHeight(28);

        for (Product p : products) {

            productModel.addRow(new Object[]{
                    p.id, p.name, p.price
            });
        }

        productPanel.add(new JScrollPane(productTable));

        JButton addButton = new JButton("ADD TO CART");

        addButton.addActionListener(e -> addToCart());

        productPanel.add(addButton, BorderLayout.SOUTH);

        // CART PANEL

        JPanel cartPanel = new JPanel(new BorderLayout());

        cartPanel.setBorder(
                BorderFactory.createTitledBorder("MY SHOPPING CART"));

        cartModel = new DefaultTableModel(
                new String[]{"ID", "Product", "Qty", "Subtotal"}, 0);

        cartTable = new JTable(cartModel);

        cartTable.setRowHeight(28);

        cartPanel.add(new JScrollPane(cartTable));

        JPanel actions = new JPanel(new GridLayout(2, 2, 5, 5));

        JButton update = new JButton("UPDATE QUANTITY");

        JButton remove = new JButton("REMOVE ITEM");

        JButton clear = new JButton("CLEAR CART");

        JButton checkout = new JButton("CHECKOUT");

        update.addActionListener(e -> updateQuantity());

        remove.addActionListener(e -> removeItem());

        clear.addActionListener(e -> clearCart());

        checkout.addActionListener(e -> checkout());

        actions.add(update);
        actions.add(remove);
        actions.add(clear);
        actions.add(checkout);

        cartPanel.add(actions, BorderLayout.SOUTH);

        center.add(productPanel);

        center.add(cartPanel);

        main.add(center, BorderLayout.CENTER);

        // BOTTOM PANEL

        JPanel bottom = new JPanel(new BorderLayout());

        totalLabel = new JLabel("TOTAL: Rs. 0.00");

        totalLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JButton logout = new JButton("LOGOUT");

        logout.addActionListener(e -> {

            cart.clear();

            dispose();

            showLogin();
        });

        bottom.add(totalLabel, BorderLayout.WEST);

        bottom.add(logout, BorderLayout.EAST);

        main.add(bottom, BorderLayout.SOUTH);

        add(main);
    }

    // ADD TO CART

    void addToCart() {

        int row = productTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(this,
                    "Select a product first.");

            return;
        }

        String input = JOptionPane.showInputDialog(
                this, "Enter quantity:");

        if (input == null) return;

        try {

            int quantity = Integer.parseInt(input);

            if (quantity <= 0) {
                throw new NumberFormatException();
            }

            int id = (Integer) productModel.getValueAt(row, 0);

            Product selected = products.get(row);

            if (cart.containsKey(id)) {

                cart.get(id).quantity += quantity;

            } else {

                cart.put(id, new CartItem(selected, quantity));

            }

            refreshCart();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Enter a valid quantity.");
        }
    }

    // REFRESH CART

    void refreshCart() {

        cartModel.setRowCount(0);

        double total = 0;

        for (CartItem item : cart.values()) {

            double subtotal =
                    item.product.price * item.quantity;

            total += subtotal;

            cartModel.addRow(new Object[]{
                    item.product.id,
                    item.product.name,
                    item.quantity,
                    String.format("%.2f", subtotal)
            });
        }

        totalLabel.setText(
                "TOTAL: Rs. " + String.format("%.2f", total));
    }

    // UPDATE QUANTITY

    void updateQuantity() {

        int row = cartTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(this,
                    "Select an item first.");

            return;
        }

        String input = JOptionPane.showInputDialog(
                this, "Enter new quantity:");

        if (input == null) return;

        try {

            int quantity = Integer.parseInt(input);

            if (quantity <= 0) {
                throw new NumberFormatException();
            }

            int id = (Integer) cartModel.getValueAt(row, 0);

            cart.get(id).quantity = quantity;

            refreshCart();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "Enter a valid quantity.");
        }
    }

    // REMOVE ITEM

    void removeItem() {

        int row = cartTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(this,
                    "Select an item first.");

            return;
        }

        int id = (Integer) cartModel.getValueAt(row, 0);

        cart.remove(id);

        refreshCart();
    }

    // CLEAR CART

    void clearCart() {

        cart.clear();

        refreshCart();
    }

    // CHECKOUT

    void checkout() {

        if (cart.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Your shopping cart is empty.");

            return;
        }

        double total = 0;

        StringBuilder bill = new StringBuilder();

        bill.append("ONLINE SHOPPING BILL\n");

        bill.append("-----------------------------\n");

        bill.append("Customer: ").append(currentUser).append("\n\n");

        for (CartItem item : cart.values()) {

            double subtotal =
                    item.product.price * item.quantity;

            total += subtotal;

            bill.append(item.product.name)
                    .append(" x ")
                    .append(item.quantity)
                    .append(" = Rs. ")
                    .append(String.format("%.2f", subtotal))
                    .append("\n");
        }

        bill.append("\n-----------------------------\n");

        bill.append("TOTAL AMOUNT: Rs. ")
                .append(String.format("%.2f", total));

        bill.append("\n\nThank you for shopping!");

        JOptionPane.showMessageDialog(
                this,
                bill.toString(),
                "ORDER BILL",
                JOptionPane.INFORMATION_MESSAGE);

        cart.clear();

        refreshCart();
    }
}
