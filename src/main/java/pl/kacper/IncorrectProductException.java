package pl.kacper;

public class IncorrectProductException extends RuntimeException {
    public IncorrectProductException(String message) {
        super(message);
    }
}
