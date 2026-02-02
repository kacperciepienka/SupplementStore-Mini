package pl.kacper;

public class CantUseThisLoginException extends RuntimeException {
    public CantUseThisLoginException(String message) {
        super(message);
    }
}
