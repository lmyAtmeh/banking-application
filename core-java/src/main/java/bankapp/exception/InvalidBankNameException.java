package bankapp.exception;

public class InvalidBankNameException extends RuntimeException {

    public InvalidBankNameException(String message) {
        super(message);
    }
}