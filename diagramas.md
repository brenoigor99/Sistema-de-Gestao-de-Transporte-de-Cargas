# Diagrama de Classes

```mermaid
classDiagram
    %% Classes Abstratas e Interfaces
    class Pessoa {
        <<abstract>>
        +int id
        +String nome
        +String documento
        +exibirDados()
    }
    class Veiculo {
        <<abstract>>
        +int id
        +String placa
        +String modelo
        +double capacidadeKg
        +double capacidadeM3
        +getTipo()
        +getCategoriaCnhExigida()
    }
    class EstrategiaPrecificacao {
        <<interface>>
        +calcular(SolicitacaoTransporte, double)
        +getCodigo()
    }

    %% Heranças de Pessoa
    Pessoa <|-- EmpresaContratante
    Pessoa <|-- Motorista

    %% Heranças de Veiculo
    Veiculo <|-- Caminhao
    Veiculo <|-- Carreta
    Veiculo <|-- Van

    %% Implementações de Interface
    EstrategiaPrecificacao <|.. PrecificacaoPorPeso
    EstrategiaPrecificacao <|.. PrecificacaoPorDistancia
    EstrategiaPrecificacao <|.. PrecificacaoPorVolume

    %% Entidades Principais
    class SolicitacaoTransporte {
        +int id
        +String origem
        +String destino
        +gerarCotacao()
    }
    class Carga {
        +String descricao
        +TipoCarga tipo
        +double pesoKg
    }
    class Cotacao {
        +int id
        +double distanciaKm
        +aceitar()
    }
    class Contrato {
        +String numero
        +confirmar()
    }
    class OrdemTransporte {
        +String numero
        +planejar()
    }
    class Alocacao {
        +LocalDateTime dataAlocacao
        +confirmar()
    }

    %% Relacionamentos (Associações e Composições)
    SolicitacaoTransporte *-- Carga : contém
    SolicitacaoTransporte --> EmpresaContratante : solicitante
    Cotacao --> SolicitacaoTransporte : refere-se a
    Contrato --> Cotacao : gera
    OrdemTransporte --> Contrato : pertence a
    Alocacao --> Veiculo : aloca
    Alocacao --> Motorista : aloca
