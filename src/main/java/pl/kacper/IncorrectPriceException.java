package pl.kacper;

public class IncorrectPriceException extends RuntimeException {
    public IncorrectPriceException(String message) {
        super(message);
    }
}

