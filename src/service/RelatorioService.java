package service;

import exception.PermissaoNegadaException;
import model.Role;
import model.Usuario;
import repository.RelatorioRepository;

import java.sql.ResultSet;

public class RelatorioService {
	private RelatorioRepository repo = new RelatorioRepository();

    public void gerarRelatorioMensal(Usuario usuario, int mes, int ano)
            throws PermissaoNegadaException {

        if (usuario.getRole() != Role.GERENTE) {
            throw new PermissaoNegadaException();
        }

        try {
            ResultSet rs = repo.relatorioMensal(mes, ano);

            if (rs.next()) {
                System.out.println("\n=== RELATÓRIO MENSAL ===");
                System.out.println("Mês/Ano: " + mes + "/" + ano);
                System.out.println("Total de OS: " + rs.getInt("total_os"));
                System.out.println("OS Corretivas: " + rs.getInt("corretivas"));
                System.out.println("OS Preventivas: " + rs.getInt("preventivas"));
                System.out.println("Custo Total: R$ " + rs.getDouble("custo_total"));
                System.out.println("Custo Médio: R$ " + rs.getDouble("custo_medio"));
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao processar relatório", e);
        }
    }
}
