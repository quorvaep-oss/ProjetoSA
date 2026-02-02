package util;

import database.JDBConnection;

import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.Statement;

public class RestoreUtil {
	public static void restaurarBackup(String caminhoArquivo) {

        try (
            Connection conn = JDBConnection.getConnection();
            BufferedReader reader = new BufferedReader(
                    new FileReader(caminhoArquivo)
            );
            Statement st = conn.createStatement()
        ) {

            String linha;
            while ((linha = reader.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    st.execute(linha);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao restaurar backup", e);
        }
    }
}
