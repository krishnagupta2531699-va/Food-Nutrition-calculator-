// New in Evaluation 2: the user's daily nutrition targets.
public class Target {
    public final double calories;
    public final double protein;
    public final double carbs;
    public final double fats;

    public Target(double calories, double protein, double carbs, double fats) {
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fats = fats;
    }
}
