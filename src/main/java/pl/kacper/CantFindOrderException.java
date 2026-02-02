package pl.kacper;

public class CantFindOrderException extends RuntimeException {
    public CantFindOrderException(String message) {
        super(message);
    }
}
