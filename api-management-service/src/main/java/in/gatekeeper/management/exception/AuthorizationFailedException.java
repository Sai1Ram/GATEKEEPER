package in.gatekeeper.management.exception;

public class AuthorizationFailedException extends RuntimeException{
    public AuthorizationFailedException(String message){
        super(message);
    }
}
