package repository;

import database.JDBConnection;
import model.StatusOS;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class HistoricoOSRepository {
	
	public static void registrar(
            int idOS,
            StatusOS statusAnterior,
            StatusOS statusNovo,
            int idUsuario
    ) {

        String sql = """
            INSERT INTO os_historico
            (id_os, status_anterior, status_novo, data_alteracao, id_usuario)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, idOS);
            ps.setString(2, statusAnterior.name());
            ps.setString(3, statusNovo.name());
            ps.setTimestamp(4, java.sql.Timestamp.valueOf(LocalDateTime.now()));
            ps.setInt(5, idUsuario);

            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Erro ao registrar histórico: " + e.getMessage());
        }
    }

    public static List<String> listarPorOS(int idOS) {

        List<String> historico = new ArrayList<>();

        String sql = """
            SELECT status_anterior, status_novo, data_alteracao
            FROM os_historico
            WHERE id_os = ?
            ORDER BY data_alteracao
        """;

        try (
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, idOS);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                historico.add(
                        rs.getString("status_anterior") + " -> " +
                        rs.getString("status_novo") +
                        " | " + rs.getTimestamp("data_alteracao")
                );
            }

        } catch (Exception e) {
            System.out.println("Erro ao buscar histórico: " + e.getMessage());
        }

        return historico;
    }
	
}
