package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import exception.RegraNegocioException;
import interfaces.EstrategiaPrecificacao;

public final class Cotacao {

    private static final int DIAS_VALIDADE = 7;
    private static final double KM_POR_DIA = 500.0;

    private int id;
    private final SolicitacaoTransporte solicitacao;
    private EstrategiaPrecificacao estrategia;
    private final LocalDateTime dataCotacao;
    private final LocalDate validade;
    private final double distanciaKm;
    private final int prazoEstimadoDias;
    private BigDecimal valorFrete;
    private StatusCotacao status;

    /** Nova cotação: calcula o valor com a estratégia informada e vale por 7 dias. */
    public Cotacao(SolicitacaoTransporte solicitacao, EstrategiaPrecificacao estrategia, double distanciaKm) {
        if (distanciaKm <= 0) {
            throw new RegraNegocioException("Distância deve ser maior que zero.");
        }
        this.id = 0;
        this.solicitacao = solicitacao;
        this.dataCotacao = LocalDateTime.now().withNano(0);
        this.validade = LocalDate.now().plusDays(DIAS_VALIDADE);
        this.distanciaKm = distanciaKm;
        this.prazoEstimadoDias = Math.max(1, (int) Math.ceil(distanciaKm / KM_POR_DIA));
        this.status = StatusCotacao.PENDENTE;
        definirEstrategia(estrategia);
    }

    /** Cotação reconstruída a partir do banco. */
    public Cotacao(int id, SolicitacaoTransporte solicitacao, EstrategiaPrecificacao estrategia,
                   LocalDateTime dataCotacao, LocalDate validade, double distanciaKm,
                   int prazoEstimadoDias, BigDecimal valorFrete, StatusCotacao status) {
        this.id = id;
        this.solicitacao = solicitacao;
        this.estrategia = estrategia;
        this.dataCotacao = dataCotacao;
        this.validade = validade;
        this.distanciaKm = distanciaKm;
        this.prazoEstimadoDias = prazoEstimadoDias;
        this.valorFrete = valorFrete;
        this.status = status;
    }

    public void definirEstrategia(EstrategiaPrecificacao estrategia) {
        this.estrategia = estrategia;
        calcularValor();
    }

    public BigDecimal calcularValor() {
        this.valorFrete = estrategia.calcular(solicitacao, distanciaKm);
        return valorFrete;
    }

    public boolean estaValida() {
        return status == StatusCotacao.PENDENTE && !validade.isBefore(LocalDate.now());
    }

    public void aceitar() {
        if (!estaValida()) {
            throw new RegraNegocioException("Cotação #" + id + " expirada ou já aceita.");
        }
        this.status = StatusCotacao.ACEITA;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public SolicitacaoTransporte getSolicitacao() { return solicitacao; }
    public EstrategiaPrecificacao getEstrategia() { return estrategia; }
    public LocalDateTime getDataCotacao() { return dataCotacao; }
    public LocalDate getValidade() { return validade; }
    public double getDistanciaKm() { return distanciaKm; }
    public int getPrazoEstimadoDias() { return prazoEstimadoDias; }
    public BigDecimal getValorFrete() { return valorFrete; }
    public StatusCotacao getStatus() { return status; }
}
