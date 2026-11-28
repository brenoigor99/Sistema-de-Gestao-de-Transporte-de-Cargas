package model;

import java.time.LocalDateTime;

import exception.RegraNegocioException;

/** Associação de um veículo e um motorista a uma ordem de transporte. */
public class Alocacao {

    private final Veiculo veiculo;
    private final Motorista motorista;
    private LocalDateTime dataAlocacao;
    private boolean ativa;

    public Alocacao(Veiculo veiculo, Motorista motorista) {
        this.veiculo = veiculo;
        this.motorista = motorista;
    }

    public boolean validar() {
        return veiculo.estaDisponivel() && motorista.estaDisponivel() && motorista.habilitadoPara(veiculo);
    }

    public void confirmar() {
        if (!validar()) {
            throw new RegraNegocioException("Alocação inválida: veículo ou motorista não atende aos requisitos.");
        }
        veiculo.alocar();
        motorista.ocupar();
        this.dataAlocacao = LocalDateTime.now().withNano(0);
        this.ativa = true;
    }

    public Veiculo getVeiculo() { return veiculo; }
    public Motorista getMotorista() { return motorista; }
    public LocalDateTime getDataAlocacao() { return dataAlocacao; }
    public boolean isAtiva() { return ativa; }
}
