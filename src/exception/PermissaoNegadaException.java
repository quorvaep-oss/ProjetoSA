package exception;

public class PermissaoNegadaException extends Exception {

	public PermissaoNegadaException() {
        super("Ação permitida somente para GERENTE.");
    }
}
