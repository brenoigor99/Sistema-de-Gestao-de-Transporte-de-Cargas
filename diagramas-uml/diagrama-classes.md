/*
====================================================================
 SISTEMA DE GESTAO DE TRANSPORTE DE CARGAS
 DIAGRAMA DE CLASSES DE DOMINIO (somente o que foi implementado)
 ASTAH UML - ECMAScript (compativel com Nashorn)

 CASOS DE USO IMPLEMENTADOS: UC01, UC03, UC04, UC05
 (cobre tambem os incluidos: UC02, UC14, UC15, UC17, UC18, UC19,
  UC35 e UC36)

 CONCEITOS DE POO EM DESTAQUE:
   - Classes abstratas: Pessoa (EmpresaContratante, Motorista)
                        Veiculo (Caminhao, Carreta, Van)
   - Interface:         EstrategiaPrecificacao (Peso, Distancia, Volume)
   - Factory:           PrecificacaoFactory, VeiculoFactory

 COMO USAR: Astah > Tools > Script > Run Script (ou colar no console)
 Rode ESTE script antes do de sequencia, para as linhas de vida
 serem ligadas as classes.

 OPCOES:
   GERAR_GETTERS_SETTERS -> true: gera getX()/setX() (diagrama maior)
   INVERTER_LOSANGO      -> true: se o losango da composicao
                            aparecer no lado errado
====================================================================
*/

