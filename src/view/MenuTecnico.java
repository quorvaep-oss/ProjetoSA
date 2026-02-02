package view;

import model.OrdemServico;
import model.StatusOS;
import model.Usuario;
import repository.HistoricoOSRepository;
import repository.OrdemServicoRepository;
import service.OrdemServicoService;

import java.util.List;
import java.util.Scanner;

public class MenuTecnico {
	
	public static void exibir(Usuario tecnico) {
        Scanner sc = new Scanner(System.in);
        int opcao;

        do {
            System.out.println("\n=== MENU TÉCNICO ===");
            System.out.println("1 - Minhas Ordens de Serviço");
            System.out.println("2 - Alterar status da OS");
            System.out.println("3 - Meu histórico");
            System.out.println("0 - Logout");
            System.out.print("Opção: ");

            opcao = sc.nextInt();

            switch (opcao) {
                case 1 -> listarOS(tecnico);
                case 2 -> atualizarStatusOS(tecnico);
                case 3 -> verHistorico();
                case 0 -> System.out.println("Logout realizado.");
                default -> System.out.println("Opção inválida.");
            }
          

        } while (opcao != 0);
    }


	private static void atualizarStatusOS(Usuario tecnico) {
	    Scanner sc = new Scanner(System.in);
	    OrdemServicoService service = new OrdemServicoService();

	    System.out.print("ID da OS: ");
	    int id = sc.nextInt();

	    System.out.println("Novo status:");
	    System.out.println("1 - EM_EXECUCAO");
	    System.out.println("2 - FINALIZADA");
	    int opcao = sc.nextInt();

	    StatusOS status = switch (opcao) {
	        case 1 -> StatusOS.EM_ANDAMENTO;
	        case 2 -> StatusOS.FECHADA;
	        default -> null;
	    };

	    if (status == null) {
	        System.out.println("Status inválido.");
	        return;
	    }

	    try {
	        service.alterarStatus(tecnico, id, status);
	        System.out.println("Status atualizado.");
	    } catch (Exception e) {
	        System.out.println(e.getMessage());
	        
	    }
	}

	private static void listarOS(Usuario tecnico) {

        List<OrdemServico> lista =
                OrdemServicoRepository.buscarPorTecnico(tecnico.getId());

        if (lista.isEmpty()) {
            System.out.println("Nenhuma OS encontrada.");
            return;
        }

        System.out.println("\n--- MINHAS ORDENS DE SERVIÇO ---");

        for (OrdemServico os : lista) {
            System.out.println(
                    "OS Nº: " + os.getId() +
                    " | Máquina: " + os.getIdMaquina() +
                    " | Tipo: " + os.getTipo() +
                    " | Status: " + os.getStatus() +
                    " | Custo: R$ " + os.getCusto()
            );
        }
    }
	
	private static void verHistorico() {

	    Scanner sc = new Scanner(System.in);
	    System.out.print("Informe o ID da OS: ");
	    int idOS = sc.nextInt();

	    List<String> historico =
	            HistoricoOSRepository.listarPorOS(idOS);

	    if (historico.isEmpty()) {
	        System.out.println("Nenhum histórico encontrado.");
	        return;
	    }

	    System.out.println("\n--- HISTÓRICO DA OS ---");
	    historico.forEach(System.out::println);
	}
	


	
}
