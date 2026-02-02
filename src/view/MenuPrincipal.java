package view;

import model.Role;
import model.Usuario;

public class MenuPrincipal {
	
	public static void abrir(Usuario usuario) {

        switch (usuario.getRole()) {
            case TECNICO -> MenuTecnico.exibir(usuario);
            case SUPERVISOR -> MenuSupervisor.exibir(usuario);
            case GERENTE -> MenuGerente.exibir(usuario);
        }
    }
	
}
