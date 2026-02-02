package repository;

import model.ManutencaoPreventiva;
import model.StatusManutencao;

import java.util.ArrayList;
import java.util.List;

public class ManutencaoPreventivaRepository {
	
	private static List<ManutencaoPreventiva> lista = new ArrayList<>();
    private static int contador = 1;

    public void salvar(ManutencaoPreventiva m) {
        lista.add(m);
    }

    public List<ManutencaoPreventiva> listarTodas() {
        return lista;
    }

    public ManutencaoPreventiva buscarPorId(int id) {
        for (ManutencaoPreventiva m : lista) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    public void atualizarStatus(int id, StatusManutencao status) {
        ManutencaoPreventiva m = buscarPorId(id);
        if (m != null) {
            m.setStatus(status);
        }
    }

    public int proximoId() {
        return contador++;
    }
}
