package pl.kacper;

public class EmptyOrdersException extends RuntimeException {
    public EmptyOrdersException(String message) {
        super(message);
    }
}
