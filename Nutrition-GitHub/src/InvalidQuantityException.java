// Custom exception used when the quantity entered is zero or negative
public class InvalidQuantityException extends Exception {

    public InvalidQuantityException(String message) {
        super(message);
    }
}
