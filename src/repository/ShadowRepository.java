package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;

import model.OrdemServico;
import model.Usuario;
import util.DatabaseStatus;

public class ShadowRepository {
	private Connection shadowConn;

    public ShadowRepository(Connection shadowConn) {
        this.shadowConn = shadowConn;
    }

    public void registrar(
            String entidade,
            String dados,
            String operacao
    ) {

        String sql = """
            INSERT INTO sync_log
            (entidade, dados, operacao)
            VALUES (?, ?, ?)
        """;

        try (PreparedStatement ps = shadowConn.prepareStatement(sql)) {
            ps.setString(1, entidade);
            ps.setString(2, dados);
            ps.setString(3, operacao);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gravar no shadow DB", e);
        }
    }
    
  
}
