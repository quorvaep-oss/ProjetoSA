package model;

public class Usuario {

	  private int id;
	  private String nome;
	  private String email;
	  private String senha;
	  private Role role;
	  private boolean ativo;
	  
	  public Usuario(String nome, String email, String senha, Role role) {
		    this.nome = nome;
		    this.email = email;
		    this.senha = senha;
		    this.role = role;
		    this.ativo = true;
		}
	  
	  
	  public Usuario(int id, String nome, String email, Role role, boolean ativo) {
	        this.id = id;
	        this.nome = nome;
	        this.email = email;
	        this.role = role;
	        this.ativo = ativo;
	    }

	  public int getId() {
		  return id;
	  }

	  public void setId(int id) {
		  this.id = id;
	  }

	  public String getNome() {
		  return nome;
	  }

	  public void setNome(String nome) {
		  this.nome = nome;
	  }

	  public String getEmail() {
		  return email;
	  }

	  public void setEmail(String email) {
		  this.email = email;
	  }

	  public String getSenha() {
		  return senha;
	  }

	  public void setSenha(String senha) {
		  this.senha = senha;
	  }

	  public Role getRole() {
		  return role;
	  }

	  public void setRole(Role role) {
		  this.role = role;
	  }

	  public boolean isAtivo() {
		  return ativo;
	  }

	  public void setAtivo(boolean ativo) {
		  this.ativo = ativo;
	  }
}
