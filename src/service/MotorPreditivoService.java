package service;

import exception.PermissaoNegadaException;
import model.Role;
import model.Usuario;
import repository.PredicaoRepository;

import java.util.List;


public class MotorPreditivoService {
	
    private PredicaoRepository repo = new PredicaoRepository();

    public void analisar(Usuario usuario) throws PermissaoNegadaException {

        if (usuario.getRole() != Role.GERENTE &&
            usuario.getRole() != Role.SUPERVISOR) {
            throw new PermissaoNegadaException();
        }

        List<Integer> criticas = repo.maquinasCriticas();

        System.out.println("\n=== MOTOR DE RECOMENDAÇÃO PREDITIVA ===");

        if (criticas.isEmpty()) {
            System.out.println("Nenhuma máquina crítica identificada.");
            return;
        }

        for (Integer id : criticas) {
            System.out.println("⚠ Máquina ID " + id +
                    " apresenta alto risco de falha.");
            System.out.println("➡ Recomendação: abrir manutenção preventiva.\n");
        }
    }
}
