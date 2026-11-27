# Food Nutrition Calculator — Evaluation 1

A simple console-based Java application that stores food nutrition per 100 grams, records food consumption in grams, and calculates daily calories, protein, carbohydrates, and fats.

## Java syllabus concepts
- **Collections:** `ArrayList` stores foods and consumption entries; `HashMap` finds food by name.
- **Generics:** `ArrayList<Food>`, `ArrayList<FoodEntry>`, and `HashMap<String, Food>`.
- **Exception handling:** `try/catch`, `finally`, and `InvalidQuantityException` for invalid input.
- **Multithreading:** `ReportThread implements Runnable`; `Thread.start()` runs report generation on a worker thread; `join()` waits for the result before showing the menu again.

## Run
Requires a Java JDK (Java 8 or later). In a terminal:

```sh
cd src
javac *.java
java Main
```

In VS Code or IntelliJ, open the `src` folder/project and run `Main.java`.

## Menu
1. Add Food Item
2. View Available Foods
3. Record Food Consumption
4. View Daily Consumption
5. Calculate Total Nutrition
6. Generate Daily Nutrition Report
7. Exit

## Example
Choose option 3, enter `Rice`, then `200`. Choose option 5 to see 260.00 kcal, 5.40 g protein, 56.00 g carbohydrates, and 0.60 g fat (using the sample rice values). Choose option 6 to create the report in a separate thread.

## Calculation
Nutrient consumed = quantity in grams / 100 × nutrient per 100 grams.

## Important notes
- Sample nutrition values are illustrative; real values vary by preparation and source.
- This version keeps records **in memory only**. Data is cleared when the application exits. Database saving and CSV export are planned for Evaluation 2.
- The report uses a snapshot of entries. `join()` intentionally waits for report completion, so the console menu does not remain interactive while the report is being printed.
- Non-numeric, negative, zero-quantity, `NaN`, and infinite numeric inputs are rejected where appropriate.

## Future Evaluation 2
Add JDBC persistence, user-defined nutrition targets, Stream API calculations, and CSV export.
