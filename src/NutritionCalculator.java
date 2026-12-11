import java.util.ArrayList;

// Stores today's consumption records and calculates the totals.
public class NutritionCalculator {

    private ArrayList<FoodEntry> entryList = new ArrayList<FoodEntry>();

    public void addEntry(FoodEntry entry) {
        entryList.add(entry);
    }

    public boolean isEmpty() {
        return entryList.isEmpty();
    }

    // Returns a copy of the list. The report thread works on this copy,
    // so the data cannot change while the report is being generated.
    public ArrayList<FoodEntry> getSnapshot() {
        return new ArrayList<FoodEntry>(entryList);
    }

    public void displayEntries() {
        if (entryList.isEmpty()) {
            System.out.println("No food consumed yet.");
            return;
        }

        System.out.println("\nToday's consumption");
        System.out.printf("%-12s %8s %10s %10s %10s %10s%n",
                "Food", "Grams", "Calories", "Protein", "Carbs", "Fats");
        System.out.println("-----------------------------------------------------------------");

        for (FoodEntry entry : entryList) {
            entry.display();
        }
    }

    public double getTotalCalories() {
        double totalCalories = 0;
        for (FoodEntry entry : entryList) {
            totalCalories = totalCalories + entry.getCalories();
        }
        return totalCalories;
    }

    public double getTotalProtein() {
        double totalProtein = 0;
        for (FoodEntry entry : entryList) {
            totalProtein = totalProtein + entry.getProtein();
        }
        return totalProtein;
    }

    public double getTotalCarbs() {
        double totalCarbs = 0;
        for (FoodEntry entry : entryList) {
            totalCarbs = totalCarbs + entry.getCarbs();
        }
        return totalCarbs;
    }

    public double getTotalFats() {
        double totalFats = 0;
        for (FoodEntry entry : entryList) {
            totalFats = totalFats + entry.getFats();
        }
        return totalFats;
    }

    public void displayTotals() {
        System.out.println("\n----- Total Nutrition -----");
        System.out.printf("Calories      : %.2f kcal%n", getTotalCalories());
        System.out.printf("Protein       : %.2f g%n", getTotalProtein());
        System.out.printf("Carbohydrates : %.2f g%n", getTotalCarbs());
        System.out.printf("Fats          : %.2f g%n", getTotalFats());
    }

    // Builds the daily summary from the list that is given to it
    // (the report thread gives it the snapshot).
    public String generateSummary(ArrayList<FoodEntry> entries) {
        double totalCalories = 0;
        double totalProtein = 0;
        double totalCarbs = 0;
        double totalFats = 0;

        String summary = "\n===== DAILY NUTRITION REPORT =====\n";
        summary = summary + "Foods eaten: " + entries.size() + "\n\n";

        for (FoodEntry entry : entries) {
            summary = summary + String.format("%-12s %8.2f g  ->  %8.2f kcal%n",
                    entry.getFood().getName(), entry.getQuantity(), entry.getCalories());

            totalCalories = totalCalories + entry.getCalories();
            totalProtein = totalProtein + entry.getProtein();
            totalCarbs = totalCarbs + entry.getCarbs();
            totalFats = totalFats + entry.getFats();
        }

        summary = summary + "\n";
        summary = summary + String.format("Total Calories      : %.2f kcal%n", totalCalories);
        summary = summary + String.format("Total Protein       : %.2f g%n", totalProtein);
        summary = summary + String.format("Total Carbohydrates : %.2f g%n", totalCarbs);
        summary = summary + String.format("Total Fats          : %.2f g%n", totalFats);
        summary = summary + "==================================";

        return summary;
    }
}
