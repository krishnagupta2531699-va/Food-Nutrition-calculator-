import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

// New in Evaluation 2: saves and reads data from MySQL using JDBC.
public class Database implements AutoCloseable {
    private Connection connection;

    public Database(String user, String password) throws SQLException {
        connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/nutrition_eval2", user, password);
    }

    public void saveFood(Food food) throws SQLException {
        String sql = "INSERT IGNORE INTO foods VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, food.getName());
            ps.setDouble(2, food.getCalories());
            ps.setDouble(3, food.getProtein());
            ps.setDouble(4, food.getCarbs());
            ps.setDouble(5, food.getFats());
            ps.executeUpdate();
        }
    }

    public ArrayList<Food> loadFoods() throws SQLException {
        ArrayList<Food> foods = new ArrayList<>();
        String sql = "SELECT * FROM foods ORDER BY name";
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                foods.add(new Food(rs.getString("name"), rs.getDouble("calories"),
                        rs.getDouble("protein"), rs.getDouble("carbs"),
                        rs.getDouble("fats")));
            }
        }
        return foods;
    }

    // Replaces a day's saved entries safely. No partial save if an error occurs.
    public void saveDay(LocalDate day, ArrayList<FoodEntry> entries) throws SQLException {
        boolean previousAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try {
            try (PreparedStatement delete = connection.prepareStatement(
                    "DELETE FROM meals WHERE meal_date = ?")) {
                delete.setDate(1, Date.valueOf(day));
                delete.executeUpdate();
            }
            String sql = "INSERT INTO meals(meal_date, food_name, grams) VALUES (?, ?, ?)";
            try (PreparedStatement insert = connection.prepareStatement(sql)) {
                for (FoodEntry entry : entries) {
                    insert.setDate(1, Date.valueOf(day));
                    insert.setString(2, entry.getFood().getName());
                    insert.setDouble(3, entry.getQuantity());
                    insert.executeUpdate();
                }
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    public ArrayList<FoodEntry> loadDay(LocalDate day)
            throws SQLException, InvalidQuantityException {
        ArrayList<FoodEntry> entries = new ArrayList<>();
        String sql = "SELECT f.*, m.grams FROM meals m JOIN foods f "
                + "ON m.food_name = f.name WHERE m.meal_date = ? ORDER BY m.id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(day));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Food food = new Food(rs.getString("name"), rs.getDouble("calories"),
                            rs.getDouble("protein"), rs.getDouble("carbs"),
                            rs.getDouble("fats"));
                    entries.add(new FoodEntry(food, rs.getDouble("grams")));
                }
            }
        }
        return entries;
    }

    public void saveTarget(LocalDate day, Target target) throws SQLException {
        String sql = "INSERT INTO targets VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE calories=VALUES(calories), "
                + "protein=VALUES(protein), carbs=VALUES(carbs), fats=VALUES(fats)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(day));
            ps.setDouble(2, target.calories);
            ps.setDouble(3, target.protein);
            ps.setDouble(4, target.carbs);
            ps.setDouble(5, target.fats);
            ps.executeUpdate();
        }
    }

    public Target loadTarget(LocalDate day) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM targets WHERE target_date = ?")) {
            ps.setDate(1, Date.valueOf(day));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Target(rs.getDouble("calories"), rs.getDouble("protein"),
                            rs.getDouble("carbs"), rs.getDouble("fats"));
                }
            }
        }
        return null;
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
