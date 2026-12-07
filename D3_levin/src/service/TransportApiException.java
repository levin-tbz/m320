package service;

public class TransportApiException extends Exception {
    public TransportApiException(String message) {
        super(message);
    }

    public TransportApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
