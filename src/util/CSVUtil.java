package util;

import model.RankingTecnico;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CSVUtil {
	
	public static void exportarRankingTecnicos(
            List<RankingTecnico> ranking,
            String caminhoArquivo
    ) {

        try (FileWriter writer = new FileWriter(caminhoArquivo)) {

            writer.write("posicao,id_tecnico,total_os_fechadas\n");

            int posicao = 1;
            for (RankingTecnico r : ranking) {
                writer.write(
                        posicao++ + "," +
                        r.getIdTecnico() + "," +
                        r.getTotalOS() + "\n"
                );
            }

        } catch (IOException e) {
            throw new RuntimeException("Erro ao exportar CSV", e);
        }
    }
	
}
