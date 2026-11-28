package factory;

import model.Caminhao;
import model.Carreta;
import model.StatusVeiculo;
import model.Van;
import model.Veiculo;

/** Centraliza a criação de veículos a partir do código do tipo (CAMINHAO, CARRETA ou VAN). */
public final class VeiculoFactory {

    private VeiculoFactory() {
    }

    /**
     * @param caracteristica tipo de carroceria (CAMINHAO), tipo de implemento (CARRETA)
     *                       ou "REFRIGERADA"/"SECA" (VAN)
     */
    public static Veiculo criar(String tipo, int id, String placa, String modelo, double capacidadeKg,
                                double capacidadeM3, StatusVeiculo status, String caracteristica) {
        switch (tipo.toUpperCase()) {
            case "CAMINHAO":
                return new Caminhao(id, placa, modelo, capacidadeKg, capacidadeM3, status, caracteristica);
            case "CARRETA":
                return new Carreta(id, placa, modelo, capacidadeKg, capacidadeM3, status, caracteristica);
            case "VAN":
                return new Van(id, placa, modelo, capacidadeKg, capacidadeM3, status,
                        "REFRIGERADA".equalsIgnoreCase(caracteristica));
            default:
                throw new IllegalArgumentException("Tipo de veículo desconhecido: " + tipo);
        }
    }
}
