package model;

public class Caminhao extends Veiculo {

    private final String tipoCarroceria; // ex.: BAU, FRIGORIFICO

    public Caminhao(int id, String placa, String modelo, double capacidadeKg, double capacidadeM3,
                    StatusVeiculo status, String tipoCarroceria) {
        super(id, placa, modelo, capacidadeKg, capacidadeM3, status);
        this.tipoCarroceria = tipoCarroceria;
    }

    @Override
    public String getTipo() { return "CAMINHAO"; }

    @Override
    public CategoriaCnh getCategoriaCnhExigida() { return CategoriaCnh.C; }

    @Override
    public String getCaracteristica() { return tipoCarroceria; }

    @Override
    protected boolean suportaRefrigeracao() { return "FRIGORIFICO".equalsIgnoreCase(tipoCarroceria); }
}
