# Sistema de Gestão de Transporte de Cargas – Diagrama de Classes de Domínio

Casos de uso implementados: UC01, UC03, UC04, UC05 (incluindo UC02, UC14, UC15, UC17, UC18, UC19, UC35 e UC36).

```mermaid
classDiagram
direction TB

%% ---------------- PESSOAS ----------------
class Pessoa {
    <<abstract>>
    -int id
    -String nome
    -String documento
    -String email
    -String telefone
    +getPerfil()* String
    +exibirDados() String
}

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
    +habilitadoPara(veiculo: Veiculo) boolean
    +estaDisponivel() boolean
    +ocupar() void
}

%% ---------------- FROTA ----------------
class Veiculo {
    <<abstract>>
    -int id
    -String placa
    -String modelo
    -double capacidadeKg
    -double capacidadeM3
    -StatusVeiculo status
    +getTipo()* String
    +getCategoriaCnhExigida()* CategoriaCnh
    +getCaracteristica()* String
    #suportaRefrigeracao() boolean
    +suportaCarga(carga: Carga) boolean
    #validarCapacidade(pesoKg: double, volumeM3: double) boolean
    +estaDisponivel() boolean
    +alocar() void
}

class Caminhao {
    -String tipoCarroceria
    +getTipo() String
    +getCategoriaCnhExigida() CategoriaCnh
    +getCaracteristica() String
    #suportaRefrigeracao() boolean
}

class Carreta {
    -String tipoImplemento
    +getTipo() String
    +getCategoriaCnhExigida() CategoriaCnh
    +getCaracteristica() String
    #suportaRefrigeracao() boolean
}

class Van {
    -boolean possuiRefrigeracao
    +getTipo() String
    +getCategoriaCnhExigida() CategoriaCnh
    +getCaracteristica() String
    #suportaRefrigeracao() boolean
}

%% ---------------- CONTRATACAO E COTACAO ----------------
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
    +gerarCotacao(estrategia: EstrategiaPrecificacao, distanciaKm: double) Cotacao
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
    +definirEstrategia(estrategia: EstrategiaPrecificacao) void
    +calcularValor() BigDecimal
    +estaValida() boolean
    +aceitar() void
}

class EstrategiaPrecificacao {
    <<interface>>
    +calcular(solicitacao: SolicitacaoTransporte, distanciaKm: double) BigDecimal
    +getNome() String
    +getCodigo() String
}

class PrecificacaoPorPeso {
    -BigDecimal valorPorKg
    -double pesoMinimoKg
    +calcular(solicitacao: SolicitacaoTransporte, distanciaKm: double) BigDecimal
    +getNome() String
    +getCodigo() String
}

class PrecificacaoPorDistancia {
    -BigDecimal valorPorKm
    -BigDecimal taxaFixa
    +calcular(solicitacao: SolicitacaoTransporte, distanciaKm: double) BigDecimal
    +getNome() String
    +getCodigo() String
}

class PrecificacaoPorVolume {
    -BigDecimal valorPorM3
    +calcular(solicitacao: SolicitacaoTransporte, distanciaKm: double) BigDecimal
    +getNome() String
    +getCodigo() String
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

%% ---------------- PLANEJAMENTO E ALOCACAO ----------------
class OrdemTransporte {
    -int id
    -String numero
    -LocalDate dataPlanejada
    -LocalDateTime previsaoChegada
    -StatusOrdemTransporte status
    +planejar() void
    +calcularPrevisaoChegada() LocalDateTime
    +alocarRecursos(alocacao: Alocacao) void
    +getCarga() Carga
}

class Rota {
    -String origem
    -String destino
    -double distanciaKm
    -double tempoEstimadoHoras
    +calcularPrevisaoChegada(saida: LocalDateTime) LocalDateTime
}

class Alocacao {
    -LocalDateTime dataAlocacao
    -boolean ativa
    +validar() boolean
    +confirmar() void
}

%% ---------------- FACTORY ----------------
class PrecificacaoFactory {
    +criar(codigo: String) EstrategiaPrecificacao
    +criarTodas() List~EstrategiaPrecificacao~
}

class VeiculoFactory {
    +criar(tipo: String, id: int, placa: String, modelo: String, capacidadeKg: double, capacidadeM3: double, status: StatusVeiculo, caracteristica: String) Veiculo
}

%% ---------------- ENUMERACOES ----------------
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

%% ---------------- HERANCA ----------------
Pessoa <|-- EmpresaContratante
Pessoa <|-- Motorista
Veiculo <|-- Caminhao
Veiculo <|-- Carreta
Veiculo <|-- Van

%% ---------------- REALIZACAO ----------------
EstrategiaPrecificacao <|.. PrecificacaoPorPeso
EstrategiaPrecificacao <|.. PrecificacaoPorDistancia
EstrategiaPrecificacao <|.. PrecificacaoPorVolume

%% ---------------- ASSOCIACOES E COMPOSICOES ----------------
%% UC01
EmpresaContratante "1" --> "0..*" SolicitacaoTransporte : solicita
SolicitacaoTransporte "1" *-- "1" Carga : contem

%% UC02
SolicitacaoTransporte "1" --> "0..*" Cotacao : origina
Cotacao "0..*" --> "1" EstrategiaPrecificacao : usa

%% UC03
Cotacao "1" --> "0..1" Contrato : origina

%% UC04
Contrato "1" --> "1" OrdemTransporte : gera
OrdemTransporte "1" *-- "1" Rota : segue

%% UC05
OrdemTransporte "1" *-- "0..1" Alocacao : possui
Alocacao "0..*" --> "1" Veiculo : utiliza
Alocacao "0..*" --> "1" Motorista : designa

%% ---------------- DEPENDENCIAS (FACTORY) ----------------
PrecificacaoFactory ..> EstrategiaPrecificacao : cria
VeiculoFactory ..> Veiculo : cria
```
