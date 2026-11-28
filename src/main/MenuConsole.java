package main;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.ToIntFunction;

import exception.PersistenciaException;
import exception.RegraNegocioException;
import interfaces.EstrategiaPrecificacao;
import model.Alocacao;
import model.Carga;
import model.Contrato;
import model.Cotacao;
import model.EmpresaContratante;
import model.Motorista;
import model.OrdemTransporte;
import model.SolicitacaoTransporte;
import model.TipoCarga;
import model.Veiculo;
import service.AlocacaoService;
import service.ContratoService;
import service.OrdemTransporteService;
import service.SolicitacaoService;

/** Menu interativo no terminal para os casos de uso UC01, UC03, UC04 e UC05. */
public class MenuConsole {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final Scanner entrada = new Scanner(System.in);
    private final SolicitacaoService solicitacaoService;
    private final ContratoService contratoService;
    private final OrdemTransporteService ordemService;
    private final AlocacaoService alocacaoService;

    public MenuConsole(SolicitacaoService solicitacaoService, ContratoService contratoService,
                       OrdemTransporteService ordemService, AlocacaoService alocacaoService) {
        this.solicitacaoService = solicitacaoService;
        this.contratoService = contratoService;
        this.ordemService = ordemService;
        this.alocacaoService = alocacaoService;
    }

    public void executar() {
        System.out.println("=== Sistema de Gestão de Transporte de Cargas ===");
        try {
            int opcao;
            do {
                System.out.println("\n1 - Solicitar transporte e cotar (UC01)");
                System.out.println("2 - Confirmar contratação de uma cotação (UC03)");
                System.out.println("3 - Planejar operação de transporte (UC04)");
                System.out.println("4 - Alocar recursos para transporte (UC05)");
                System.out.println("0 - Sair");
                opcao = lerInt("Opção: ");
                try {
                    switch (opcao) {
                        case 1: solicitarTransporte(); break;
                        case 2: confirmarContratacao(); break;
                        case 3: planejarOperacao(); break;
                        case 4: alocarRecursos(); break;
                        case 0: break;
                        default: System.out.println("Opção inválida.");
                    }
                } catch (RegraNegocioException e) {
                    System.out.println("\nNão foi possível concluir: " + e.getMessage());
                } catch (PersistenciaException e) {
                    System.out.println("\nErro de banco de dados: " + e.getMessage());
                }
            } while (opcao != 0);
        } catch (NoSuchElementException fimDaEntrada) {
            System.out.println();
        }
        System.out.println("Até logo!");
    }

    // ------------------------------------------------------------------ UC01 (+ UC02)

    private void solicitarTransporte() {
        System.out.println("\n--- UC01 - Solicitar transporte ---");
        List<EmpresaContratante> empresas = solicitacaoService.listarEmpresas();
        empresas.forEach(e -> System.out.println("  " + e.exibirDados()));
        EmpresaContratante empresa = escolherPorId(empresas, "Empresa contratante (0 cancela): ",
                EmpresaContratante::getId);
        if (empresa == null) {
            return;
        }

        String origem = lerTexto("Cidade de origem: ");
        String destino = lerTexto("Cidade de destino: ");
        String descricao = lerTexto("Descrição da carga: ");
        TipoCarga tipo = lerTipoCarga();
        double peso = lerDouble("Peso total (kg): ");
        double volume = lerDouble("Volume total (m³): ");
        LocalDate coleta = lerData("Data de coleta desejada (dd/mm/aaaa): ");
        LocalDate prazo = lerData("Prazo de entrega (dd/mm/aaaa): ");
        String observacoes = lerTexto("Observações (opcional): ");

        SolicitacaoTransporte solicitacao = new SolicitacaoTransporte(empresa, origem, destino,
                new Carga(descricao, tipo, peso, volume), coleta, prazo, observacoes);
        solicitacaoService.registrar(solicitacao);
        System.out.println("\nSolicitação #" + solicitacao.getId() + " registrada (" + solicitacao.getStatus() + ").");

        System.out.println("\n--- UC02 - Cotar transporte ---");
        double distancia = lerDouble("Distância estimada da rota (km): ");
        List<EstrategiaPrecificacao> estrategias = solicitacaoService.listarEstrategias();
        System.out.println("Formas de cálculo do frete:");
        for (int i = 0; i < estrategias.size(); i++) {
            EstrategiaPrecificacao e = estrategias.get(i);
            System.out.println("  " + (i + 1) + " - " + e.getNome() + ": "
                    + moeda(e.calcular(solicitacao, distancia)));
        }
        int escolha = lerInt("Escolha a forma de cálculo (1-" + estrategias.size() + "): ");
        if (escolha < 1 || escolha > estrategias.size()) {
            System.out.println("Opção inválida. A solicitação permanece registrada, sem cotação.");
            return;
        }
        Cotacao cotacao = solicitacaoService.cotar(solicitacao, estrategias.get(escolha - 1), distancia);
        System.out.println("\nCotação gerada:");
        System.out.println("  " + resumoCotacao(cotacao));

        if (lerSimNao("A empresa aceita a cotação agora? (s/n): ")) {
            confirmar(cotacao);
        } else {
            System.out.println("Cotação mantida como pendente. Use a opção 2 para confirmá-la até "
                    + cotacao.getValidade().format(DATA) + ".");
        }
    }

