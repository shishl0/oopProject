package oopProject.exceptions;


public class SystemException extends RuntimeException {

    private final String errorCode;

    public SystemException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public SystemException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    @Override
    public String toString() {
        return "[SystemException | code=" + errorCode + "] " + getMessage();
    }
}
