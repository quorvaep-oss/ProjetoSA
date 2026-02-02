package exception;

public class LoginInvalidoException extends Exception {
	
	public LoginInvalidoException() {
        super("Email ou senha inválidos.");
    }
}
