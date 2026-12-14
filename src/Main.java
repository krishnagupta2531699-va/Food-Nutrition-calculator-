import java.util.ArrayList;
import java.util.Scanner;
import java.sql.SQLException;
// hi
// The same Food Nutrition Calculator from Evaluation 1, extended with MySQL.
// Run only Main.java. The old food, nutrition and thread classes are reused.
public class Main {

    static Scanner scanner = new Scanner(System.in);
    static FoodManager foodManager = new FoodManager();
    static NutritionCalculator calculator = new NutritionCalculator();
    static Food lastAddedFood;
    static Evaluation2Features features;

    public static void main(String[] args) {
        try {
            features = new Evaluation2Features(scanner, foodManager, calculator);
            features.connectAndLoad();

            int choice = 0;
            while (choice != 11) {
                showMenu();
                choice = readMenuChoice();

                try {
                    switch (choice) {
                        case 1:
                            lastAddedFood = null;
                            addFoodItem(); // Original Evaluation 1 method
                            if (lastAddedFood != null) {
                                features.saveFood(lastAddedFood);
                                System.out.println("Food saved in MySQL.");
                            }
                            break;
                        case 2:
                            foodManager.displayFoods();
                            break;
                        case 3:
                            int before = calculator.getSnapshot().size();
                            recordConsumption(); // Original Evaluation 1 method
                            if (calculator.getSnapshot().size() > before) {
                                features.saveToday();
                                System.out.println("Meal saved in MySQL.");
                            }
                            break;
                        case 4:
                            calculator.displayEntries();
                            break;
                        case 5:
                            showTotalNutrition();
                            break;
                        case 6:
                            generateReport(); // Original multithreading code
                            break;
                        case 7:
                            features.setTargets();
                            break;
                        case 8:
                            features.compareTargets();
                            break;
                        case 9:
                            features.showHistory();
                            break;
                        case 10:
                            features.exportReport();
                            break;
                        case 11:
                            System.out.println("Exiting the program...");
                            break;
                        default:
                            System.out.println("Invalid option! Please enter a number from 1 to 11.");
                    }
                } catch (SQLException e) {
                    System.out.println("MySQL error: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.out.println("Could not connect to MySQL: " + e.getMessage());
            System.out.println("Check MySQL Server, database.sql, Connector/J and login details.");
        } catch (InvalidQuantityException e) {
            System.out.println("Invalid quantity in saved records: " + e.getMessage());
        } finally {
            if (features != null) features.close();
            scanner.close();
            System.out.println("Thank you for using Food Nutrition Calculator!");
        }
    }

    static void showMenu() {
        System.out.println("\n===== FOOD NUTRITION CALCULATOR =====");
        System.out.println("1. Add Food Item");
        System.out.println("2. View Available Foods");
        System.out.println("3. Record Food Consumption");
        System.out.println("4. View Daily Consumption");
        System.out.println("5. Calculate Total Nutrition");
        System.out.println("6. Generate Daily Nutrition Report");
        System.out.println("7. Set Daily Nutrition Targets");
        System.out.println("8. Compare Intake With Targets (Stream API)");
        System.out.println("9. View Previous Nutrition Records");
        System.out.println("10. Export Daily Report to CSV");
        System.out.println("11. Exit");
        System.out.print("Enter your choice: ");
    }

    // Returns -1 if the user types something that is not a number
    static int readMenuChoice() {
        String input = scanner.nextLine();
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // A few foods so the program can be tried immediately
    static void addSampleFoods() {
        foodManager.addFood(new Food("Rice", 130, 2.7, 28, 0.3));
        foodManager.addFood(new Food("Chapati", 297, 9.8, 46, 7.5));
        foodManager.addFood(new Food("Dal", 116, 9, 20, 0.4));
        foodManager.addFood(new Food("Egg", 155, 13, 1.1, 11));
        foodManager.addFood(new Food("Banana", 89, 1.1, 23, 0.3));
        foodManager.addFood(new Food("Paneer", 265, 18, 1.2, 20));
    }

    static void addFoodItem() {
        try {
            System.out.print("Enter food name: ");
            String foodName = scanner.nextLine().trim();

            if (foodName.isEmpty()) {
                System.out.println("Food name cannot be empty.");
                return;
            }

            System.out.print("Calories per 100g: ");
            double calories = Double.parseDouble(scanner.nextLine());
            System.out.print("Protein per 100g: ");
            double protein = Double.parseDouble(scanner.nextLine());
            System.out.print("Carbohydrates per 100g: ");
            double carbs = Double.parseDouble(scanner.nextLine());
            System.out.print("Fats per 100g: ");
            double fats = Double.parseDouble(scanner.nextLine());

            if (!Double.isFinite(calories) || !Double.isFinite(protein) ||
                    !Double.isFinite(carbs) || !Double.isFinite(fats) ||
                    calories < 0 || protein < 0 || carbs < 0 || fats < 0) {
                System.out.println("Nutrition values must be finite and cannot be negative.");
                return;
            }

            Food food = new Food(foodName, calories, protein, carbs, fats);

            if (foodManager.addFood(food)) {
                lastAddedFood = food; // Evaluation 2: save this new food in MySQL
                System.out.println(foodName + " added successfully.");
            } else {
                System.out.println(foodName + " already exists.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter numbers only. Food was not added.");
        }
    }

    static void recordConsumption() {
        foodManager.displayFoods();

        System.out.print("\nEnter food name: ");
        String foodName = scanner.nextLine();

        Food food = foodManager.findFood(foodName);
        if (food == null) {
            System.out.println("Food not found! Please add it first using option 1.");
            return;
        }

        try {
            System.out.print("Enter quantity in grams: ");
            double quantity = Double.parseDouble(scanner.nextLine());

            // this line can throw InvalidQuantityException
            FoodEntry entry = new FoodEntry(food, quantity);
            calculator.addEntry(entry);
            System.out.printf("Recorded %.2f g of %s.%n", quantity, food.getName());

        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Quantity must be a number.");
        } catch (InvalidQuantityException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void showTotalNutrition() {
        if (calculator.isEmpty()) {
            System.out.println("No food consumed yet. Record some food first.");
            return;
        }
        calculator.displayTotals();
    }

    static void generateReport() {
        if (calculator.isEmpty()) {
            System.out.println("No food consumed yet. Record some food first.");
            return;
        }

        // Take a copy of the records, then give it to the worker thread
        ArrayList<FoodEntry> snapshot = calculator.getSnapshot();

        ReportThread task = new ReportThread(calculator, snapshot);
        Thread reportThread = new Thread(task);
        reportThread.start();

        try {
            // main thread waits here until the report is finished
            reportThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Report generation was interrupted.");
        }
    }
}
