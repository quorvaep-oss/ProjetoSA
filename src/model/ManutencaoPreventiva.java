package model;

import java.time.LocalDate;

public class ManutencaoPreventiva {
	private int id;
    private String maquina;
    private LocalDate dataAgendada;
    private String descricao;
    private double custoEstimado;
    private StatusManutencao status;

    public ManutencaoPreventiva(int id, String maquina, LocalDate dataAgendada,
                                String descricao, double custoEstimado) {
        this.id = id;
        this.maquina = maquina;
        this.dataAgendada = dataAgendada;
        this.descricao = descricao;
        this.custoEstimado = custoEstimado;
        this.status = StatusManutencao.AGENDADA;
    }

    public int getId() { return id; }
    public String getMaquina() { return maquina; }
    public LocalDate getDataAgendada() { return dataAgendada; }
    public String getDescricao() { return descricao; }
    public double getCustoEstimado() { return custoEstimado; }
    public StatusManutencao getStatus() { return status; }

    public void setStatus(StatusManutencao status) {
        this.status = status;
    }
}
