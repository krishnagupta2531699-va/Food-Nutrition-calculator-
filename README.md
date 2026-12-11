# Food Nutrition Calculator — ONE combined Java project

This is your original Evaluation 1 project **extended** with MySQL JDBC,
Stream API, daily goals, saved consumption history and CSV export.
**Only `Main.java` starts the application. There is no second main class.**

## What stayed the same

The following SIX original Java files are byte-for-byte identical to the improved Evaluation 1 ZIP:
`Food.java`, `FoodEntry.java`, `FoodManager.java`, `NutritionCalculator.java`,
`ReportThread.java`, `InvalidQuantityException.java`.

`Main.java` keeps the original food input/calculation/report methods. Its menu
and startup were extended to call Evaluation 2 features; one line inside
`addFoodItem()` records which food to save.

## Folder structure

```
FoodNutritionCalculator/
  src/
    Main.java                <-- SINGLE starting point
    Food.java                <-- unchanged
    FoodEntry.java           <-- unchanged
    FoodManager.java         <-- unchanged
    NutritionCalculator.java <-- unchanged
    ReportThread.java        <-- unchanged
    InvalidQuantityException.java <-- unchanged
    Database.java            <-- new: MySQL/JDBC
    Target.java              <-- new: nutrition targets
    NutritionExtras.java     <-- new: Stream API and CSV
    Evaluation2Features.java <-- new: new menu features
  lib/                       <-- put Connector/J JAR here
  database.sql               <-- execute in MySQL Workbench
  run.bat                    <-- double-click on Windows
  README.md
```

## Step-by-step setup (Windows, VS Code)

1. Have Java JDK 17+ installed; check `java -version` and `javac -version`.
2. Install and start **MySQL Server**; open MySQL Workbench.
3. Open `database.sql` in Workbench and execute the entire file (lightning icon).
   It creates database `nutrition_eval2` and tables `foods`, `meals`, `targets`.
4. Download the official **MySQL Connector/J** ZIP from
   https://dev.mysql.com/downloads/connector/j/
   Extract the JAR file named `mysql-connector-j-...jar` and place it in `lib/`.
5. Open **this** `FoodNutritionCalculator` folder in VS Code. Open a terminal
   and type:

   ```powershell
   cd src
   javac *.java
   java -cp ".;../lib/*" Main
   ```

   (The semicolon `;` is for Windows. On macOS/Linux use `:` instead.)

   Or double-click `run.bat` from the project folder.
6. Enter your local MySQL username (usually root) and password when prompted.
   The password is NOT stored in the Java source files.
7. You will see one menu with options 1–11.

## Recommended test

1. Option 2: list starter foods.
2. Option 3: record Rice, 200 grams; data is saved automatically in MySQL.
3. Option 5: verify totals (260 kcal, 5.40 g protein, 56 g carbs, 0.60 g fats).
4. Option 6: report via the original `ReportThread` with `start()` and `join()`.
5. Option 7: set targets such as 2200, 100, 250, 70.
6. Option 8: compare targets using the new Stream API code.
7. Option 9: enter today's date as YYYY-MM-DD to view saved history.
8. Option 10: export `nutrition_YYYY-MM-DD.csv` (in the current working folder,
   typically `src` when run from the provided commands).
9. Option 11: exit, restart the same app, then option 4 to see saved foods.

Check stored rows in MySQL Workbench:

```sql
USE nutrition_eval2;
SELECT * FROM foods;
SELECT * FROM meals;
SELECT * FROM targets;
```

## Viva: syllabus topic -> file

| Topic | Code |
| --- | --- |
| Collections and Generics | `FoodManager.java`, `NutritionCalculator.java` |
| Exception Handling | `Main.java`, `FoodEntry.java`, `InvalidQuantityException.java` |
| Multithreading | `Main.generateReport()`, `ReportThread.java` |
| JDBC (MySQL) | `Database.java` uses `DriverManager`, `PreparedStatement`, `ResultSet` |
| Stream API and Lambda | `NutritionExtras.totals()` |
| File Handling | `NutritionExtras.exportCsv()` uses `FileWriter` |

## Notes

- This is a console app, not a GUI. MySQL Server must be running.
- The program uses your PC's current date for daily consumption. History is stored in MySQL.
- Keep this source code private if you change it to include any personal passwords.
- The program was compiled and core logic tested, but live MySQL login
  must be tested on your own computer with your Connector/J driver.
