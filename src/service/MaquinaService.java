package service;

import exception.PermissaoNegadaException;
import model.Maquina;
import model.Role;
import model.StatusMaquina;
import model.Usuario;
import repository.MaquinaRepository;

import java.util.List;

public class MaquinaService {

    private MaquinaRepository repo = new MaquinaRepository();

    public void cadastrarMaquina(Usuario usuario, Maquina maquina)
            throws PermissaoNegadaException {

        if (usuario.getRole() != Role.GERENTE) {
            throw new PermissaoNegadaException();
        }

        repo.cadastrar(maquina);
    }

    public List<Maquina> listar() {
        return repo.listarTodas();
    }

    public void alterarStatus(Usuario usuario, int id, StatusMaquina status)
            throws PermissaoNegadaException {

        if (usuario.getRole() != Role.GERENTE) {
            throw new PermissaoNegadaException();
        }

        repo.atualizarStatus(id, status);
    }
}
