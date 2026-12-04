# Sistema de Gestão de Transporte de Cargas – Diagrama de Sequência

Fluxo dos casos de uso implementados:

- **A)** UC01 Solicitar transporte (UC14 validar, UC35 persistir) e UC02 Cotar transporte (polimorfismo via `EstrategiaPrecificacao`)
- **B)** UC03 Confirmar contratação
- **C)** UC04 Planejar operação de transporte
- **D)** UC05 Alocar recursos (ramo de sucesso e ramo de erro)

```mermaid
sequenceDiagram
autonumber

participant menu as menu : MenuConsole
participant solicitacaoSvc as solicitacaoSvc : SolicitacaoService
participant solicitacao as solicitacao : SolicitacaoTransporte
participant estrategia as estrategia : EstrategiaPrecificacao
participant cotacao as cotacao : Cotacao
participant contratoSvc as contratoSvc : ContratoService
participant contrato as contrato : Contrato
participant ordemSvc as ordemSvc : OrdemTransporteService
participant ordem as ordem : OrdemTransporte
participant alocacaoSvc as alocacaoSvc : AlocacaoService
participant alocacao as alocacao : Alocacao
participant veiculo as veiculo : Veiculo
participant motorista as motorista : Motorista
participant repositorio as repositorio : Repository (SQLite)

%% ---------------- FASE A ----------------
Note over menu,repositorio: A - UC01 SOLICITAR TRANSPORTE (inclui UC14, UC35 e UC02)

menu->>solicitacaoSvc: registrar(solicitacao)
solicitacaoSvc->>solicitacao: validarDados()
solicitacao-->>solicitacaoSvc: true
solicitacaoSvc->>repositorio: salvar(solicitacao)

menu->>solicitacaoSvc: cotar(solicitacao, estrategia, distanciaKm)
solicitacaoSvc->>solicitacao: gerarCotacao(estrategia, distanciaKm)
solicitacao->>cotacao: new Cotacao(solicitacao, estrategia, distanciaKm)
cotacao->>cotacao: definirEstrategia(estrategia)
cotacao->>estrategia: calcular(solicitacao, distanciaKm)
estrategia-->>cotacao: valorFrete
solicitacaoSvc->>repositorio: salvar(cotacao)
solicitacaoSvc->>repositorio: atualizarStatus(solicitacao)

%% ---------------- FASE B ----------------
Note over menu,repositorio: B - UC03 CONFIRMAR CONTRATACAO

menu->>contratoSvc: confirmarContratacao(cotacao)
contratoSvc->>cotacao: aceitar()
cotacao->>cotacao: estaValida()
contratoSvc->>repositorio: atualizarStatus(cotacao)
contratoSvc->>contrato: new Contrato(cotacao)
contratoSvc->>contrato: confirmar()
contratoSvc->>repositorio: salvar(contrato)
contratoSvc->>solicitacao: marcarComoContratada()
contratoSvc->>repositorio: atualizarStatus(solicitacao)

%% ---------------- FASE C ----------------
Note over menu,repositorio: C - UC04 PLANEJAR OPERACAO (inclui calculo de rota e previsao)

menu->>ordemSvc: planejar(contrato)
ordemSvc->>contrato: gerarOrdemTransporte()
contrato-->>ordemSvc: ordem
contrato->>ordem: new OrdemTransporte(numero, contrato)
contrato->>ordem: planejar()
ordem->>ordem: calcularPrevisaoChegada()
ordemSvc->>repositorio: salvar(ordem)
ordemSvc->>repositorio: atualizarStatus(contrato)

%% ---------------- FASE D ----------------
Note over menu,repositorio: D - UC05 ALOCAR RECURSOS (inclui UC18, UC19 e UC36)

menu->>alocacaoSvc: alocar(ordem, veiculo, motorista)
alocacaoSvc->>alocacao: new Alocacao(veiculo, motorista)
alocacaoSvc->>ordem: alocarRecursos(alocacao)

ordem->>veiculo: estaDisponivel()
veiculo-->>ordem: true
ordem->>veiculo: suportaCarga(carga)
veiculo-->>ordem: true
ordem->>motorista: estaDisponivel()
motorista-->>ordem: true
ordem->>motorista: habilitadoPara(veiculo)
motorista-->>ordem: true

alt veiculo e motorista aptos
    ordem->>alocacao: confirmar()
    alocacao->>veiculo: alocar()
    alocacao->>motorista: ocupar()
    alocacaoSvc->>repositorio: atualizar(ordem)
    alocacaoSvc->>repositorio: atualizarStatus(veiculo)
    alocacaoSvc->>repositorio: atualizarDisponibilidade(motorista)
else indisponivel, incompativel ou sem habilitacao
    ordem->>alocacaoSvc: lanca RegraNegocioException
    alocacaoSvc->>menu: rollback da transacao / exibe mensagem
end
```