    // ------------------------------------------------------------------ UC03

    private void confirmarContratacao() {
        System.out.println("\n--- UC03 - Confirmar contratação ---");
        List<Cotacao> cotacoes = contratoService.listarCotacoesAceitaveis();
        if (cotacoes.isEmpty()) {
            System.out.println("Não há cotações pendentes dentro da validade.");
            return;
        }
        cotacoes.forEach(c -> System.out.println("  " + resumoCotacao(c)));
        Cotacao cotacao = escolherPorId(cotacoes, "Cotação a confirmar (0 cancela): ", Cotacao::getId);
        if (cotacao != null) {
            confirmar(cotacao);
        }
    }

    private void confirmar(Cotacao cotacao) {
        Contrato contrato = contratoService.confirmarContratacao(cotacao);
        System.out.println("\nContratação confirmada! Contrato " + contrato.getNumero()
                + " | valor acordado " + moeda(contrato.getValorAcordado()) + " | status " + contrato.getStatus());
    }

    // ------------------------------------------------------------------ UC04

    private void planejarOperacao() {
        System.out.println("\n--- UC04 - Planejar operação de transporte ---");
        List<Contrato> contratos = ordemService.listarContratosAtivos();
        if (contratos.isEmpty()) {
            System.out.println("Não há contratos ativos aguardando planejamento.");
            return;
        }
        for (Contrato c : contratos) {
            SolicitacaoTransporte s = c.getCotacao().getSolicitacao();
            System.out.println("  " + c.getId() + " - " + c.getNumero() + " | " + s.getSolicitante().getNome()
                    + " | " + s.getOrigem() + " -> " + s.getDestino() + " | " + moeda(c.getValorAcordado()));
        }
        Contrato contrato = escolherPorId(contratos, "Contrato a planejar (0 cancela): ", Contrato::getId);
        if (contrato == null) {
            return;
        }

        OrdemTransporte ordem = ordemService.planejar(contrato);
        System.out.println("\nOrdem " + ordem.getNumero() + " planejada:");
        System.out.println("  " + descricaoOrdem(ordem));

        System.out.println("\nO planejamento inclui a alocação de recursos (UC05).");
        if (lerSimNao("Alocar veículo e motorista agora? (s/n): ")) {
            executarAlocacao(ordem);
        } else {
            System.out.println("Ordem mantida como planejada. Use a opção 4 para alocar os recursos.");
        }
    }

    // ------------------------------------------------------------------ UC05

    private void alocarRecursos() {
        System.out.println("\n--- UC05 - Alocar recursos para transporte ---");
        List<OrdemTransporte> ordens = alocacaoService.listarOrdensPlanejadas();
        if (ordens.isEmpty()) {
            System.out.println("Não há ordens planejadas aguardando alocação.");
            return;
        }
        ordens.forEach(o -> System.out.println("  " + o.getId() + " - " + descricaoOrdem(o)));
        OrdemTransporte ordem = escolherPorId(ordens, "Ordem de transporte (0 cancela): ", OrdemTransporte::getId);
        if (ordem != null) {
            executarAlocacao(ordem);
        }
    }

