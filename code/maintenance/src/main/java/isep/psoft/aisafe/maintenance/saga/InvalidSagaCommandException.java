package isep.psoft.aisafe.maintenance.saga;

public class InvalidSagaCommandException extends RuntimeException {

    public InvalidSagaCommandException(String message) {
        super(message);
    }

    public InvalidSagaCommandException(String message, Throwable cause) {
        super(message, cause);
    }
}
