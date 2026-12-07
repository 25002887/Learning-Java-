package exception;

public class StorageFullException extends Exception {

    private static final long serialVersionUID = 1L;

    public StorageFullException(String message) {
        super(message);
    }
}

