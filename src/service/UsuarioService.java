package service;

import exception.PermissaoNegadaException;
import model.Role;
import model.Usuario;
import repository.UsuarioRepository;
import util.PasswordUtil;

public class UsuarioService {

	private UsuarioRepository repo = new UsuarioRepository();

    public void cadastrarFuncionario(Usuario gerenteLogado,
                                     String nome,
                                     String email,
                                     String senha,
                                     Role role)
            throws PermissaoNegadaException {

        if (gerenteLogado.getRole() != Role.GERENTE) {
            throw new PermissaoNegadaException();
        }

        String senhaHash = PasswordUtil.hash(senha);

        Usuario novo = new Usuario(nome, email, senhaHash, role);

        repo.cadastrar(novo);
    }
	
}
