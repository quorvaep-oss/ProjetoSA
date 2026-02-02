package repository;

import database.JDBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RelatorioRepository {
	
    public ResultSet relatorioMensal(int mes, int ano) {

        String sql = """
            SELECT
                COUNT(*) AS total_os,
                SUM(custo) AS custo_total,
                AVG(custo) AS custo_medio,
                SUM(CASE WHEN tipo = 'CORRETIVA' THEN 1 ELSE 0 END) AS corretivas,
                SUM(CASE WHEN tipo = 'PREVENTIVA' THEN 1 ELSE 0 END) AS preventivas
            FROM ordem_servico
            WHERE status = 'FECHADA'
              AND MONTH(data_fechamento) = ?
              AND YEAR(data_fechamento) = ?
        """;

        try {
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, mes);
            ps.setInt(2, ano);
            return ps.executeQuery();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar relatório mensal", e);
        }
    }
}
