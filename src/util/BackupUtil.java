package util;

import database.JDBConnection;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;

public class BackupUtil {
	
	public static void gerarBackup(String caminhoArquivo) {

        try (
            Connection conn = JDBConnection.getConnection();
            FileWriter writer = new FileWriter(caminhoArquivo)
        ) {

            backupTabela(conn, writer, "usuario");
            backupTabela(conn, writer, "maquina");
            backupTabela(conn, writer, "ordem_servico");
            backupTabela(conn, writer, "historico_os");

        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar backup", e);
        }
    }

    private static void backupTabela(
            Connection conn,
            FileWriter writer,
            String tabela
    ) throws Exception {

        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM " + tabela);

        ResultSetMetaData meta = rs.getMetaData();
        int colunas = meta.getColumnCount();

        while (rs.next()) {
            StringBuilder sql = new StringBuilder();
            sql.append("INSERT INTO ").append(tabela).append(" VALUES (");

            for (int i = 1; i <= colunas; i++) {
                Object valor = rs.getObject(i);
                if (valor == null) {
                    sql.append("NULL");
                } else {
                    sql.append("'").append(valor.toString()).append("'");
                }
                if (i < colunas) sql.append(", ");
            }

            sql.append(");\n");
            writer.write(sql.toString());
        }
    }
    
    public static void backupBanco(String caminhoArquivo) {

    	String comando =
    	        "\"C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysqldump.exe\" " +
    	        "-u root -p admin12345 wegsa > \"" + "C:/Users/USUARIO/Desktop/backup_wegsa.sql" + "\"";

    	    try {
    	        Process process = new ProcessBuilder(
    	            "cmd.exe", "/c", comando
    	        ).start();

    	        int exitCode = process.waitFor();

    	        if (exitCode == 0) {
    	            System.out.println("Backup realizado com sucesso.");
    	        } else {
    	            System.out.println("Erro ao realizar backup.");
    	        }

    	    } catch (Exception e) {
    	        throw new RuntimeException("Falha no backup", e);
    	    }
    }
}
