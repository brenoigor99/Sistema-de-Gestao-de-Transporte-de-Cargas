# Diagrama de Classes

```mermaid
classDiagram
    direction TB

    %% --- CLASSES ABSTRATAS E INTERFACES ---
    class Pessoa {
        <<abstract>>
        -int id
        -String nome
        -String documento
        -String email
        +exibirDados() String
    }

    class Veiculo {
        <<abstract>>
        -int id
        -String placa
        -String modelo
        -double capacidadeKg
        -double capacidadeM3
        +getTipo() String
        +getCategoriaCnhExigida() CategoriaCnh
        +suportaCarga(Carga) boolean
    }

    class EstrategiaPrecificacao {
        <<interface>>
        +calcular(SolicitacaoTransporte, double) BigDecimal
        +getNome() String
        +getCodigo() String
    }

    %% --- HERANÇAS E IMPLEMENTAÇÕES ---
    Pessoa <|-- EmpresaContratante
    Pessoa <|-- Motorista

    Veiculo <|-- Caminhao
    Veiculo <|-- Carreta
    Veiculo <|-- Van

    EstrategiaPrecificacao <|.. PrecificacaoPorPeso
    EstrategiaPrecificacao <|.. PrecificacaoPorDistancia
    EstrategiaPrecificacao <|.. PrecificacaoPorVolume

    %% --- CLASSES CONCRETAS (PESSOAS E VEÍCULOS) ---
    class EmpresaContratante {
        -String razaoSocial
    }

    class Motorista {
        -String cnh
        -CategoriaCnh categoriaCnh
        -LocalDate validadeCnh
        -boolean disponivel
        +habilitadoPara(Veiculo) boolean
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

    %% --- CLASSES DE PRECIFICAÇÃO ---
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

    %% --- ENTIDADES DO SISTEMA ---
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
        +gerarCotacao() Cotacao
    }

    class Cotacao {
        -int id
        -double distanciaKm
        -StatusCotacao status
        +aceitar() void
        +calcularValor() BigDecimal
    }

    class Contrato {
        -String numero
        -BigDecimal valorAcordado
        -StatusContrato status
        +confirmar() void
    }

    class OrdemTransporte {
        -String numero
        -LocalDate dataPlanejada
        -StatusOrdemTransporte status
        +planejar() void
    }

    class Alocacao {
        -LocalDateTime dataAlocacao
        -boolean ativa
        +confirmar() void
    }

    %% --- RELACIONAMENTOS ---
    SolicitacaoTransporte *-- Carga : contém
    SolicitacaoTransporte --> EmpresaContratante : solicitante
    
    Cotacao --> SolicitacaoTransporte : refere-se a
    Cotacao ..> EstrategiaPrecificacao : usa
    
    Contrato --> Cotacao : gera
    OrdemTransporte --> Contrato : pertence a
    
    Alocacao --> Veiculo : aloca
    Alocacao --> Motorista : aloca
    OrdemTransporte *-- Alocacao : possui
