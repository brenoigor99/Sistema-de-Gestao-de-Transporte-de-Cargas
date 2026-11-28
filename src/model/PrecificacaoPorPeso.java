package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

import interfaces.EstrategiaPrecificacao;

/** Frete = peso cobrado (respeitando o peso mínimo) x valor por kg. */
public class PrecificacaoPorPeso implements EstrategiaPrecificacao {

    private final BigDecimal valorPorKg;
    private final double pesoMinimoKg;

    public PrecificacaoPorPeso(BigDecimal valorPorKg, double pesoMinimoKg) {
        this.valorPorKg = valorPorKg;
        this.pesoMinimoKg = pesoMinimoKg;
    }

    @Override
    public BigDecimal calcular(SolicitacaoTransporte solicitacao, double distanciaKm) {
        double pesoCobrado = Math.max(solicitacao.calcularPesoTotal(), pesoMinimoKg);
        return valorPorKg.multiply(BigDecimal.valueOf(pesoCobrado)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNome() {
        return "Por peso";
    }

    @Override
    public String getCodigo() {
        return "PESO";
    }
}
