import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;

// New in Evaluation 2: Stream API calculations and CSV file handling.
public class NutritionExtras {
    public static double[] totals(ArrayList<FoodEntry> entries) {
        double calories = entries.stream().mapToDouble(e -> e.getCalories()).sum();
        double protein = entries.stream().mapToDouble(e -> e.getProtein()).sum();
        double carbs = entries.stream().mapToDouble(e -> e.getCarbs()).sum();
        double fats = entries.stream().mapToDouble(e -> e.getFats()).sum();
        return new double[] {calories, protein, carbs, fats};
    }

    public static void compare(ArrayList<FoodEntry> entries, Target target) {
        double[] total = totals(entries);
        System.out.println("\n---- Daily Target Comparison ----");
        printRow("Calories", total[0], target.calories, "kcal");
        printRow("Protein", total[1], target.protein, "g");
        printRow("Carbs", total[2], target.carbs, "g");
        printRow("Fats", total[3], target.fats, "g");
    }

    private static void printRow(String name, double eaten, double target, String unit) {
        System.out.printf("%-8s %.2f / %.2f %s (%.1f%%). Remaining: %.2f %s%n",
                name, eaten, target, unit, eaten * 100 / target,
                Math.max(0, target - eaten), unit);
    }

    public static String exportCsv(LocalDate day, ArrayList<FoodEntry> entries)
            throws IOException {
        String fileName = "nutrition_" + day + ".csv";
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("Food,Grams,Calories,Protein,Carbs,Fats\n");
            for (FoodEntry entry : entries) {
                String foodName = entry.getFood().getName().replace("\"", "\"\"");
                writer.write(String.format(Locale.US, "\"%s\",%.2f,%.2f,%.2f,%.2f,%.2f%n",
                        foodName, entry.getQuantity(), entry.getCalories(),
                        entry.getProtein(), entry.getCarbs(), entry.getFats()));
            }
            double[] total = totals(entries);
            writer.write(String.format(Locale.US, "TOTAL,,%.2f,%.2f,%.2f,%.2f%n",
                    total[0], total[1], total[2], total[3]));
        }
        return fileName;
    }
}
