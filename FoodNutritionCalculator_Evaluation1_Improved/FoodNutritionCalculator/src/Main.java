import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    static Scanner scanner = new Scanner(System.in);
    static FoodManager foodManager = new FoodManager();
    static NutritionCalculator calculator = new NutritionCalculator();

    public static void main(String[] args) {
        addSampleFoods();

        try {
            int choice = 0;

            while (choice != 7) {
                showMenu();
                choice = readMenuChoice();

                switch (choice) {
                    case 1:
                        addFoodItem();
                        break;
                    case 2:
                        foodManager.displayFoods();
                        break;
                    case 3:
                        recordConsumption();
                        break;
                    case 4:
                        calculator.displayEntries();
                        break;
                    case 5:
                        showTotalNutrition();
                        break;
                    case 6:
                        generateReport();
                        break;
                    case 7:
                        System.out.println("Exiting the program...");
                        break;
                    default:
                        System.out.println("Invalid option! Please enter a number from 1 to 7.");
                }
            }
        } finally {
            // runs whether the program ends normally or because of an error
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
        System.out.println("7. Exit");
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
