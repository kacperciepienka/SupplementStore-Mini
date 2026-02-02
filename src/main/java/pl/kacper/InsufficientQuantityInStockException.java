package pl.kacper;

public class InsufficientQuantityInStockException extends RuntimeException {
    public InsufficientQuantityInStockException(String message) {
        super(message);
    }
}
