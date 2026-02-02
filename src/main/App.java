package main;

import model.Usuario;
import view.LoginView;
import view.MenuPrincipal;

public class App {

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println("   SISTEMA WEG - ORDENS DE SERVIÇO ");
        System.out.println("==================================");

        Usuario usuario = LoginView.executar();

        if (usuario == null) {
            System.out.println("Encerrando sistema.");
            return;
        }

        MenuPrincipal.abrir(usuario);

        System.out.println("Sistema finalizado.");
    }
}
