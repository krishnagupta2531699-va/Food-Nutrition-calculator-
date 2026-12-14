// Stores one food item. All nutrition values are per 100 grams.
public class Food {

    private String name;
    private double calories;
    private double protein;
    private double carbs;
    private double fats;

    public Food(String name, double calories, double protein, double carbs, double fats) {
        this.name = name;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fats = fats;
    }

    public String getName() {
        return name;
    }

    public double getCalories() {
        return calories;
    }

    public double getProtein() {
        return protein;
    }

    public double getCarbs() {
        return carbs;
    }

    public double getFats() {
        return fats;
    }

    // Prints one row of the food table
    public void display() {
        System.out.printf("%-12s %10.2f %10.2f %10.2f %10.2f%n",
                name, calories, protein, carbs, fats);
    }
}
