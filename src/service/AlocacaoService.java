package service;

import java.util.List;

import database.ConexaoSQLite;
import model.Alocacao;
import model.Motorista;
import model.OrdemTransporte;
import model.Veiculo;
import repository.MotoristaRepository;
import repository.OrdemTransporteRepository;
import repository.VeiculoRepository;

/** UC05 - Alocar recursos para transporte (verifica veículo e motorista e grava a alocação). */
public class AlocacaoService {

    private final OrdemTransporteRepository ordemRepository;
    private final VeiculoRepository veiculoRepository;
    private final MotoristaRepository motoristaRepository;

    public AlocacaoService(OrdemTransporteRepository ordemRepository, VeiculoRepository veiculoRepository,
                           MotoristaRepository motoristaRepository) {
        this.ordemRepository = ordemRepository;
        this.veiculoRepository = veiculoRepository;
        this.motoristaRepository = motoristaRepository;
    }

    public List<OrdemTransporte> listarOrdensPlanejadas() {
        return ordemRepository.listarPlanejadas();
    }

    public List<Veiculo> listarVeiculos() {
        return veiculoRepository.listarTodos();
    }

    public List<Motorista> listarMotoristas() {
        return motoristaRepository.listarTodos();
    }

    /** As regras de compatibilidade ficam no modelo; aqui só orquestramos e gravamos. */
    public Alocacao alocar(OrdemTransporte ordem, Veiculo veiculo, Motorista motorista) {
        return ConexaoSQLite.emTransacao(() -> {
            Alocacao alocacao = new Alocacao(veiculo, motorista);
            ordem.alocarRecursos(alocacao);
            ordemRepository.atualizar(ordem);
            veiculoRepository.atualizarStatus(veiculo);
            motoristaRepository.atualizarDisponibilidade(motorista);
            return alocacao;
        });
    }
}
