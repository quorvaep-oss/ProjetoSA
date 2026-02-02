package repository;

import database.JDBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class AuditoriaRepository {
	 public static void registrar(
	            Connection conn,
	            int usuarioId,
	            String acao,
	            String entidade,
	            int entidadeId,
	            String antes,
	            String depois
	    ) {

	        String sql = """
	            INSERT INTO auditoria
	            (usuario_id, acao, entidade, entidade_id, dados_antes, dados_depois)
	            VALUES (?, ?, ?, ?, ?, ?)
	        """;

	        try (PreparedStatement ps = conn.prepareStatement(sql)) {

	            ps.setInt(1, usuarioId);
	            ps.setString(2, acao);
	            ps.setString(3, entidade);
	            ps.setInt(4, entidadeId);
	            ps.setString(5, antes);
	            ps.setString(6, depois);

	            ps.executeUpdate();

	        } catch (Exception e) {
	            throw new RuntimeException("Erro ao registrar auditoria", e);
	        }
	    }
}
