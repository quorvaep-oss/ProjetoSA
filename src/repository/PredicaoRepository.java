package repository;

import database.JDBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PredicaoRepository {
	
	public List<Integer> maquinasCriticas() {

        String sql = """
            SELECT id_maquina
            FROM ordem_servico
            WHERE tipo = 'CORRETIVA'
              AND status = 'FECHADA'
              AND data_fechamento >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)
            GROUP BY id_maquina
            HAVING COUNT(*) >= 3 OR SUM(custo) >= 5000
        """;

        List<Integer> maquinas = new ArrayList<>();

        try (
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                maquinas.add(rs.getInt("id_maquina"));
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro na análise preditiva", e);
        }

        return maquinas;
    }
}
