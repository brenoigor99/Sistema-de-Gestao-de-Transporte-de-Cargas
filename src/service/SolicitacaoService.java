package service;

import java.util.List;

import database.ConexaoSQLite;
import exception.RegraNegocioException;
import factory.PrecificacaoFactory;
import interfaces.EstrategiaPrecificacao;
import model.Cotacao;
import model.EmpresaContratante;
import model.SolicitacaoTransporte;
import repository.CotacaoRepository;
import repository.EmpresaRepository;
import repository.SolicitacaoRepository;

/** UC01 - Solicitar transporte (inclui UC14 validar dados, UC35 persistir e UC02 cotar). */
public class SolicitacaoService {

    private final EmpresaRepository empresaRepository;
    private final SolicitacaoRepository solicitacaoRepository;
    private final CotacaoRepository cotacaoRepository;

    public SolicitacaoService(EmpresaRepository empresaRepository, SolicitacaoRepository solicitacaoRepository,
                              CotacaoRepository cotacaoRepository) {
        this.empresaRepository = empresaRepository;
        this.solicitacaoRepository = solicitacaoRepository;
        this.cotacaoRepository = cotacaoRepository;
    }

    public List<EmpresaContratante> listarEmpresas() {
        return empresaRepository.listarTodas();
    }

    /** Valida os dados e grava a solicitação. */
    public SolicitacaoTransporte registrar(SolicitacaoTransporte solicitacao) {
        if (!solicitacao.validarDados()) {
            throw new RegraNegocioException("Dados inválidos:\n - "
                    + String.join("\n - ", solicitacao.getErrosValidacao()));
        }
        solicitacaoRepository.salvar(solicitacao);
        return solicitacao;
    }

    public List<EstrategiaPrecificacao> listarEstrategias() {
        return PrecificacaoFactory.criarTodas();
    }

    /** Gera a cotação com a estratégia escolhida e grava cotação e novo status da solicitação. */
    public Cotacao cotar(SolicitacaoTransporte solicitacao, EstrategiaPrecificacao estrategia, double distanciaKm) {
        Cotacao cotacao = solicitacao.gerarCotacao(estrategia, distanciaKm);
        return ConexaoSQLite.emTransacao(() -> {
            cotacaoRepository.salvar(cotacao);
            solicitacaoRepository.atualizarStatus(solicitacao);
            return cotacao;
        });
    }
}
