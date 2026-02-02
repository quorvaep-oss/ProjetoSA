package view;

import model.OrdemServico;
import model.TipoOS;
import model.Usuario;
import service.ManutencaoPreventivaService;
import service.MotorPreditivoService;
import service.OrdemServicoService;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class MenuSupervisor {
	
	public static void exibir(Usuario supervisor) {
        Scanner sc = new Scanner(System.in);
        int opcao;

        do {
            System.out.println("\n=== MENU SUPERVISOR ===");
            System.out.println("1 - Abrir nova OS");
            System.out.println("2 - Listar todas as OS");
            System.out.println("3 - Alertas preditivos");
            System.out.println("4 - Abrir OS preditiva");
            System.out.println("5 - Agendar manutenção preventiva");
            System.out.println("6 - Análise preditiva de falhas");
            System.out.println("0 - Logout");
            System.out.print("Opção: ");

            opcao = sc.nextInt();
            sc.nextLine(); // limpar buffer
            
            switch (opcao) {
                case 1 -> abrirOS(supervisor);
                case 2 -> listarOS(supervisor);
                case 3 -> verAlertas();
                case 4 -> abrirOSPreditiva(supervisor);
                case 5 -> agendarManutencao(supervisor);
                case 6 -> motorPreditivo(supervisor);
                case 0 -> System.out.println("Logout realizado.");
                default -> System.out.println("Opção inválida.");
            }
            

        } while (opcao != 0);
    }
	
	private static void abrirOS(Usuario supervisor) {
	    Scanner sc = new Scanner(System.in);
	    OrdemServicoService service = new OrdemServicoService();

	    System.out.print("Descrição da OS: ");
	    String descricao = sc.nextLine();

	    System.out.println("Tipo:");
	    System.out.println("1 - PREVENTIVA");
	    System.out.println("2 - CORRETIVA");
	    System.out.println("3 - PREDITIVA");
	    int tipoOp = sc.nextInt();

	    TipoOS tipo = switch (tipoOp) {
	        case 1 -> TipoOS.PREVENTIVA;
	        case 2 -> TipoOS.CORRETIVA;
	        case 3 -> TipoOS.PREDITIVA;
	        default -> null;
	    };

	    System.out.print("ID da máquina: ");
	    int idMaquina = sc.nextInt();

	    System.out.print("ID do técnico: ");
	    int idTecnico = sc.nextInt();

	    if (tipo == null) {
	        System.out.println("Tipo inválido.");
	        return;
	    }

	    OrdemServico os = new OrdemServico(descricao, tipo, idMaquina, idTecnico);

	    try {
	        service.abrirOS(supervisor, os);
	        System.out.println("OS aberta com sucesso!");
	    } catch (Exception e) {
	        System.out.println(e.getMessage());
	    }
	}

	private static void listarOS(Usuario usuario) {
	    OrdemServicoService service = new OrdemServicoService();

	    System.out.println("\n=== ORDENS DE SERVIÇO ===");

	    try {
	        // Busca todas as OS visíveis para o usuário
	        List<OrdemServico> ordens = service.listarPorUsuario(usuario);

	        if (ordens.isEmpty()) {
	            System.out.println("Nenhuma ordem de serviço encontrada.");
	            return;
	        }

	        // Exibe cada OS
	        for (OrdemServico os : ordens) {
	            System.out.printf(
	                "OS %d | Máquina: %d | Técnico: %d | Tipo: %s | Status: %s | Custo: R$ %.2f | " +
	                "Abertura: %s | Fechamento: %s | Descrição: %s%n",
	                os.getId(),
	                os.getIdMaquina(),
	                os.getIdTecnico(),
	                os.getTipo(),
	                os.getStatus(),
	                os.getCusto(),
	                os.getDataAbertura() != null ? os.getDataAbertura() : "-",
	                os.getDataFechamento() != null ? os.getDataFechamento() : "-",
	                os.getDescricao()
	            );
	        }

	    } catch (Exception e) {
	        System.out.println("Erro ao listar OS: " + e.getMessage());
	        e.printStackTrace();
	    }
	}
	
	
	private static void verAlertas() {

	    Scanner sc = new Scanner(System.in);
	    OrdemServicoService service = new OrdemServicoService();

	    System.out.print("ID da máquina: ");
	    int idMaquina = sc.nextInt();

	    boolean alerta = service.verificarAlertaPreditivo(idMaquina);

	    if (alerta) {
	        System.out.println(
	            "⚠ ALERTA: Máquina com falhas recorrentes."
	        );
	    } else {
	        System.out.println("Nenhum alerta para esta máquina.");
	    }
	}

	private static void abrirOSPreditiva(Usuario supervisor) {

	    Scanner sc = new Scanner(System.in);
	    OrdemServicoService service = new OrdemServicoService();

	    System.out.print("Descrição: ");
	    String desc = sc.nextLine();

	    System.out.print("ID da máquina: ");
	    int idMaquina = sc.nextInt();
	    sc.nextLine(); 

	    OrdemServico os = new OrdemServico(
	            desc,
	            TipoOS.PREDITIVA,
	            idMaquina,
	            supervisor.getId()
	    );

	    try {
	        service.abrirOSPreditiva(supervisor, os);
	        System.out.println("OS preditiva aberta com sucesso.");
	    } catch (Exception e) {
	        System.out.println("Erro: " + e.getMessage());
	    }
	}

	private static void agendarManutencao(Usuario usuario) {

		Scanner sc = new Scanner(System.in);
		ManutencaoPreventivaService service =
	            new ManutencaoPreventivaService();
		
	    System.out.print("Máquina: ");
	    String maquina = sc.nextLine();

	    System.out.print("Data (YYYY-MM-DD): ");
	    String dataStr = sc.nextLine();

	    System.out.print("Descrição: ");
	    String descricao = sc.nextLine();

	    System.out.print("Custo estimado: ");
	    double custo = sc.nextDouble();
	    sc.nextLine();

	    try {
	        service.agendar(
	                usuario,
	                maquina,
	                LocalDate.parse(dataStr),
	                descricao,
	                custo
	        );
	        System.out.println("Manutenção preventiva agendada.");
	    } catch (Exception e) {
	        System.out.println(e.getMessage());
	    }
	}
	
	private static void motorPreditivo(Usuario usuario) {
		
		MotorPreditivoService motorService = new MotorPreditivoService();
		
	    try {
	        motorService.analisar(usuario);
	    } catch (Exception e) {
	        System.out.println(e.getMessage());
	    }
	}

	
}