    private void executarAlocacao(OrdemTransporte ordem) {
        Carga carga = ordem.getCarga();
        System.out.println(String.format(PT_BR, "\nCarga: %s (%s) - %.1f kg, %.1f m³",
                carga.getDescricao(), carga.getTipo(), carga.getPesoKg(), carga.getVolumeM3()));

        List<Veiculo> veiculos = alocacaoService.listarVeiculos();
        System.out.println("Veículos:");
        for (Veiculo v : veiculos) {
            System.out.println(String.format(PT_BR, "  %d - %-8s %-9s %-28s %8.0f kg %6.1f m³ [%s]",
                    v.getId(), v.getPlaca(), v.getTipo(), v.getModelo(), v.getCapacidadeKg(),
                    v.getCapacidadeM3(), situacaoVeiculo(v, carga)));
        }
        Veiculo veiculo = escolherPorId(veiculos, "Veículo (0 cancela): ", Veiculo::getId);
        if (veiculo == null) {
            return;
        }

        List<Motorista> motoristas = alocacaoService.listarMotoristas();
        System.out.println("Motoristas (o veículo exige CNH categoria " + veiculo.getCategoriaCnhExigida() + "):");
        for (Motorista m : motoristas) {
            System.out.println("  " + m.getId() + " - " + m.getNome() + " | CNH " + m.getCategoriaCnh()
                    + " val. " + m.getValidadeCnh().format(DATA) + " [" + situacaoMotorista(m, veiculo) + "]");
        }
        Motorista motorista = escolherPorId(motoristas, "Motorista (0 cancela): ", Motorista::getId);
        if (motorista == null) {
            return;
        }

        Alocacao alocacao = alocacaoService.alocar(ordem, veiculo, motorista);
        System.out.println("\nRecursos alocados à ordem " + ordem.getNumero() + " (" + ordem.getStatus() + "):");
        System.out.println("  Veículo : " + alocacao.getVeiculo().getPlaca() + " - " + alocacao.getVeiculo().getModelo()
                + " (" + alocacao.getVeiculo().getStatus() + ")");
        System.out.println("  Motorista: " + alocacao.getMotorista().getNome());
        System.out.println("  Data da alocação: " + alocacao.getDataAlocacao().format(DATA_HORA));
    }

    private String situacaoVeiculo(Veiculo v, Carga carga) {
        if (!v.estaDisponivel()) return "indisponível: " + v.getStatus();
        if (!v.suportaCarga(carga)) return "não suporta a carga";
        return "apto";
    }

    private String situacaoMotorista(Motorista m, Veiculo v) {
        if (!m.estaDisponivel()) return "ocupado";
        if (!m.possuiHabilitacaoValida()) return "CNH vencida";
        if (!m.habilitadoPara(v)) return "categoria insuficiente";
        return "apto";
    }

    // ------------------------------------------------------------------ apresentação

    private String resumoCotacao(Cotacao c) {
        SolicitacaoTransporte s = c.getSolicitacao();
        return String.format(PT_BR, "Cotação #%d | %s: %s -> %s | %s | %.0f km | prazo %d dia(s) | %s | válida até %s",
                c.getId(), s.getSolicitante().getNome(), s.getOrigem(), s.getDestino(),
                c.getEstrategia().getNome(), c.getDistanciaKm(), c.getPrazoEstimadoDias(),
                moeda(c.getValorFrete()), c.getValidade().format(DATA));
    }

    private String descricaoOrdem(OrdemTransporte o) {
        return String.format(PT_BR, "%s | %s -> %s | %.0f km | saída %s | previsão de chegada %s | %s",
                o.getNumero(), o.getRota().getOrigem(), o.getRota().getDestino(), o.getRota().getDistanciaKm(),
                o.getDataPlanejada().format(DATA), o.getPrevisaoChegada().format(DATA_HORA), o.getStatus());
    }

    private String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor).replace('\u00a0', ' ');
    }

    // ------------------------------------------------------------------ leitura de dados

    private <T> T escolherPorId(List<T> itens, String mensagem, ToIntFunction<T> idDe) {
        while (true) {
            int id = lerInt(mensagem);
            if (id == 0) {
                return null;
            }
            for (T item : itens) {
                if (idDe.applyAsInt(item) == id) {
                    return item;
                }
            }
            System.out.println("Código inexistente na lista.");
        }
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return entrada.nextLine().trim();
    }

    private int lerInt(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private double lerDouble(String mensagem) {
        while (true) {
            try {
                return Double.parseDouble(lerTexto(mensagem).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número (ex.: 1500 ou 12,5).");
            }
        }
    }

    private LocalDate lerData(String mensagem) {
        while (true) {
            try {
                return LocalDate.parse(lerTexto(mensagem), DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dd/mm/aaaa.");
            }
        }
    }

    private boolean lerSimNao(String mensagem) {
        while (true) {
            String resposta = lerTexto(mensagem).toLowerCase();
            if (resposta.equals("s")) return true;
            if (resposta.equals("n")) return false;
            System.out.println("Responda com s ou n.");
        }
    }

    private TipoCarga lerTipoCarga() {
        TipoCarga[] tipos = TipoCarga.values();
        System.out.println("Tipo de carga:");
        for (int i = 0; i < tipos.length; i++) {
            System.out.println("  " + (i + 1) + " - " + tipos[i]);
        }
        while (true) {
            int escolha = lerInt("Tipo (1-" + tipos.length + "): ");
            if (escolha >= 1 && escolha <= tipos.length) {
                return tipos[escolha - 1];
            }
            System.out.println("Opção inválida.");
        }
    }
}
