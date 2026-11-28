package factory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import interfaces.EstrategiaPrecificacao;
import model.PrecificacaoPorDistancia;
import model.PrecificacaoPorPeso;
import model.PrecificacaoPorVolume;

/** Centraliza a criação das estratégias de precificação (com as tarifas padrão da transportadora). */
public final class PrecificacaoFactory {

    public static final String PESO = "PESO";
    public static final String DISTANCIA = "DISTANCIA";
    public static final String VOLUME = "VOLUME";

    private PrecificacaoFactory() {
    }

    public static EstrategiaPrecificacao criar(String codigo) {
        switch (codigo.toUpperCase()) {
            case PESO:
                return new PrecificacaoPorPeso(new BigDecimal("0.45"), 100.0);
            case DISTANCIA:
                return new PrecificacaoPorDistancia(new BigDecimal("4.80"), new BigDecimal("150.00"));
            case VOLUME:
                return new PrecificacaoPorVolume(new BigDecimal("180.00"));
            default:
                throw new IllegalArgumentException("Estratégia de precificação desconhecida: " + codigo);
        }
    }

    public static List<EstrategiaPrecificacao> criarTodas() {
        List<EstrategiaPrecificacao> todas = new ArrayList<>();
        todas.add(criar(PESO));
        todas.add(criar(DISTANCIA));
        todas.add(criar(VOLUME));
        return todas;
    }
}
