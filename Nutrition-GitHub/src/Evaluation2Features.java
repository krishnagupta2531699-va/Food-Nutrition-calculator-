import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

// New features are separate so the original Java classes stay easy to study.
public class Evaluation2Features {
    private Scanner scanner;
    private FoodManager foods;
    private NutritionCalculator calculator;
    private Database database;
    private LocalDate today = LocalDate.now();

    public Evaluation2Features(Scanner scanner, FoodManager foods,
                               NutritionCalculator calculator) {
        this.scanner = scanner;
        this.foods = foods;
        this.calculator = calculator;
    }

    public void connectAndLoad() throws SQLException, InvalidQuantityException {
        System.out.print("MySQL username (press Enter for root): ");
        String user = scanner.nextLine().trim();
        if (user.isEmpty()) user = "root";
        System.out.print("MySQL password: ");
        String password = scanner.nextLine();
        database = new Database(user, password);

        ArrayList<Food> savedFoods = database.loadFoods();
        if (savedFoods.isEmpty()) {
            Main.addSampleFoods(); // Reuses the original six starter foods
            for (String name : new String[]{"Rice", "Chapati", "Dal", "Egg", "Banana", "Paneer"}) {
                database.saveFood(foods.findFood(name));
            }
        } else {
            for (Food food : savedFoods) foods.addFood(food);
        }

        for (FoodEntry entry : database.loadDay(today)) calculator.addEntry(entry);
        System.out.println("Connected to MySQL. Today's food records are ready.");
    }

    public void saveFood(Food food) throws SQLException {
        database.saveFood(food);
    }

    public void saveToday() throws SQLException {
        database.saveDay(today, calculator.getSnapshot());
    }

    public void setTargets() throws SQLException {
        try {
            System.out.print("Target calories (kcal): ");
            double calories = Double.parseDouble(scanner.nextLine());
            System.out.print("Target protein (g): ");
            double protein = Double.parseDouble(scanner.nextLine());
            System.out.print("Target carbohydrates (g): ");
            double carbs = Double.parseDouble(scanner.nextLine());
            System.out.print("Target fats (g): ");
            double fats = Double.parseDouble(scanner.nextLine());

            if (!valid(calories) || !valid(protein) || !valid(carbs) || !valid(fats)) {
                System.out.println("All targets must be positive numbers.");
                return;
            }
            database.saveTarget(today, new Target(calories, protein, carbs, fats));
            System.out.println("Today's targets saved in MySQL.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter numbers only.");
        }
    }

    private boolean valid(double value) {
        return Double.isFinite(value) && value > 0;
    }

    public void compareTargets() throws SQLException {
        Target target = database.loadTarget(today);
        if (target == null) {
            System.out.println("Set targets using option 7 first.");
            return;
        }
        NutritionExtras.compare(calculator.getSnapshot(), target);
    }

    public void showHistory() throws SQLException {
        System.out.print("Enter date (YYYY-MM-DD): ");
        try {
            LocalDate date = LocalDate.parse(scanner.nextLine().trim());
            ArrayList<FoodEntry> entries = database.loadDay(date);
            if (entries.isEmpty()) {
                System.out.println("No food recorded for " + date);
                return;
            }
            System.out.println(calculator.generateSummary(entries));
            Target target = database.loadTarget(date);
            if (target != null) NutritionExtras.compare(entries, target);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date. Please use YYYY-MM-DD.");
        } catch (InvalidQuantityException e) {
            System.out.println("Invalid quantity in database: " + e.getMessage());
        }
    }

    public void exportReport() {
        if (calculator.isEmpty()) {
            System.out.println("Record food before exporting a report.");
            return;
        }
        try {
            String path = NutritionExtras.exportCsv(today, calculator.getSnapshot());
            System.out.println("Report saved to " + path);
        } catch (IOException e) {
            System.out.println("Could not export report: " + e.getMessage());
        }
    }

    public void close() {
        if (database != null) {
            try { database.close(); }
            catch (SQLException e) { System.out.println("Could not close MySQL connection."); }
        }
    }
}
