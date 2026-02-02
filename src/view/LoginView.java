package view;

import model.Usuario;
import repository.UsuarioRepository;
import exception.LoginInvalidoException;
import exception.UsuarioInativoException;
import java.util.Scanner;

public class LoginView {

    public static Usuario executar() {
        Scanner sc = new Scanner(System.in);
        UsuarioRepository repo = new UsuarioRepository();

        System.out.print("Email: ");
        String email = sc.nextLine().trim();

        System.out.print("Senha: ");
        String senha = sc.nextLine().trim();

        try {
            // Chama o repositório para verificar login
            Usuario user = repo.login(email, senha);

            // Nenhum usuário encontrado
            if (user == null) {
                throw new LoginInvalidoException();
            }

            // Usuário encontrado mas inativo
            if (!user.isAtivo()) {
                throw new UsuarioInativoException();
            }

            // Login bem-sucedido
            System.out.println("Login realizado com sucesso!");
            System.out.println("Bem-vindo, " + user.getNome());
            return user;

        } catch (LoginInvalidoException | UsuarioInativoException e) {
            System.out.println(e.getMessage());
            return null;
        } catch (Exception e) {
            // Qualquer outro erro
            System.out.println("Erro inesperado no login: " + e.getMessage());
            return null;
        }
    }
}
