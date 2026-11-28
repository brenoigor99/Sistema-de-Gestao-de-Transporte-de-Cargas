package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

import interfaces.EstrategiaPrecificacao;

/** Frete = volume total (m³) x valor por m³. */
public class PrecificacaoPorVolume implements EstrategiaPrecificacao {

    private final BigDecimal valorPorM3;

    public PrecificacaoPorVolume(BigDecimal valorPorM3) {
        this.valorPorM3 = valorPorM3;
    }

    @Override
    public BigDecimal calcular(SolicitacaoTransporte solicitacao, double distanciaKm) {
        return valorPorM3.multiply(BigDecimal.valueOf(solicitacao.calcularVolumeTotal()))
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNome() {
        return "Por volume";
    }

    @Override
    public String getCodigo() {
        return "VOLUME";
    }
}
