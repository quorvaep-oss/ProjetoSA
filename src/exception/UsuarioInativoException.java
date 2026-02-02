package exception;

public class UsuarioInativoException extends Exception{

	public UsuarioInativoException() {
        super("Usuário inativo. Procure o gerente.");
    }
}
