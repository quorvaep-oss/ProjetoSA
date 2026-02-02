package repository;

import database.JDBConnection;
import exception.LoginInvalidoException;
import exception.UsuarioInativoException;
import model.Role;
import model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UsuarioRepository {
	
	public Usuario login(String email, String senha)
            throws LoginInvalidoException, UsuarioInativoException {

        String sql = """
            SELECT * FROM usuario
            WHERE TRIM(LOWER(email)) = LOWER(?)
              AND TRIM(senha) = ?
              AND ativo = TRUE
        """;

        try (Connection conn = JDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            ps.setString(2, senha.trim());  // <-- aqui sem hash

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {
                throw new LoginInvalidoException();
            }

            if (!rs.getBoolean("ativo")) {
                throw new UsuarioInativoException();
            }

            return new Usuario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("email"),
                Role.valueOf(rs.getString("role")),
                rs.getBoolean("ativo")
            );

        } catch (LoginInvalidoException | UsuarioInativoException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Erro no login", e);
        }
    }
	
	public void cadastrar(Usuario usuario) {

	    String sql = """
	        INSERT INTO usuario (nome, email, senha, role, ativo)
	        VALUES (?, ?, ?, ?, true)
	    """;

	    try (Connection conn = JDBConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql)) {

	        ps.setString(1, usuario.getNome());
	        ps.setString(2, usuario.getEmail());
	        ps.setString(3, usuario.getSenha()); // já vem com hash
	        ps.setString(4, usuario.getRole().name());

	        ps.executeUpdate();

	    } catch (Exception e) {
	        throw new RuntimeException("Erro ao cadastrar usuário", e);
	    }
	}
}
