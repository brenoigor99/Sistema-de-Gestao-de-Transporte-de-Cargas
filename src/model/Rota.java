package model;

import java.time.LocalDateTime;

public class Rota {

    /** Velocidade média adotada para estimar o tempo de viagem. */
    public static final double VELOCIDADE_MEDIA_KMH = 60.0;

    private final String origem;
    private final String destino;
    private final double distanciaKm;
    private final double tempoEstimadoHoras;

    public Rota(String origem, String destino, double distanciaKm) {
        this(origem, destino, distanciaKm, distanciaKm / VELOCIDADE_MEDIA_KMH);
    }

    public Rota(String origem, String destino, double distanciaKm, double tempoEstimadoHoras) {
        this.origem = origem;
        this.destino = destino;
        this.distanciaKm = distanciaKm;
        this.tempoEstimadoHoras = tempoEstimadoHoras;
    }

    public LocalDateTime calcularPrevisaoChegada(LocalDateTime saida) {
        return saida.plusMinutes(Math.round(tempoEstimadoHoras * 60));
    }

    public String getOrigem() { return origem; }
    public String getDestino() { return destino; }
    public double getDistanciaKm() { return distanciaKm; }
    public double getTempoEstimadoHoras() { return tempoEstimadoHoras; }
}
