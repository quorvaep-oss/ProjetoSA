package service;

import database.JDBConnection;
import model.OrdemServico;
import model.Usuario;
import repository.OrdemServicoRepository;
import repository.ShadowRepository;
import util.DatabaseStatus;

import java.sql.Connection;

public class OrdemServicoFallbackService {

    // Repositório do banco principal
    private OrdemServicoRepository repo;

    // Conexão com shadow database (offline)
    private ShadowRepository shadowRepo;

    // Construtor
    public OrdemServicoFallbackService(Connection shadowConnection) {
        this.repo = new OrdemServicoRepository();
        this.shadowRepo = new ShadowRepository(shadowConnection);
    }

    /**
     * Abre uma Ordem de Serviço com fallback para shadow database
     * em caso de banco principal offline.
     *
     * @param usuario Usuário que está abrindo a OS
     * @param os      Objeto OrdemServico a ser registrado
     */
    public void abrirOSComFallback(Usuario usuario, OrdemServico os) {

        // Verifica se o banco principal está online
        boolean bancoOnline = DatabaseStatus.online();

        if (bancoOnline) {
            try {
                // Tenta gravar no banco principal
                repo.abrir(os);
                System.out.println("OS registrada no banco principal com sucesso.");
            } catch (Exception e) {
                // Se der erro inesperado, grava no shadow database
                System.out.println("Erro ao gravar no banco principal: " + e.getMessage());
                salvarNoShadow(os);
            }
        } else {
            // Banco offline, grava no shadow database
            salvarNoShadow(os);
        }
    }

    /**
     * Método auxiliar para gravar no shadow database
     */
    private void salvarNoShadow(OrdemServico os) {
        try {
            // Aqui você pode salvar mais dados se quiser: tipo, técnico, custo
            String dados = "Descricao=" + os.getDescricao()
                    + ", Tipo=" + os.getTipo()
                    + ", TecnicoID=" + os.getIdTecnico()
                    + ", MaquinaID=" + os.getIdMaquina()
                    + ", Custo=" + os.getCusto();

            shadowRepo.registrar(
                    "ORDEM_SERVICO",
                    dados,
                    "INSERT"
            );

            System.out.println("Sistema offline. OS salva no shadow database.");

        } catch (Exception e) {
            System.out.println("Erro ao gravar no shadow database: " + e.getMessage());
        }
    }
}
