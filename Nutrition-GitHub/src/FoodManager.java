import java.util.ArrayList;
import java.util.HashMap;

// Keeps all the available food items.
public class FoodManager {

    // ArrayList keeps the foods in the order they were added (used for display)
    private ArrayList<Food> foodList = new ArrayList<Food>();

    // HashMap lets us find a food quickly by its name (key = lowercase name)
    private HashMap<String, Food> foodMap = new HashMap<String, Food>();

    // Returns true if added, false if a food with this name already exists
    public boolean addFood(Food food) {
        String key = food.getName().trim().toLowerCase(java.util.Locale.ROOT);

        if (foodMap.containsKey(key)) {
            return false;
        }

        foodList.add(food);
        foodMap.put(key, food);
        return true;
    }

    // Returns the Food, or null if it is not found
    public Food findFood(String foodName) {
        return foodMap.get(foodName.trim().toLowerCase(java.util.Locale.ROOT));
    }

    public void displayFoods() {
        if (foodList.isEmpty()) {
            System.out.println("No food items available.");
            return;
        }

        System.out.println("\nAvailable foods (values per 100 g)");
        System.out.printf("%-12s %10s %10s %10s %10s%n",
                "Food", "Calories", "Protein", "Carbs", "Fats");
        System.out.println("---------------------------------------------------------");

        for (Food food : foodList) {
            food.display();
        }
    }
}
