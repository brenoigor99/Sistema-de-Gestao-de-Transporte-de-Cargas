package interfaces;

import java.math.BigDecimal;

import model.SolicitacaoTransporte;

/**
 * Contrato das formas de calcular o valor do frete.
 * Implementada por PrecificacaoPorPeso, PrecificacaoPorDistancia e PrecificacaoPorVolume.
 */
public interface EstrategiaPrecificacao {

    BigDecimal calcular(SolicitacaoTransporte solicitacao, double distanciaKm);

    String getNome();

    /** Código curto usado para gravar a estratégia no banco (PESO, DISTANCIA, VOLUME). */
    String getCodigo();
}
