package repository;

import database.JDBConnection;
import model.Maquina;
import model.StatusMaquina;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaquinaRepository {

    public void cadastrar(Maquina maquina) {

        String sql = """
            INSERT INTO maquina (nome, setor, status)
            VALUES (?, ?, ?)
        """;

        try (Connection conn = JDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maquina.getNome());
            ps.setString(2, maquina.getSetor());
            ps.setString(3, maquina.getStatus().name());

            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao cadastrar máquina", e);
        }
    }

    public List<Maquina> listarTodas() {

        String sql = "SELECT * FROM maquina";
        List<Maquina> lista = new ArrayList<>();

        try (Connection conn = JDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Maquina(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("setor"),
                    StatusMaquina.valueOf(rs.getString("status")),
                    rs.getTimestamp("data_cadastro").toLocalDateTime()
                ));
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar máquinas", e);
        }

        return lista;
    }

    public void atualizarStatus(int id, StatusMaquina status) {

        String sql = "UPDATE maquina SET status = ? WHERE id = ?";

        try (Connection conn = JDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setInt(2, id);

            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar status", e);
        }
    }
}
