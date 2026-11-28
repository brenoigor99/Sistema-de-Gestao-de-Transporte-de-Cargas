package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

import interfaces.EstrategiaPrecificacao;

/** Frete = taxa fixa + (distância x valor por km). */
public class PrecificacaoPorDistancia implements EstrategiaPrecificacao {

    private final BigDecimal valorPorKm;
    private final BigDecimal taxaFixa;

    public PrecificacaoPorDistancia(BigDecimal valorPorKm, BigDecimal taxaFixa) {
        this.valorPorKm = valorPorKm;
        this.taxaFixa = taxaFixa;
    }

    @Override
    public BigDecimal calcular(SolicitacaoTransporte solicitacao, double distanciaKm) {
        return taxaFixa.add(valorPorKm.multiply(BigDecimal.valueOf(distanciaKm)))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNome() {
        return "Por distância";
    }

    @Override
    public String getCodigo() {
        return "DISTANCIA";
    }
}
