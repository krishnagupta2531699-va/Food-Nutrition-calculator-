import java.util.ArrayList;

// A Runnable task that generates the report in a separate thread.
public class ReportThread implements Runnable {

    private NutritionCalculator calculator;
    private ArrayList<FoodEntry> snapshot;

    public ReportThread(NutritionCalculator calculator, ArrayList<FoodEntry> snapshot) {
        this.calculator = calculator;
        this.snapshot = snapshot;
    }

    // This method runs inside the new thread after start() is called
    @Override
    public void run() {
        String report = calculator.generateSummary(snapshot);
        System.out.println(report);
    }
}
