package db;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.*;
import javax.swing.JOptionPane;

public class DbConnect {
    // These are static variables to hold our database connection and statement.
    // Making them static means they belong to the class, not an instance,
    // so they can be accessed from anywhere in our application.
    public static Connection c;
    public static Statement st;

    // The static block runs once when the class is loaded.
    // This is the perfect place to establish our database connection
    // so it's ready to use as soon as the application starts.
    static{
        try {
            // Step 1: Register the JDBC driver for SQLite.
            Class.forName("org.sqlite.JDBC");

            // Step 2: Establish the connection to the SQLite database.
            // SQLite uses a file-based database, so we specify the path to the .db file.
            c = DriverManager.getConnection("jdbc:sqlite:spendingtracker.db");

            // Step 3: Create a Statement object.
            // The Statement is used to send SQL queries to the database.
            st = c.createStatement();

            // Step 4: Create tables if they don't exist.
            createTables();

            // Step 5: Insert demo user if not exists.
            insertDemoUser();

        } catch(Exception ex){
        // If anything goes wrong during connection (driver not found, file access issues, etc.),
        // a JOptionPane will pop up with the error message.
        JOptionPane.showMessageDialog(null,ex);
      }
    }

    private static void createTables() {
        try {
            // Create users table
            String createUsers = "CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE, password TEXT, email TEXT UNIQUE)";
            st.execute(createUsers);

            // Create categories table
            String createCategories = "CREATE TABLE IF NOT EXISTS categories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT UNIQUE)";
            st.execute(createCategories);

            // Create spendings table
            String createSpendings = "CREATE TABLE IF NOT EXISTS spendings (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, category_id INTEGER, date TEXT, amount REAL, kg_co2e REAL, factor REAL, FOREIGN KEY(user_id) REFERENCES users(id), FOREIGN KEY(category_id) REFERENCES categories(id))";
            st.execute(createSpendings);

            // Insert default categories
            insertDefaultCategories();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error creating tables: " + e.getMessage());
        }
    }

