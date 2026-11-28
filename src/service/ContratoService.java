package service;

import java.util.ArrayList;
import java.util.List;

import database.ConexaoSQLite;
import model.Contrato;
import model.Cotacao;
import repository.ContratoRepository;
import repository.CotacaoRepository;
import repository.SolicitacaoRepository;

/** UC03 - Confirmar contratação (estende UC01: ocorre quando a empresa aceita a cotação). */
public class ContratoService {

    private final CotacaoRepository cotacaoRepository;
    private final ContratoRepository contratoRepository;
    private final SolicitacaoRepository solicitacaoRepository;

    public ContratoService(CotacaoRepository cotacaoRepository, ContratoRepository contratoRepository,
                           SolicitacaoRepository solicitacaoRepository) {
        this.cotacaoRepository = cotacaoRepository;
        this.contratoRepository = contratoRepository;
        this.solicitacaoRepository = solicitacaoRepository;
    }

    /** Cotações pendentes que ainda estão dentro da validade. */
    public List<Cotacao> listarCotacoesAceitaveis() {
        List<Cotacao> aceitaveis = new ArrayList<>();
        for (Cotacao c : cotacaoRepository.listarPendentes()) {
            if (c.estaValida()) {
                aceitaveis.add(c);
            }
        }
        return aceitaveis;
    }

    /** Aceita a cotação, cria o contrato ativo e marca a solicitação como contratada. */
    public Contrato confirmarContratacao(Cotacao cotacao) {
        return ConexaoSQLite.emTransacao(() -> {
            cotacao.aceitar();
            cotacaoRepository.atualizarStatus(cotacao);

            Contrato contrato = new Contrato(cotacao);
            contrato.confirmar();
            contratoRepository.salvar(contrato);

            cotacao.getSolicitacao().marcarComoContratada();
            solicitacaoRepository.atualizarStatus(cotacao.getSolicitacao());
            return contrato;
        });
    }
}
