package service;

import java.util.List;

import database.ConexaoSQLite;
import model.Contrato;
import model.OrdemTransporte;
import repository.ContratoRepository;
import repository.OrdemTransporteRepository;

/** UC04 - Planejar operação de transporte (inclui o cálculo de rota e previsão de chegada). */
public class OrdemTransporteService {

    private final ContratoRepository contratoRepository;
    private final OrdemTransporteRepository ordemRepository;

    public OrdemTransporteService(ContratoRepository contratoRepository, OrdemTransporteRepository ordemRepository) {
        this.contratoRepository = contratoRepository;
        this.ordemRepository = ordemRepository;
    }

    public List<Contrato> listarContratosAtivos() {
        return contratoRepository.listarAtivos();
    }

    /** Gera e planeja a ordem de transporte do contrato e grava ordem e novo status do contrato. */
    public OrdemTransporte planejar(Contrato contrato) {
        OrdemTransporte ordem = contrato.gerarOrdemTransporte();
        return ConexaoSQLite.emTransacao(() -> {
            ordemRepository.salvar(ordem);
            contratoRepository.atualizarStatus(contrato);
            return ordem;
        });
    }
}