with (new JavaImporter(
    com.change_vision.jude.api.inf.editor,
    com.change_vision.jude.api.inf.model,
    java.awt.geom
)) {

    var GERAR_GETTERS_SETTERS = false;
    var INVERTER_LOSANGO = false;


    // ============================================================
    // 1. EDITORES
    // ============================================================

    var project = astah.getProject();

    var basicEditor =
        astah.getModelEditorFactory().getBasicModelEditor();

    var classDiagramEditor =
        astah.getDiagramEditorFactory().getClassDiagramEditor();


    // ============================================================
    // 2. FUNCOES AUXILIARES
    // ============================================================

    var defs = [];
    var C = {};
    var relLinks = [];

    function def(kind, name, attrs, ops) {
        defs.push({
            kind: kind,
            name: name,
            attrs: attrs || [],
            ops: ops || [],
            lines: 0,
            maxLen: name.length
        });
    }

    function trim(s) {
        return String(s).replace(/^\s+|\s+$/g, "");
    }

    function cap(s) {
        return s.charAt(0).toUpperCase() + s.substring(1);
    }

    // Se o tipo for uma classe do modelo devolve o IClass,
    // senao devolve o texto (String, int, List<X>, ...)
    function T(t) {
        t = trim(t);
        return C[t] ? C[t] : t;
    }

    var visWarned = false;

    function applyVis(el, v) {
        var word = "private";
        var fn = "setPrivateVisibility";
        if (v == "+") { word = "public"; fn = "setPublicVisibility"; }
        else if (v == "#") { word = "protected"; fn = "setProtectedVisibility"; }
        else if (v == "~") { word = "package"; fn = "setPackageVisibility"; }

        try {
            if (typeof el[fn] === "function") { el[fn](); return; }
        } catch (e1) { }

        try {
            if (typeof el.setVisibility === "function") {
                el.setVisibility(word);
                return;
            }
        } catch (e2) { }

        if (!visWarned) {
            visWarned = true;
            print("AVISO: esta versao do Astah nao permite definir " +
                "visibilidade via script; sera usado o padrao.");
        }
    }

    // Atributo: "[vis] [ro ]nome: Tipo"  (padrao: privado)
    function addAttr(d, cls, spec) {
        var m = /^\s*([+\-#~])?\s*(ro\s+)?(\w+)\s*:\s*(.+?)\s*$/.exec(spec);
        if (!m) { throw "Atributo invalido: " + spec; }

        var a = basicEditor.createAttribute(cls, m[3], T(m[4]));
        applyVis(a, m[1] || "-");

        d.lines++;
        if (spec.length > d.maxLen) { d.maxLen = spec.length; }

        return { name: m[3], type: trim(m[4]), ro: !!m[2] };
    }

    // Operacao: "[vis] [abstract ]nome(p1: T1, p2: T2): Retorno"
    // (padrao: publica)
    function addOp(d, cls, spec, forceAbstract) {
        var m = /^\s*([+\-#~])?\s*(abstract\s+)?(\w+)\s*\(([^)]*)\)\s*(?::\s*(.+?))?\s*$/.exec(spec);
        if (!m) { throw "Operacao invalida: " + spec; }

        var op = basicEditor.createOperation(
            cls, m[3], T(m[5] || "void")
        );
        applyVis(op, m[1] || "+");

        if (m[2] || forceAbstract) {
            try { op.setAbstract(true); } catch (eA) { print("AVISO: setAbstract falhou em " + m[3]); }
        }

        var ps = trim(m[4]);
        if (ps.length > 0) {
            var parts = ps.split(",");
            for (var k = 0; k < parts.length; k++) {
                var pp = parts[k].split(":");
                basicEditor.createParameter(
                    op, trim(pp[0]), T(pp[1])
                );
            }
        }

        d.lines++;
        if (spec.length > d.maxLen) { d.maxLen = spec.length; }
    }

    // Literal de enumeracao
    function addLiteral(d, cls, name) {
        var a;
        try {
            a = basicEditor.createAttribute(cls, name, "");
        } catch (e) {
            a = basicEditor.createAttribute(cls, name, "int");
            try { a.setTypeExpression(""); } catch (e2) { }
        }
        applyVis(a, "+");

        d.lines++;
        if (name.length > d.maxLen) { d.maxLen = name.length; }
    }

    // Multiplicidade: "1", "0..1", "*", "0..*", "1..*"
    function mult(s) {
        var lo, hi;
        if (s == "*") { lo = 0; hi = -1; }
        else {
            var p = s.split("..");
            lo = parseInt(p[0], 10);
            hi = lo;
            if (p.length > 1) {
                hi = (p[1] == "*") ? -1 : parseInt(p[1], 10);
            }
        }
        if (typeof Java !== "undefined" && Java.to) {
            return Java.to([Java.to([lo, hi], "int[]")], "int[][]");
        }
        return [[lo, hi]];
    }

    // Extremidade da associacao que aponta para a classe informada
    function endOf(assoc, cls, fallbackIdx) {
        var ends = assoc.getMemberEnds();
        for (var k = 0; k < ends.length; k++) {
            var t = ends[k].getType();
            if (t != null &&
                String(t.getId()) == String(cls.getId())) {
                return ends[k];
            }
        }
        return ends[fallbackIdx];
    }

    // Generalizacao (heranca)
    function gen(sub, sup) {
        var g = basicEditor.createGeneralization(C[sub], C[sup], "");
        relLinks.push({ model: g, s: sub, t: sup });
    }

    // Realizacao (implementacao de interface)
    function real(cls, itf) {
        var r = basicEditor.createRealization(C[cls], C[itf], "");
        relLinks.push({ model: r, s: cls, t: itf });
    }

    // Dependencia (usada pelas fabricas: "cria"). A API varia entre
    // versoes do Astah; se nenhuma forma funcionar, apenas avisa.
    function dep(client, supplier, name) {
        var d = null;
        try {
            d = basicEditor.createDependency(C[client], C[supplier], name);
        } catch (e1) {
            try {
                d = basicEditor.createUsage(C[client], C[supplier], name);
            } catch (e2) {
                d = null;
            }
        }
        if (d == null) {
            print("AVISO: dependencia " + client + " -> " + supplier +
                " nao criada nesta versao do Astah.");
            return;
        }
        relLinks.push({ model: d, s: client, t: supplier, optional: true });
    }

    // Associacao / composicao
    // kind: "assoc" ou "comp" (losango no lado de A = "todo")
    function rel(kind, a, b, name, ma, mb, ra, rb) {
        var r = basicEditor.createAssociation(
            C[a], C[b], name, "", ""
        );

        var ea = endOf(r, C[a], 0);
        var eb = endOf(r, C[b], 1);

        ea.setMultiplicity(mult(ma));
        eb.setMultiplicity(mult(mb));

        if (ra) { ea.setName(ra); }
        if (rb) { eb.setName(rb); }

        if (kind == "comp") {
            try {
                if (INVERTER_LOSANGO) { eb.setComposite(); }
                else { ea.setComposite(); }
            } catch (e) {
                print("AVISO: nao foi possivel marcar composicao " +
                    a + " -> " + b + ": " + e);
            }
        }

        relLinks.push({ model: r, s: a, t: b });
    }


    // ============================================================
    // 3. DEFINICAO DAS CLASSES (conforme o codigo Java)
    //    def(tipo, nome, atributos, operacoes)
    //    tipo: class | abstract | interface | enum
    //    "ro" = atributo somente leitura (sem setter publico)
    // ============================================================

    // ---------------- PESSOAS ----------------

    def("abstract", "Pessoa", [
        "ro id: int",
        "ro nome: String",
        "ro documento: String",
        "ro email: String",
        "ro telefone: String"
    ], [
        "+ abstract getPerfil(): String",
        "+ exibirDados(): String"
    ]);

    def("class", "EmpresaContratante", [
        "ro razaoSocial: String"
    ], [
        "+ getPerfil(): String"
    ]);

    def("class", "Motorista", [
        "ro cnh: String",
        "ro categoriaCnh: CategoriaCnh",
        "ro validadeCnh: LocalDate",
        "ro disponivel: boolean"
    ], [
        "+ getPerfil(): String",
        "+ possuiHabilitacaoValida(): boolean",
        "+ habilitadoPara(veiculo: Veiculo): boolean",
        "+ estaDisponivel(): boolean",
        "+ ocupar(): void"
    ]);

    // ---------------- FROTA ----------------

    def("abstract", "Veiculo", [
        "ro id: int",
        "ro placa: String",
        "ro modelo: String",
        "ro capacidadeKg: double",
        "ro capacidadeM3: double",
        "ro status: StatusVeiculo"
    ], [
        "+ abstract getTipo(): String",
        "+ abstract getCategoriaCnhExigida(): CategoriaCnh",
        "+ abstract getCaracteristica(): String",
        "# suportaRefrigeracao(): boolean",
        "+ suportaCarga(carga: Carga): boolean",
        "# validarCapacidade(pesoKg: double, volumeM3: double): boolean",
        "+ estaDisponivel(): boolean",
        "+ alocar(): void"
    ]);

    def("class", "Caminhao", [
        "ro tipoCarroceria: String"
    ], [
        "+ getTipo(): String",
        "+ getCategoriaCnhExigida(): CategoriaCnh",
        "+ getCaracteristica(): String",
        "# suportaRefrigeracao(): boolean"
    ]);

    def("class", "Carreta", [
        "ro tipoImplemento: String"
    ], [
        "+ getTipo(): String",
        "+ getCategoriaCnhExigida(): CategoriaCnh",
        "+ getCaracteristica(): String",
        "# suportaRefrigeracao(): boolean"
    ]);

    def("class", "Van", [
        "ro possuiRefrigeracao: boolean"
    ], [
        "+ getTipo(): String",
        "+ getCategoriaCnhExigida(): CategoriaCnh",
        "+ getCaracteristica(): String",
        "# suportaRefrigeracao(): boolean"
    ]);

    // ---------------- CONTRATACAO E COTACAO (UC01, UC02, UC03) ----------------

    def("class", "Carga", [
        "ro descricao: String",
        "ro tipo: TipoCarga",
        "ro pesoKg: double",
        "ro volumeM3: double"
    ], []);

    def("class", "SolicitacaoTransporte", [
        "ro id: int",
        "ro origem: String",
        "ro destino: String",
        "ro dataSolicitacao: LocalDateTime",
        "ro dataColetaDesejada: LocalDate",
        "ro prazoEntrega: LocalDate",
        "ro observacoes: String",
        "ro status: StatusSolicitacao"
    ], [
        "+ getErrosValidacao(): List<String>",
        "+ validarDados(): boolean",
        "+ calcularPesoTotal(): double",
        "+ calcularVolumeTotal(): double",
        "+ gerarCotacao(estrategia: EstrategiaPrecificacao, distanciaKm: double): Cotacao",
        "+ marcarComoContratada(): void"
    ]);

    def("class", "Cotacao", [
        "ro id: int",
        "ro dataCotacao: LocalDateTime",
        "ro validade: LocalDate",
        "ro distanciaKm: double",
        "ro prazoEstimadoDias: int",
        "ro valorFrete: BigDecimal",
        "ro status: StatusCotacao"
    ], [
        "+ definirEstrategia(estrategia: EstrategiaPrecificacao): void",
        "+ calcularValor(): BigDecimal",
        "+ estaValida(): boolean",
        "+ aceitar(): void"
    ]);

    def("interface", "EstrategiaPrecificacao", [], [
        "+ calcular(solicitacao: SolicitacaoTransporte, distanciaKm: double): BigDecimal",
        "+ getNome(): String",
        "+ getCodigo(): String"
    ]);

    def("class", "PrecificacaoPorPeso", [
        "ro valorPorKg: BigDecimal",
        "ro pesoMinimoKg: double"
    ], [
        "+ calcular(solicitacao: SolicitacaoTransporte, distanciaKm: double): BigDecimal",
        "+ getNome(): String",
        "+ getCodigo(): String"
    ]);

    def("class", "PrecificacaoPorDistancia", [
        "ro valorPorKm: BigDecimal",
        "ro taxaFixa: BigDecimal"
    ], [
        "+ calcular(solicitacao: SolicitacaoTransporte, distanciaKm: double): BigDecimal",
        "+ getNome(): String",
        "+ getCodigo(): String"
    ]);

    def("class", "PrecificacaoPorVolume", [
        "ro valorPorM3: BigDecimal"
    ], [
        "+ calcular(solicitacao: SolicitacaoTransporte, distanciaKm: double): BigDecimal",
        "+ getNome(): String",
        "+ getCodigo(): String"
    ]);

    def("class", "Contrato", [
        "ro id: int",
        "ro numero: String",
        "ro dataContratacao: LocalDateTime",
        "ro valorAcordado: BigDecimal",
        "ro status: StatusContrato"
    ], [
        "+ confirmar(): void",
        "+ gerarOrdemTransporte(): OrdemTransporte"
    ]);

    // ---------------- PLANEJAMENTO E ALOCACAO (UC04, UC05) ----------------

    def("class", "OrdemTransporte", [
        "ro id: int",
        "ro numero: String",
        "ro dataPlanejada: LocalDate",
        "ro previsaoChegada: LocalDateTime",
        "ro status: StatusOrdemTransporte"
    ], [
        "+ planejar(): void",
        "+ calcularPrevisaoChegada(): LocalDateTime",
        "+ alocarRecursos(alocacao: Alocacao): void",
        "+ getCarga(): Carga"
    ]);

    def("class", "Rota", [
        "ro origem: String",
        "ro destino: String",
        "ro distanciaKm: double",
        "ro tempoEstimadoHoras: double"
    ], [
        "+ calcularPrevisaoChegada(saida: LocalDateTime): LocalDateTime"
    ]);

    def("class", "Alocacao", [
        "ro dataAlocacao: LocalDateTime",
        "ro ativa: boolean"
    ], [
        "+ validar(): boolean",
        "+ confirmar(): void"
    ]);

    // ---------------- FACTORY ----------------

    def("class", "PrecificacaoFactory", [], [
        "+ criar(codigo: String): EstrategiaPrecificacao",
        "+ criarTodas(): List<EstrategiaPrecificacao>"
    ]);

    def("class", "VeiculoFactory", [], [
        "+ criar(tipo: String, id: int, placa: String, modelo: String, capacidadeKg: double, capacidadeM3: double, status: StatusVeiculo, caracteristica: String): Veiculo"
    ]);

    // ---------------- ENUMERACOES ----------------

    def("enum", "StatusSolicitacao",
        ["ENVIADA", "COTADA", "CONTRATADA"]);

    def("enum", "StatusCotacao",
        ["PENDENTE", "ACEITA"]);

    def("enum", "StatusContrato",
        ["ATIVO", "EM_EXECUCAO"]);

    def("enum", "StatusOrdemTransporte",
        ["PLANEJADA", "RECURSOS_ALOCADOS"]);

    def("enum", "StatusVeiculo",
        ["DISPONIVEL", "ALOCADO", "EM_MANUTENCAO"]);

    def("enum", "CategoriaCnh",
        ["A", "B", "C", "D", "E"]);

    def("enum", "TipoCarga",
        ["GERAL", "REFRIGERADA", "PERIGOSA", "FRAGIL", "GRANEL"]);


    // ============================================================
    // 4. LAYOUT (linhas do diagrama, de cima para baixo)
    // ============================================================

    var rows = [
        // Factory e estrategias de precificacao
        ["PrecificacaoFactory", "EstrategiaPrecificacao", "VeiculoFactory"],
        ["PrecificacaoPorPeso", "PrecificacaoPorDistancia",
         "PrecificacaoPorVolume"],

        // Fluxo UC01 -> UC03 -> UC04
        ["EmpresaContratante", "SolicitacaoTransporte", "Carga", "Cotacao"],
        ["Contrato", "OrdemTransporte", "Rota", "Alocacao"],

        // Pessoas e frota (UC05)
        ["Pessoa", "Motorista", "Veiculo"],
        ["Caminhao", "Carreta", "Van"]
    ];

    // enumeracoes: ultimas linhas (8 por linha)
    var enumRow = [];
    for (var q = 0; q < defs.length; q++) {
        if (defs[q].kind == "enum") {
            enumRow.push(defs[q].name);
            if (enumRow.length == 8) {
                rows.push(enumRow);
                enumRow = [];
            }
        }
    }
    if (enumRow.length > 0) { rows.push(enumRow); }


    // ============================================================
    // 5. PACOTE (nome unico)
    // ============================================================

    var baseName = "Dominio Implementado - Transporte de Cargas";
    var packageName = baseName;
    var suffix = 2;
    var found = true;

    while (found) {

        found = false;

        var elements = project.getOwnedElements();

        for (var i = 0; i < elements.length; i++) {

            if (
                elements[i] instanceof IPackage &&
                elements[i].getName() == packageName
            ) {
                found = true;
                packageName = baseName + " " + suffix;
                suffix++;
                break;
            }
        }
    }


    // ============================================================
    // 6. TRANSACAO
    // ============================================================

    TransactionManager.beginTransaction();

    try {

        var pkg = basicEditor.createPackage(project, packageName);


        // ========================================================
        // 7. CRIAR CLASSES, INTERFACES E ENUMERACOES
        // ========================================================

        for (var a = 0; a < defs.length; a++) {

            var d = defs[a];
            var c = basicEditor.createClass(pkg, d.name);

            if (d.kind == "abstract") { c.setAbstract(true); }
            if (d.kind == "interface") { c.addStereotype("interface"); }
            if (d.kind == "enum") { c.addStereotype("enumeration"); }

            C[d.name] = c;
        }


        // ========================================================
        // 8. ATRIBUTOS E OPERACOES
        // ========================================================

        for (var b = 0; b < defs.length; b++) {

            var dd = defs[b];
            var cls = C[dd.name];

            if (dd.kind == "enum") {
                for (var l = 0; l < dd.attrs.length; l++) {
                    addLiteral(dd, cls, dd.attrs[l]);
                }
                continue;
            }

            var created = [];

            for (var x = 0; x < dd.attrs.length; x++) {
                created.push(addAttr(dd, cls, dd.attrs[x]));
            }

            for (var y = 0; y < dd.ops.length; y++) {
                addOp(dd, cls, dd.ops[y], dd.kind == "interface");
            }

            if (GERAR_GETTERS_SETTERS) {
                for (var g = 0; g < created.length; g++) {
                    var at = created[g];
                    var pre = (at.type == "boolean") ? "is" : "get";

                    addOp(dd, cls,
                        "+ " + pre + cap(at.name) + "(): " + at.type,
                        false);

                    if (!at.ro) {
                        addOp(dd, cls,
                            "+ set" + cap(at.name) + "(" + at.name +
                            ": " + at.type + "): void",
                            false);
                    }
                }
            }
        }


        // ========================================================
        // 9. HERANCA (GENERALIZACAO)
        // ========================================================

        gen("EmpresaContratante", "Pessoa");
        gen("Motorista", "Pessoa");

        gen("Caminhao", "Veiculo");
        gen("Carreta", "Veiculo");
        gen("Van", "Veiculo");


        // ========================================================
        // 10. REALIZACAO DE INTERFACE
        // ========================================================

        real("PrecificacaoPorPeso", "EstrategiaPrecificacao");
        real("PrecificacaoPorDistancia", "EstrategiaPrecificacao");
        real("PrecificacaoPorVolume", "EstrategiaPrecificacao");


        // ========================================================
        // 11. ASSOCIACOES, COMPOSICOES E DEPENDENCIAS
        //     rel(tipo, A, B, nome, multA, multB, papelA, papelB)
        //     comp: losango no lado de A (A e o "todo")
        // ========================================================

        // UC01 - Solicitar transporte
        rel("assoc", "EmpresaContratante", "SolicitacaoTransporte",
            "solicita", "1", "0..*", "solicitante", "solicitacoes");
        rel("comp", "SolicitacaoTransporte", "Carga",
            "contem", "1", "1", "", "carga");

        // UC02 - Cotar transporte
        rel("assoc", "SolicitacaoTransporte", "Cotacao",
            "origina", "1", "0..*", "", "cotacoes");
        rel("assoc", "Cotacao", "EstrategiaPrecificacao",
            "usa", "0..*", "1", "", "estrategia");

        // UC03 - Confirmar contratacao
        rel("assoc", "Cotacao", "Contrato",
            "origina", "1", "0..1", "", "contrato");

        // UC04 - Planejar operacao
        rel("assoc", "Contrato", "OrdemTransporte",
            "gera", "1", "1", "", "ordem");
        rel("comp", "OrdemTransporte", "Rota",
            "segue", "1", "1", "", "rota");

        // UC05 - Alocar recursos
        rel("comp", "OrdemTransporte", "Alocacao",
            "possui", "1", "0..1", "", "alocacao");
        rel("assoc", "Alocacao", "Veiculo",
            "utiliza", "0..*", "1", "", "veiculo");
        rel("assoc", "Alocacao", "Motorista",
            "designa", "0..*", "1", "", "motorista");

        // Factory (as fabricas "criam" os tipos abstratos/interface)
        dep("PrecificacaoFactory", "EstrategiaPrecificacao", "cria");
        dep("VeiculoFactory", "Veiculo", "cria");


        // ========================================================
        // 12. CRIAR DIAGRAMA E POSICIONAR AS CLASSES
        // ========================================================

        var diagram = classDiagramEditor.createClassDiagram(
            pkg,
            "Diagrama de Classes de Dominio - Implementacao"
        );

        var N = {};
        var dimOf = {};
        var used = {};

        for (var s = 0; s < defs.length; s++) {

            var df = defs[s];

            N[df.name] = classDiagramEditor.createNodePresentation(
                C[df.name],
                new Point2D.Double(0, 0)
            );

            var estW = Math.max(170, 6.6 * df.maxLen + 30);
            var estH = 34 + 17 * df.lines;
            var realW = 0;
            var realH = 0;

            try {
                realW = N[df.name].getWidth();
                realH = N[df.name].getHeight();
            } catch (eDim) { }

            dimOf[df.name] = {
                w: Math.max(estW, realW),
                h: Math.max(estH, realH)
            };
        }

        // validar o layout (todas as classes em exatamente uma linha)
        for (var r0 = 0; r0 < rows.length; r0++) {
            for (var c0 = 0; c0 < rows[r0].length; c0++) {
                var nm = rows[r0][c0];
                if (!N[nm]) { throw "Layout referencia classe inexistente: " + nm; }
                if (used[nm]) { throw "Classe repetida no layout: " + nm; }
                used[nm] = true;
            }
        }
        for (var s2 = 0; s2 < defs.length; s2++) {
            if (!used[defs[s2].name]) {
                throw "Classe fora do layout: " + defs[s2].name;
            }
        }

        var GAP_X = 50;
        var GAP_Y = 80;
        var MARGIN = 40;

        var rowW = [];
        var rowH = [];
        var maxW = 0;

        for (var r1 = 0; r1 < rows.length; r1++) {
            var wSum = 0;
            var hMax = 0;
            for (var c1 = 0; c1 < rows[r1].length; c1++) {
                var dm = dimOf[rows[r1][c1]];
                wSum += dm.w + (c1 > 0 ? GAP_X : 0);
                if (dm.h > hMax) { hMax = dm.h; }
            }
            rowW.push(wSum);
            rowH.push(hMax);
            if (wSum > maxW) { maxW = wSum; }
        }

        var posY = MARGIN;

        for (var r2 = 0; r2 < rows.length; r2++) {
            var posX = MARGIN + (maxW - rowW[r2]) / 2;
            for (var c2 = 0; c2 < rows[r2].length; c2++) {
                var nm2 = rows[r2][c2];
                N[nm2].setLocation(new Point2D.Double(posX, posY));
                posX += dimOf[nm2].w + GAP_X;
            }
            posY += rowH[r2] + GAP_Y;
        }


        // ========================================================
        // 13. EXIBIR OS RELACIONAMENTOS NO DIAGRAMA
        // ========================================================

        for (var k = 0; k < relLinks.length; k++) {

            var lk = relLinks[k];

            try {
                classDiagramEditor.createLinkPresentation(
                    lk.model,
                    N[lk.s],
                    N[lk.t]
                );
            } catch (eLink) {
                if (lk.optional) {
                    print("AVISO: dependencia " + lk.s + " -> " + lk.t +
                        " existe no modelo, mas nao foi desenhada.");
                } else {
                    throw eLink;
                }
            }
        }


        // ========================================================
        // 14. FINALIZAR
        // ========================================================

        TransactionManager.endTransaction();

        var nClasses = 0, nAbstract = 0, nInterface = 0, nEnum = 0;
        for (var z = 0; z < defs.length; z++) {
            if (defs[z].kind == "class") { nClasses++; }
            else if (defs[z].kind == "abstract") { nAbstract++; }
            else if (defs[z].kind == "interface") { nInterface++; }
            else { nEnum++; }
        }

        print("==========================================");
        print("DIAGRAMA DE CLASSES CRIADO COM SUCESSO");
        print("==========================================");
        print("Classes concretas: " + nClasses);
        print("Classes abstratas: " + nAbstract);
        print("Interfaces: " + nInterface);
        print("Enumeracoes: " + nEnum);
        print("Relacionamentos: " + relLinks.length);
        print("==========================================");

    } catch (e) {

        TransactionManager.abortTransaction();

        print("ERRO AO CRIAR O DIAGRAMA:");
        print(e);

        throw e;
    }


    // ============================================================
    // 15. ABRIR DIAGRAMA
    // ============================================================

    if (typeof diagram !== "undefined" && diagram) {
        var viewManager =
            astah.getViewManager().getDiagramViewManager();

        viewManager.open(diagram);
    }

}
