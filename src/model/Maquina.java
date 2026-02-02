package model;

import java.time.LocalDateTime;

public class Maquina {

    private int id;
    private String nome;
    private String setor;
    private StatusMaquina status;
    private LocalDateTime dataCadastro;

    public Maquina(int id, String nome, String setor,
                   StatusMaquina status, LocalDateTime dataCadastro) {
        this.id = id;
        this.nome = nome;
        this.setor = setor;
        this.status = status;
        this.dataCadastro = dataCadastro;
    }

    public Maquina(String nome, String setor, StatusMaquina status) {
        this.nome = nome;
        this.setor = setor;
        this.status = status;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getSetor() { return setor; }
    public StatusMaquina getStatus() { return status; }

    public void setStatus(StatusMaquina status) {
        this.status = status;
    }
}
