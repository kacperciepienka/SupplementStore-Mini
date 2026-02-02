package pl.kacper;

public class CantFindThisCategoryException extends RuntimeException {
    public CantFindThisCategoryException(String message) {
        super(message);
    }
}
