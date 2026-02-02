package repository;

import database.JDBConnection;
import model.*;

import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrdemServicoRepository {

	public void abrir(OrdemServico os) {

	    String sql = """
	        INSERT INTO ordem_servico
	        (descricao, tipo, status, id_maquina, id_tecnico, data_abertura)
	        VALUES (?, ?, ?, ?, ?, NOW())
	    """;

	    try (Connection conn = JDBConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setString(1, os.getDescricao());
	        ps.setString(2, os.getTipo().name());
	        ps.setString(3, os.getStatus().name());
	        ps.setInt(4, os.getIdMaquina());
	        ps.setInt(5, os.getIdTecnico());

	        ps.executeUpdate();

	    } catch (Exception e) {
	        throw new RuntimeException("Erro ao abrir OS", e);
	    }
	}

	public List<OrdemServico> listarTodas() {
	    List<OrdemServico> lista = new ArrayList<>();
	    String sql = "SELECT * FROM ordem_servico";

	    try (Connection conn = JDBConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {
	            lista.add(mapearOS(rs)); // Aqui garantimos todos os campos corretos
	        }

	    } catch (Exception e) {
	        throw new RuntimeException("Erro ao listar OS", e);
	    }

	    return lista;
	}

    public static boolean atualizarStatus(
            int idOS,
            int idTecnico,
            StatusOS novoStatus
    ) {

        String buscarStatus = "SELECT status FROM ordem_servico WHERE id = ? AND id_tecnico = ?";
        String atualizar = """
            UPDATE ordem_servico
            SET status = ?
            WHERE id = ?
              AND id_tecnico = ?
        """;

        try (Connection conn = JDBConnection.getConnection()) {

            // 1. Buscar status atual
            StatusOS statusAtual;

            try (PreparedStatement ps = conn.prepareStatement(buscarStatus)) {
                ps.setInt(1, idOS);
                ps.setInt(2, idTecnico);

                ResultSet rs = ps.executeQuery();
                if (!rs.next()) return false;

                statusAtual = StatusOS.valueOf(rs.getString("status"));
            }

            // 2. Atualizar status
            try (PreparedStatement ps = conn.prepareStatement(atualizar)) {
                ps.setString(1, novoStatus.name());
                ps.setInt(2, idOS);
                ps.setInt(3, idTecnico);

                if (ps.executeUpdate() == 0) return false;
            }

            // 3. Registrar histórico
            HistoricoOSRepository.registrar(
                    idOS,
                    statusAtual,
                    novoStatus,
                    idTecnico
            );

            return true;

        } catch (Exception e) {
            System.out.println("Erro ao atualizar status da OS: " + e.getMessage());
            return false;
        }
    }
    
    public List<OrdemServico> listarPorTecnico(int idTecnico) {

        String sql = """
            SELECT * FROM ordem_servico
            WHERE id_tecnico = ?
        """;

        List<OrdemServico> lista = new ArrayList<>();

        try (Connection conn = JDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idTecnico);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(mapearOS(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar OS do técnico", e);
        }

        return lista;
    }

    public List<OrdemServico> listarTodas1() {

        String sql = "SELECT * FROM ordem_servico";
        List<OrdemServico> lista = new ArrayList<>();

        try (Connection conn = JDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearOS(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar OS", e);
        }

        return lista;
    }

    /* método auxiliar */
    private OrdemServico mapearOS(ResultSet rs) throws SQLException {
        OrdemServico os = new OrdemServico(
            rs.getString("descricao"),
            TipoOS.valueOf(rs.getString("tipo")),   // Tem que existir CORRETIVA, PREVENTIVA, PREDITIVA
            rs.getInt("id_maquina"),
            rs.getInt("id_tecnico")
        );

        os.setId(rs.getInt("id"));
        os.setStatus(StatusOS.valueOf(rs.getString("status"))); // Tem que existir ABERTA, FECHADA, EM_ANDAMENTO
        os.setCusto(rs.getDouble("custo"));

        Timestamp abertura = rs.getTimestamp("data_abertura");
        if (abertura != null) os.setDataAbertura(abertura.toLocalDateTime());

        Timestamp fechamento = rs.getTimestamp("data_fechamento");
        if (fechamento != null) os.setDataFechamento(fechamento.toLocalDateTime());

        return os;
    }

    
    
    public static List<OrdemServico> buscarPorTecnico(int idTecnico) {

        List<OrdemServico> lista = new ArrayList<>();

        String sql = """
            SELECT id, descricao, tipo, status, id_maquina, id_tecnico, custo
            FROM ordem_servico
            WHERE id_tecnico = ?
        """;

        try (
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, idTecnico);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                OrdemServico os = new OrdemServico(
                        rs.getString("descricao"),
                        TipoOS.valueOf(rs.getString("tipo")),
                        rs.getInt("id_maquina"),
                        rs.getInt("id_tecnico")
                );

                os.setId(rs.getInt("id"));
                os.setStatus(StatusOS.valueOf(rs.getString("status")));
                os.setCusto(rs.getDouble("custo"));

                lista.add(os);
            }

        } catch (Exception e) {
            System.out.println("Erro ao buscar OS do técnico: " + e.getMessage());
        }

        return lista;
    }
    
    public Map<TipoOS, Double> relatorioCustoPorTipo() {

        String sql = """
            SELECT tipo, SUM(custo) AS total_custo
            FROM ordem_servico
            WHERE status = 'FECHADA'
            GROUP BY tipo
        """;

        Map<TipoOS, Double> relatorio = new HashMap<>();

        try (
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                TipoOS tipo = TipoOS.valueOf(rs.getString("tipo"));
                double total = rs.getDouble("total_custo");
                relatorio.put(tipo, total);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar relatório de custos", e);
        }

        return relatorio;
    }
    
    public Map<Integer, Integer> maquinasCriticas() {

        String sql = """
            SELECT id_maquina, COUNT(*) AS qtd_os
            FROM ordem_servico
            WHERE tipo = 'CORRETIVA'
              AND status = 'FECHADA'
            GROUP BY id_maquina
            HAVING COUNT(*) >= 3
        """;

        Map<Integer, Integer> resultado = new HashMap<>();

        try (
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                int idMaquina = rs.getInt("id_maquina");
                int qtd = rs.getInt("qtd_os");
                resultado.put(idMaquina, qtd);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao identificar máquinas críticas", e);
        }

        return resultado;
    }
    
    
    public boolean existeAlertaPreditivo(int idMaquina) {

        String sql = """
            SELECT COUNT(*) AS qtd
            FROM ordem_servico
            WHERE id_maquina = ?
              AND tipo = 'CORRETIVA'
              AND status = 'FECHADA'
        """;

        try (
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, idMaquina);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getInt("qtd") >= 3;
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao verificar alerta preditivo", e);
        }

        return false;
    }
    
    public List<RankingTecnico> rankingTecnicos() {

        String sql = """
            SELECT id_tecnico, COUNT(*) AS total_os
            FROM ordem_servico
            WHERE status = 'FECHADA'
            GROUP BY id_tecnico
            ORDER BY total_os DESC
        """;

        List<RankingTecnico> ranking = new ArrayList<>();

        try (
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                ranking.add(new RankingTecnico(
                        rs.getInt("id_tecnico"),
                        rs.getInt("total_os")
                ));
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar ranking de técnicos", e);
        }

        return ranking;
    }

    public double custoTotal() {

        String sql = """
            SELECT SUM(custo) AS total
            FROM ordem_servico
            WHERE status = 'FECHADA'
        """;

        try (
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao calcular custo total", e);
        }

        return 0.0;
    }
    
    public double custoMedioPorOS() {

        String sql = """
            SELECT AVG(custo) AS media
            FROM ordem_servico
            WHERE status = 'FECHADA'
        """;

        try (
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            if (rs.next()) {
                return rs.getDouble("media");
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao calcular custo médio", e);
        }

        return 0.0;
    }
    
    public Map<TipoOS, Double> custoPorTipo() {

        String sql = """
            SELECT tipo, SUM(custo) AS total
            FROM ordem_servico
            WHERE status = 'FECHADA'
            GROUP BY tipo
        """;

        Map<TipoOS, Double> resultado = new HashMap<>();

        try (
            Connection conn = JDBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                resultado.put(
                    TipoOS.valueOf(rs.getString("tipo")),
                    rs.getDouble("total")
                );
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao calcular custo por tipo", e);
        }

        return resultado;
    }


    public static boolean fecharOS(
            int idOS,
            int idTecnico,
            double custoFinal,
            int usuarioId
    ) {

        String buscar = """
            SELECT status, custo
            FROM ordem_servico
            WHERE id = ? AND id_tecnico = ?
        """;

        String atualizar = """
            UPDATE ordem_servico
            SET status = 'FECHADA',
                custo = ?,
                data_fechamento = NOW()
            WHERE id = ? AND id_tecnico = ?
        """;

        try (Connection conn = JDBConnection.getConnection()) {

            conn.setAutoCommit(false); // 🔥 INÍCIO DA TRANSAÇÃO

            StatusOS statusAntes;
            double custoAntes;

            // 1️⃣ Buscar estado atual
            try (PreparedStatement ps = conn.prepareStatement(buscar)) {
                ps.setInt(1, idOS);
                ps.setInt(2, idTecnico);

                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    return false;
                }

                statusAntes = StatusOS.valueOf(rs.getString("status"));
                custoAntes = rs.getDouble("custo");
            }

            // 2️⃣ Atualizar OS
            try (PreparedStatement ps = conn.prepareStatement(atualizar)) {
                ps.setDouble(1, custoFinal);
                ps.setInt(2, idOS);
                ps.setInt(3, idTecnico);

                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            // 3️⃣ Auditoria
            AuditoriaRepository.registrar(
                    conn,
                    usuarioId,
                    "FECHAMENTO_OS",
                    "ORDEM_SERVICO",
                    idOS,
                    "Status=" + statusAntes + ", Custo=" + custoAntes,
                    "Status=FECHADA, Custo=" + custoFinal
            );

            conn.commit(); // ✅ TUDO CERTO
            return true;

        } catch (Exception e) {
            System.out.println("Erro crítico. Rollback executado.");
            return false;
        }
    }

}