    private static void insertDefaultCategories() {
        String[] cats = {"Food", "Transport", "Electronics", "Other"};
        for (String cat : cats) {
            try {
                PreparedStatement pstmt = c.prepareStatement("INSERT OR IGNORE INTO categories (name) VALUES (?)");
                pstmt.setString(1, cat);
                pstmt.executeUpdate();
                pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private static void insertDemoUser() {
        try {
            // Check if demo user exists
            PreparedStatement checkStmt = c.prepareStatement("SELECT id FROM users WHERE username = ?");
            checkStmt.setString(1, "demo");
            ResultSet rs = checkStmt.executeQuery();
            if (!rs.next()) {
                // Insert demo user
                PreparedStatement insertStmt = c.prepareStatement("INSERT INTO users (username, password, email) VALUES (?, ?, ?)");
                insertStmt.setString(1, "demo");
                insertStmt.setString(2, hashPassword("demo123"));
                insertStmt.setString(3, "demo@example.com");
                insertStmt.executeUpdate();
                insertStmt.close();
            }
            rs.close();
            checkStmt.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error inserting demo user: " + e.getMessage());
        }
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean validatePassword(String inputPassword, String storedHash) {
        return hashPassword(inputPassword).equals(storedHash);
    }

    public static int login(String username, String password) {
        try {
            PreparedStatement pstmt = c.prepareStatement("SELECT id, password FROM users WHERE username = ?");
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String storedHash = rs.getString("password");
                if (validatePassword(password, storedHash)) {
                    return rs.getInt("id");
                }
            }
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Login error: " + e.getMessage());
        }
        return -1; // Invalid login
    }

    public static boolean signup(String username, String password, String email) {
        try {
            PreparedStatement pstmt = c.prepareStatement("INSERT INTO users (username, password, email) VALUES (?, ?, ?)");
            pstmt.setString(1, username);
            pstmt.setString(2, hashPassword(password));
            pstmt.setString(3, email);
            pstmt.executeUpdate();
            pstmt.close();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Signup error: " + e.getMessage());
            return false;
        }
    }

    public static boolean isUsernameTaken(String username) {
        try {
            PreparedStatement pstmt = c.prepareStatement("SELECT id FROM users WHERE username = ?");
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            boolean exists = rs.next();
            rs.close();
            pstmt.close();
            return exists;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean isEmailTaken(String email) {
        try {
            PreparedStatement pstmt = c.prepareStatement("SELECT id FROM users WHERE email = ?");
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            boolean exists = rs.next();
            rs.close();
            pstmt.close();
            return exists;
        } catch (SQLException e) {
            return false;
        }
    }
    public static List<String> getCategories() {
        List<String> cats = new ArrayList<>();
        try {
            ResultSet rs = st.executeQuery("SELECT name FROM categories");
            while (rs.next()) {
                cats.add(rs.getString("name"));
            }
            rs.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error fetching categories: " + e.getMessage());
        }
        return cats;
    }

    public static List<Object[]> getAllSpendings() {
        List<Object[]> list = new ArrayList<>();
        try {
            ResultSet rs = st.executeQuery("SELECT s.id, c.name, s.date, s.amount, s.kg_co2e FROM spendings s JOIN categories c ON s.category_id = c.id");
            while (rs.next()) {
                list.add(new Object[]{rs.getInt("id"), rs.getString("name"), rs.getString("date"), rs.getDouble("amount"), rs.getDouble("kg_co2e")});
            }
            rs.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error fetching spendings: " + e.getMessage());
        }
        return list;
    }

    public static double getFactor(String category) {
        Map<String, Double> factors = Map.of(
            "Food", 0.0005,
            "Transport", 0.0012,
            "Electronics", 0.0015,
            "Other", 0.0007
        );
        return factors.getOrDefault(category, 0.0);
    }

    public static void addSpending(String category, String date, double amount) {
        double factor = getFactor(category);
        double kg_co2e = amount * factor;
        try {
            PreparedStatement pstmt = c.prepareStatement("INSERT INTO spendings (category_id, date, amount, kg_co2e, factor) VALUES ((SELECT id FROM categories WHERE name = ?), ?, ?, ?, ?)");
            pstmt.setString(1, category);
            pstmt.setString(2, date);
            pstmt.setDouble(3, amount);
            pstmt.setDouble(4, kg_co2e);
            pstmt.setDouble(5, factor);
            pstmt.executeUpdate();
            pstmt.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error adding spending: " + e.getMessage());
        }
    }

    public static void deleteSpending(int id) {
        try {
            PreparedStatement pstmt = c.prepareStatement("DELETE FROM spendings WHERE id = ?");
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            pstmt.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error deleting spending: " + e.getMessage());
        }
    }

    public static double[] getTotals() {
        double totalAmount = 0;
        double totalEmissions = 0;
        try {
            ResultSet rs = st.executeQuery("SELECT SUM(amount), SUM(kg_co2e) FROM spendings");
            if (rs.next()) {
                totalAmount = rs.getDouble(1);
                totalEmissions = rs.getDouble(2);
            }
            rs.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error fetching totals: " + e.getMessage());
        }
        return new double[]{totalAmount, totalEmissions};
    }

    public static boolean addCategory(String categoryName) {
        try {
            PreparedStatement pstmt = c.prepareStatement("INSERT INTO categories (name) VALUES (?)");
            pstmt.setString(1, categoryName);
            pstmt.executeUpdate();
            pstmt.close();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error adding category: " + e.getMessage());
            return false;
        }
    }

    public static Map<String, Double> getEmissionsByCategory() {
        Map<String, Double> emissions = new HashMap<>();
        try {
            ResultSet rs = st.executeQuery("SELECT c.name, SUM(s.kg_co2e) FROM spendings s JOIN categories c ON s.category_id = c.id GROUP BY c.name");
            while (rs.next()) {
                emissions.put(rs.getString(1), rs.getDouble(2));
            }
            rs.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error fetching emissions by category: " + e.getMessage());
        }
        return emissions;
    }

    public static String getHighestEmissionCategory() {
        try {
            ResultSet rs = st.executeQuery("SELECT c.name FROM spendings s JOIN categories c ON s.category_id = c.id GROUP BY c.name ORDER BY SUM(s.kg_co2e) DESC LIMIT 1");
            if (rs.next()) {
                String category = rs.getString(1);
                rs.close();
                return category;
            }
            rs.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error fetching highest emission category: " + e.getMessage());
        }
        return "None";
    }
}
