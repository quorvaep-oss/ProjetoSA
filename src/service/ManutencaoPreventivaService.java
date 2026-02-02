package service;

import java.time.LocalDate;

import exception.PermissaoNegadaException;
import model.*;
import repository.ManutencaoPreventivaRepository;

import java.time.LocalDate;
import java.util.List;

public class ManutencaoPreventivaService {
	private ManutencaoPreventivaRepository repo = new ManutencaoPreventivaRepository();

    public void agendar(Usuario usuario, String maquina, LocalDate data,
                        String descricao, double custo)
            throws PermissaoNegadaException {

        if (usuario.getRole() != Role.SUPERVISOR) {
            throw new PermissaoNegadaException();
        }

        int id = repo.proximoId();
        ManutencaoPreventiva m =
                new ManutencaoPreventiva(id, maquina, data, descricao, custo);

        repo.salvar(m);
    }

    public List<ManutencaoPreventiva> listar() {
        return repo.listarTodas();
    }

    public void realizar(Usuario usuario, int id)
            throws PermissaoNegadaException {

        if (usuario.getRole() != Role.TECNICO) {
            throw new PermissaoNegadaException();
        }

        repo.atualizarStatus(id, StatusManutencao.REALIZADA);
    }
}
