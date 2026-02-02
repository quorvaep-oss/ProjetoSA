package service;

import exception.PermissaoNegadaException;
import model.*;
import repository.OrdemServicoRepository;

import java.util.List;
import java.util.Map;

public class OrdemServicoService {

    private OrdemServicoRepository repo = new OrdemServicoRepository();

    public void abrirOS(Usuario usuario, OrdemServico os)
            throws PermissaoNegadaException {

        if (usuario.getRole() != Role.SUPERVISOR) {
            throw new PermissaoNegadaException();
        }

        repo.abrir(os);
    }

    public List<OrdemServico> listar() {
        return repo.listarTodas();
    }

    public void alterarStatus(Usuario usuario, int id, StatusOS status)
            throws PermissaoNegadaException {

        if (usuario.getRole() != Role.TECNICO) {
            throw new PermissaoNegadaException();
        }

        OrdemServicoRepository.atualizarStatus(id, usuario.getId(), status);
    }
    
    public List<OrdemServico> listarPorUsuario(Usuario usuario) {

        if (usuario.getRole() == Role.TECNICO) {
            return repo.listarPorTecnico(usuario.getId());
        }

        return repo.listarTodas();
    }
    
    public Map<TipoOS, Double> relatorioCustos(Usuario usuario) {

        if (usuario.getRole() != Role.GERENTE) {
            throw new RuntimeException("Acesso negado ao relatório de custos.");
        }

        return repo.relatorioCustoPorTipo();
    }
    
    public Map<Integer, Integer> identificarMaquinasCriticas(Usuario usuario) {

        if (usuario.getRole() != Role.GERENTE) {
            throw new RuntimeException("Acesso negado. Apenas gerente.");
        }

        return repo.maquinasCriticas();
    }
    
    public boolean verificarAlertaPreditivo(int idMaquina) {
        return repo.existeAlertaPreditivo(idMaquina);
    }
    
    public void abrirOSPreditiva(
            Usuario usuario,
            OrdemServico os
    ) throws PermissaoNegadaException {

        if (usuario.getRole() != Role.SUPERVISOR) {
            throw new PermissaoNegadaException();
        }

        if (!verificarAlertaPreditivo(os.getIdMaquina())) {
            throw new RuntimeException(
                "Não há alerta preditivo para esta máquina."
            );
        }

        repo.abrir(os);
    }
    
    public List<RankingTecnico> rankingTecnicos(Usuario usuario) {

        if (usuario.getRole() != Role.GERENTE) {
            throw new RuntimeException("Acesso negado. Apenas gerente.");
        }

        return repo.rankingTecnicos();
    }
    
    
    public void exportarRankingCSV(
            Usuario usuario,
            String caminho
    ) {

        if (usuario.getRole() != Role.GERENTE) {
            throw new RuntimeException("Acesso negado.");
        }

        List<RankingTecnico> ranking = repo.rankingTecnicos();
        util.CSVUtil.exportarRankingTecnicos(ranking, caminho);
    }
    
    public void indicadoresCusto(Usuario usuario) {

        if (usuario.getRole() != Role.GERENTE) {
            throw new RuntimeException("Acesso negado.");
        }
    }
    
    public double custoTotal(Usuario usuario) {
        validarGerente(usuario);
        return repo.custoTotal();
    }

    public double custoMedio(Usuario usuario) {
        validarGerente(usuario);
        return repo.custoMedioPorOS();
    }

    public Map<TipoOS, Double> custoPorTipo(Usuario usuario) {
        validarGerente(usuario);
        return repo.custoPorTipo();
    }

    private void validarGerente(Usuario usuario) {
        if (usuario.getRole() != Role.GERENTE) {
            throw new RuntimeException("Acesso negado.");
        }
    }

    public void backupBanco(Usuario usuario, String caminho) {

        if (usuario.getRole() != Role.GERENTE) {
            throw new RuntimeException("Acesso negado.");
        }

        util.BackupUtil.gerarBackup(caminho);
    }

    public void restaurarBanco(Usuario usuario, String caminho) {

        if (usuario.getRole() != Role.GERENTE) {
            throw new RuntimeException("Acesso negado.");
        }

        util.RestoreUtil.restaurarBackup(caminho);
    }

    public void fecharOS(Usuario usuario, int idOS, double custo)
            throws PermissaoNegadaException {

        if (usuario.getRole() != Role.TECNICO) {
            throw new PermissaoNegadaException();
        }

        boolean sucesso = OrdemServicoRepository.fecharOS(
                idOS,
                usuario.getId(),
                custo,
                usuario.getId()
        );

        if (!sucesso) {
            throw new RuntimeException("Falha ao fechar OS.");
        }
    }


}
