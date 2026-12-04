# Diagrama de Classes

```mermaid
classDiagram
    direction TB

    %% --- CLASSES ABSTRATAS ---
    class Pessoa {
        <<abstract>>
        -int id
        -String nome
        -String documento
        -String email
        -String telefone
        +getPerfil() String
        +exibirDados() String
    }

    class Veiculo {
        <<abstract>>
        -int id
        -String placa
        -String modelo
        -double capacidadeKg
        -double capacidadeM3
        -StatusVeiculo status
        +getTipo() String
        +getCategoriaCnhExigida() CategoriaCnh
        +getCaracteristica() String
        #suportaRefrigeracao() boolean
        +suportaCarga(Carga) boolean
        #validarCapacidade(double, double) boolean
        +estaDisponivel() boolean
        +alocar() void
    }

    %% --- INTERFACES ---
    class EstrategiaPrecificacao {
        <<interface>>
        +calcular(SolicitacaoTransporte, double) BigDecimal
        +getNome() String
        +getCodigo() String
    }

    %% --- HERANÇAS ---
    Pessoa <|-- EmpresaContratante
    Pessoa <|-- Motorista
    Veiculo <|-- Caminhao
    Veiculo <|-- Carreta
    Veiculo <|-- Van

    %% --- IMPLEMENTAÇÕES DE INTERFACE ---
    EstrategiaPrecificacao <|.. PrecificacaoPorPeso
    EstrategiaPrecificacao <|.. PrecificacaoPorDistancia
    EstrategiaPrecificacao <|.. PrecificacaoPorVolume

    %% --- CLASSES CONCRETAS ---
    class EmpresaContratante {
        -String razaoSocial
        +getPerfil() String
    }

    class Motorista {
        -String cnh
        -CategoriaCnh categoriaCnh
        -LocalDate validadeCnh
        -boolean disponivel
        +getPerfil() String
        +possuiHabilitacaoValida() boolean
        +habilitadoPara(Veiculo) boolean
        +estaDisponivel() boolean
        +ocupar() void
    }

    class Caminhao {
        -String tipoCarroceria
    }

    class Carreta {
        -String tipoImplemento
    }

    class Van {
        -boolean possuiRefrigeracao
    }

    class PrecificacaoPorPeso {
        -BigDecimal valorPorKg
        -double pesoMinimoKg
    }

    class PrecificacaoPorDistancia {
        -BigDecimal valorPorKm
        -BigDecimal taxaFixa
    }

    class PrecificacaoPorVolume {
        -BigDecimal valorPorM3
    }

    class Carga {
        -String descricao
        -TipoCarga tipo
        -double pesoKg
        -double volumeM3
    }

    class SolicitacaoTransporte {
        -int id
        -String origem
        -String destino
        -LocalDateTime dataSolicitacao
        -LocalDate dataColetaDesejada
        -LocalDate prazoEntrega
        -String observacoes
        -StatusSolicitacao status
        +getErrosValidacao() List~String~
        +validarDados() boolean
        +calcularPesoTotal() double
        +calcularVolumeTotal() double
        +gerarCotacao(EstrategiaPrecificacao, double) Cotacao
        +marcarComoContratada() void
    }

    class Cotacao {
        -int id
        -LocalDateTime dataCotacao
        -LocalDate validade
        -double distanciaKm
        -int prazoEstimadoDias
        -BigDecimal valorFrete
        -StatusCotacao status
        +definirEstrategia(EstrategiaPrecificacao) void
        +calcularValor() BigDecimal
        +estaValida() boolean
        +aceitar() void
    }

    class Contrato {
        -int id
        -String numero
        -LocalDateTime dataContratacao
        -BigDecimal valorAcordado
        -StatusContrato status
        +confirmar() void
        +gerarOrdemTransporte() OrdemTransporte
    }

    class OrdemTransporte {
        -int id
        -String numero
        -LocalDate dataPlanejada
        -LocalDateTime previsaoChegada
        -StatusOrdemTransporte status
        +planejar() void
        +calcularPrevisaoChegada() LocalDateTime
        +alocarRecursos(Alocacao) void
        +getCarga() Carga
    }

    class Rota {
        -String origem
        -String destino
        -double distanciaKm
        -double tempoEstimadoHoras
        +calcularPrevisaoChegada(LocalDateTime) LocalDateTime
    }

    class Alocacao {
        -LocalDateTime dataAlocacao
        -boolean ativa
        +validar() boolean
        +confirmar() void
    }

    class PrecificacaoFactory {
        +criar(String) EstrategiaPrecificacao
        +criarTodas() List~EstrategiaPrecificacao~
    }

    class VeiculoFactory {
        +criar(String, int, String, String, double, double, StatusVeiculo, String) Veiculo
    }

    %% --- ENUMERAÇÕES ---
    class StatusSolicitacao {
        <<enumeration>>
        ENVIADA
        COTADA
        CONTRATADA
    }
    class StatusCotacao {
        <<enumeration>>
        PENDENTE
        ACEITA
    }
    class StatusContrato {
        <<enumeration>>
        ATIVO
        EM_EXECUCAO
    }
    class StatusOrdemTransporte {
        <<enumeration>>
        PLANEJADA
        RECURSOS_ALOCADOS
    }
    class StatusVeiculo {
        <<enumeration>>
        DISPONIVEL
        ALOCADO
        EM_MANUTENCAO
    }
    class CategoriaCnh {
        <<enumeration>>
        A
        B
        C
        D
        E
    }
    class TipoCarga {
        <<enumeration>>
        GERAL
        REFRIGERADA
        PERIGOSA
        FRAGIL
        GRANEL
    }

    %% --- RELACIONAMENTOS ---
    EmpresaContratante "1" -- "0..*" SolicitacaoTransporte : solicitacoes
    SolicitacaoTransporte *-- "1" Carga : carga
    SolicitacaoTransporte "1" -- "0..*" Cotacao : cotacoes
    Cotacao "0..*" -- "1" EstrategiaPrecificacao : estrategia
    Cotacao "1" -- "0..1" Contrato : contrato
    Contrato "1" -- "1" OrdemTransporte : ordem
    OrdemTransporte *-- "1" Rota : rota
    OrdemTransporte *-- "0..1" Alocacao : alocacao
    Alocacao "0..*" -- "1" Veiculo : veiculo
    Alocacao "0..*" -- "1" Motorista : motorista

    %% --- DEPENDÊNCIAS (FACTORY) ---
    PrecificacaoFactory ..> EstrategiaPrecificacao : cria
    VeiculoFactory ..> Veiculo : cria
