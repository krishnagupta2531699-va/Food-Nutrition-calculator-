// Stores one food that the user ate and how many grams they ate.
public class FoodEntry {

    private Food food;
    private double quantity;   // in grams

    public FoodEntry(Food food, double quantity) throws InvalidQuantityException {
        // A quantity of zero or less makes no sense, so we throw an exception
        if (!Double.isFinite(quantity) || quantity <= 0) {
            throw new InvalidQuantityException("Quantity must be greater than 0 grams.");
        }
        this.food = food;
        this.quantity = quantity;
    }

    public Food getFood() {
        return food;
    }

    public double getQuantity() {
        return quantity;
    }

    // Nutrient consumed = (quantity / 100) x nutrient per 100 grams
    public double getCalories() {
        return (quantity / 100) * food.getCalories();
    }

    public double getProtein() {
        return (quantity / 100) * food.getProtein();
    }

    public double getCarbs() {
        return (quantity / 100) * food.getCarbs();
    }

    public double getFats() {
        return (quantity / 100) * food.getFats();
    }

    // Prints one row of the consumption table
    public void display() {
        System.out.printf("%-12s %8.2f %10.2f %10.2f %10.2f %10.2f%n",
                food.getName(), quantity, getCalories(), getProtein(), getCarbs(), getFats());
    }
}
