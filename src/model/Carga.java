package model;

public class Carga {

    private final String descricao;
    private final TipoCarga tipo;
    private final double pesoKg;
    private final double volumeM3;

    public Carga(String descricao, TipoCarga tipo, double pesoKg, double volumeM3) {
        this.descricao = descricao;
        this.tipo = tipo;
        this.pesoKg = pesoKg;
        this.volumeM3 = volumeM3;
    }

    public String getDescricao() { return descricao; }
    public TipoCarga getTipo() { return tipo; }
    public double getPesoKg() { return pesoKg; }
    public double getVolumeM3() { return volumeM3; }
}
