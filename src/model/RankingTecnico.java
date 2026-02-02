package model;

public class RankingTecnico {
	
    private int idTecnico;
    private int totalOS;

    public RankingTecnico(int idTecnico, int totalOS) {
        this.idTecnico = idTecnico;
        this.totalOS = totalOS;
    }

    public int getIdTecnico() {
        return idTecnico;
    }

    public int getTotalOS() {
        return totalOS;
    }
}
