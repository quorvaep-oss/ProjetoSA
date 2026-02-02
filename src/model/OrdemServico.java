package model;

import java.time.LocalDateTime;

public class OrdemServico {

    private int id;
    private String descricao;
    private TipoOS tipo;
    private StatusOS status;
    private int idMaquina;
    private int idTecnico;
    private LocalDateTime dataAbertura;
    private LocalDateTime dataFechamento;
    private double custo;

    public OrdemServico(String descricao, TipoOS tipo,
                        int idMaquina, int idTecnico) {
        this.descricao = descricao;
        this.tipo = tipo;
        this.status = StatusOS.ABERTA;
        this.idMaquina = idMaquina;
        this.idTecnico = idTecnico;
        this.custo = 0;
    }


	public LocalDateTime getDataAbertura() {
		return dataAbertura;
	}


	public void setDataAbertura(LocalDateTime dataAbertura) {
		this.dataAbertura = dataAbertura;
	}


	public LocalDateTime getDataFechamento() {
		return dataFechamento;
	}


	public void setDataFechamento(LocalDateTime dataFechamento) {
		this.dataFechamento = dataFechamento;
	}


	public void setId(int id) {
		this.id = id;
	}


	public void setStatus(StatusOS status) {
		this.status = status;
	}

	public void setCusto(double custo) {
		this.custo = custo;
	}

	public int getId() { return id; }
    public String getDescricao() { return descricao; }
    public TipoOS getTipo() { return tipo; }
    public StatusOS getStatus() { return status; }
    public int getIdMaquina() { return idMaquina; }
    public int getIdTecnico() { return idTecnico; }
    public double getCusto() { return custo; }
}
