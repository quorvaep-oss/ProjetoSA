package view;

import exception.PermissaoNegadaException;
import model.Maquina;
import model.RankingTecnico;
import model.Role;
import model.StatusMaquina;
import model.TipoOS;
import model.Usuario;
import service.MaquinaService;
import service.OrdemServicoService;
import service.RelatorioService;
import service.UsuarioService;
import util.BackupUtil;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class MenuGerente {

    public static void exibir(Usuario gerente) {
        Scanner sc = new Scanner(System.in);
        int opcao;

        do {
            System.out.println("\n=== MENU GERENTE ===");
            System.out.println("1 - Cadastrar funcionário");
            System.out.println("2 - Relatórios gerais");
            System.out.println("3 - Indicadores de custo");
            System.out.println("4 - Ranking de técnicos");
            System.out.println("5 - Máquinas críticas");
            System.out.println("6 - Exportar ranking de técnicos (CSV)");
            System.out.println("7 - Backup do banco de dados");
            System.out.println("8 - Restaurar banco de dados");
            System.out.println("9 - Relatório consolidado mensal");
            System.out.println("0 - Logout");
            System.out.print("Opção: ");

            opcao = sc.nextInt();
            sc.nextLine(); // limpar buffer

            switch (opcao) {
                case 1 -> cadastrarUsuario(gerente);
                case 2 -> relatorioCustos(gerente);
                case 3 -> indicadoresCusto(gerente);
                case 4 -> rankingTecnicos(gerente);
                case 5 -> maquinasCriticas(gerente);
                case 6 -> exportarRankingCSVMenu(gerente); //falta só isso
                case 7 -> BackupUtil.backupBanco(
                        "C:/Users/USUARIO/Desktop/backup_wegsa.sql\r\n"
                        
                		);
                case 8 -> restaurarBanco(gerente);
                case 9 -> relatorioMensal(gerente);
                case 0 -> System.out.println("Logout realizado.");
                default -> System.out.println("Opção inválida.");
            }

        } while (opcao != 0);
    }

    private static void cadastrarUsuario(Usuario gerente) {
        Scanner sc = new Scanner(System.in);
        UsuarioService service = new UsuarioService();

        System.out.println("\n=== CADASTRO DE FUNCIONÁRIO ===");

        System.out.print("Nome: ");
        String nome = sc.nextLine();

        System.out.print("Email: ");
        String email = sc.nextLine();

        System.out.print("Senha: ");
        String senha = sc.nextLine();

        System.out.println("Função:");
        System.out.println("1 - Técnico");
        System.out.println("2 - Supervisor");
        System.out.println("3 - Gerente");
        System.out.print("Opção: ");

        int opcaoRole = sc.nextInt();
        sc.nextLine(); // limpar buffer

        Role role = switch (opcaoRole) {
            case 1 -> Role.TECNICO;
            case 2 -> Role.SUPERVISOR;
            case 3 -> Role.GERENTE;
            default -> null;
        };

        if (role == null) {
            System.out.println("Função inválida. Cadastro cancelado.");
            return;
        }

        try {
            service.cadastrarFuncionario(gerente, nome, email, senha, role);
            System.out.println("Usuário cadastrado com sucesso!");
        } catch (PermissaoNegadaException e) {
            System.out.println(e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Erro inesperado ao cadastrar usuário.");
        }
    }
    
    
    private static void cadastrarMaquina(Usuario gerente) {
        Scanner sc = new Scanner(System.in);
        MaquinaService service = new MaquinaService();

        System.out.print("Nome da máquina: ");
        String nome = sc.nextLine();

        System.out.print("Setor: ");
        String setor = sc.nextLine();

        Maquina maquina = new Maquina(nome, setor, StatusMaquina.OPERANDO);

        try {
            service.cadastrarMaquina(gerente, maquina);
            System.out.println("Máquina cadastrada com sucesso!");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private static void listarMaquinas() {
        MaquinaService service = new MaquinaService();

        System.out.println("\n=== MÁQUINAS ===");

        service.listar().forEach(m ->
            System.out.println(
                m.getId() + " | " +
                m.getNome() + " | " +
                m.getSetor() + " | " +
                m.getStatus()
            )
        );
    }

    private static void alterarStatusMaquina(Usuario gerente) {
        Scanner sc = new Scanner(System.in);
        MaquinaService service = new MaquinaService();

        listarMaquinas();

        System.out.print("ID da máquina: ");
        int id = sc.nextInt();

        System.out.println("Novo status:");
        System.out.println("1 - OPERANDO");
        System.out.println("2 - PARADA");
        System.out.println("3 - MANUTENCAO");
        int opcao = sc.nextInt();

        StatusMaquina status = switch (opcao) {
            case 1 -> StatusMaquina.OPERANDO;
            case 2 -> StatusMaquina.PARADA;
            case 3 -> StatusMaquina.MANUTENCAO;
            default -> null;
        };

        if (status == null) {
            System.out.println("Status inválido.");
            return;
        }

        try {
            service.alterarStatus(gerente, id, status);
            System.out.println("Status atualizado.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
    
    private static void relatorioCustos(Usuario gerente) {

        OrdemServicoService service = new OrdemServicoService();

        try {
            Map<TipoOS, Double> relatorio = service.relatorioCustos(gerente);

            System.out.println("\n=== RELATÓRIO DE CUSTOS ===");
            relatorio.forEach((tipo, total) ->
                System.out.printf("Tipo: %s | Total: R$ %.2f%n", tipo, total)
            );

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
    
    private static void maquinasCriticas(Usuario gerente) {

        OrdemServicoService service = new OrdemServicoService();

        try {
            Map<Integer, Integer> criticas =
                    service.identificarMaquinasCriticas(gerente);

            System.out.println("\n=== MÁQUINAS CRÍTICAS ===");

            if (criticas.isEmpty()) {
                System.out.println("Nenhuma máquina crítica identificada.");
                return;
            }

            criticas.forEach((idMaquina, qtd) ->
                System.out.println("Máquina ID: " + idMaquina +
                                   " | OS corretivas: " + qtd)
            );

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void rankingTecnicos(Usuario gerente) {

        OrdemServicoService service = new OrdemServicoService();

        try {
            List<RankingTecnico> ranking =
                    service.rankingTecnicos(gerente);

            System.out.println("\n=== RANKING DE TÉCNICOS ===");

            if (ranking.isEmpty()) {
                System.out.println("Nenhum dado disponível.");
                return;
            }

            int posicao = 1;
            for (RankingTecnico r : ranking) {
                System.out.println(
                    posicao++ + "º | Técnico ID: " + r.getIdTecnico() +
                    " | OS fechadas: " + r.getTotalOS()
                );
            }

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    
    private Map<String, Double> converterParaMap(List<RankingTecnico> ranking) {
        Map<String, Double> map = new LinkedHashMap<>();
        for (RankingTecnico r : ranking) {
            map.put("Técnico " + r.getIdTecnico(), (double) r.getTotalOS());
        }
        return map;
    }
    
    private static void exportarRankingCSVMenu(Usuario gerente) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Caminho do arquivo (ex: C:/Users/USUARIO/Desktop/ranking.csv): ");
        String caminho = sc.nextLine();

        OrdemServicoService service = new OrdemServicoService();
        service.exportarRankingCSV(gerente, caminho);
    }

    
    public void exportarRankingCSV(Usuario gerente, String caminho) {
        OrdemServicoService service = new OrdemServicoService();

        try {
            // 1. Obtém lista de ranking
            List<RankingTecnico> listaRanking = service.rankingTecnicos(gerente);

            // 2. Converte para Map (opcional, facilita o CSV)
            Map<String, Double> rankingMap = converterParaMap(listaRanking);

            // 3. Cria e escreve o CSV usando o caminho informado pelo usuário
            try (BufferedWriter writer = new BufferedWriter(new FileWriter("C:\\Users\\USUARIO\\Desktop\\Relatorio csv"))) {

                // Cabeçalho
                writer.write("Técnico ID,OS Fechadas\n");

                // Dados
                for (Map.Entry<String, Double> entry : rankingMap.entrySet()) {
                    writer.write(entry.getKey() + "," + entry.getValue().intValue()); // OS fechadas são inteiros
                    writer.newLine();
                }
            }

            System.out.println("Arquivo CSV gerado com sucesso em: " + caminho);

        } catch (IOException e) {
            throw new RuntimeException("Erro ao gerar arquivo CSV: " + e.getMessage(), e);
        } catch (Exception e) {
            System.out.println("Erro ao gerar ranking: " + e.getMessage());
        }
    }



    
    private static void indicadoresCusto(Usuario gerente) {

        OrdemServicoService service = new OrdemServicoService();

        try {
            double total = service.custoTotal(gerente);
            double medio = service.custoMedio(gerente);
            Map<TipoOS, Double> porTipo = service.custoPorTipo(gerente);

            System.out.println("\n=== INDICADORES DE CUSTO ===");
            System.out.printf("Custo total de manutenção: R$ %.2f%n", total);
            System.out.printf("Custo médio por OS: R$ %.2f%n", medio);

            System.out.println("\nCusto por tipo de OS:");
            porTipo.forEach((tipo, valor) ->
                System.out.printf(" - %s: R$ %.2f%n", tipo, valor)
            );

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
    
    private static void backupBanco(Usuario gerente) {

        Scanner sc = new Scanner(System.in);
        OrdemServicoService service = new OrdemServicoService();

        System.out.print("Caminho do backup (ex: backup.sql): ");
        String caminho = sc.nextLine();

        try {
            service.backupBanco(gerente, caminho);
            System.out.println("Backup realizado com sucesso.");
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    
    private static void restaurarBanco(Usuario gerente) {

        Scanner sc = new Scanner(System.in);
        OrdemServicoService service = new OrdemServicoService();

        System.out.print("Caminho do arquivo SQL: ");
        String caminho = sc.nextLine();

        try {
            service.restaurarBanco(gerente, caminho);
            System.out.println("Restauração concluída.");
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }
    
    private static void relatorioMensal(Usuario gerente) {
    	
    	Scanner sc = new Scanner(System.in);
    	RelatorioService relatorioService = new RelatorioService();
    	
        System.out.print("Mês (1-12): ");
        int mes = sc.nextInt();

        System.out.print("Ano: ");
        int ano = sc.nextInt();

        try {
            relatorioService.gerarRelatorioMensal(gerente, mes, ano);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }


}
