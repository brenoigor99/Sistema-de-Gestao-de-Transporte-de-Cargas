package model;

public class Van extends Veiculo {

    private final boolean possuiRefrigeracao;

    public Van(int id, String placa, String modelo, double capacidadeKg, double capacidadeM3,
               StatusVeiculo status, boolean possuiRefrigeracao) {
        super(id, placa, modelo, capacidadeKg, capacidadeM3, status);
        this.possuiRefrigeracao = possuiRefrigeracao;
    }

    @Override
    public String getTipo() { return "VAN"; }

    @Override
    public CategoriaCnh getCategoriaCnhExigida() { return CategoriaCnh.B; }

    @Override
    public String getCaracteristica() { return possuiRefrigeracao ? "REFRIGERADA" : "SECA"; }

    @Override
    protected boolean suportaRefrigeracao() { return possuiRefrigeracao; }
}
