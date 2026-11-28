package model;

public class Carreta extends Veiculo {

    private final String tipoImplemento; // ex.: SIDER, REFRIGERADO

    public Carreta(int id, String placa, String modelo, double capacidadeKg, double capacidadeM3,
                   StatusVeiculo status, String tipoImplemento) {
        super(id, placa, modelo, capacidadeKg, capacidadeM3, status);
        this.tipoImplemento = tipoImplemento;
    }

    @Override
    public String getTipo() { return "CARRETA"; }

    @Override
    public CategoriaCnh getCategoriaCnhExigida() { return CategoriaCnh.E; }

    @Override
    public String getCaracteristica() { return tipoImplemento; }

    @Override
    protected boolean suportaRefrigeracao() { return "REFRIGERADO".equalsIgnoreCase(tipoImplemento); }
}
