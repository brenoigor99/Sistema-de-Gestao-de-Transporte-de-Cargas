package main;

import database.ConexaoSQLite;
import database.InicializadorBanco;
import exception.PersistenciaException;
import repository.ContratoRepository;
import repository.CotacaoRepository;
import repository.EmpresaRepository;
import repository.MotoristaRepository;
import repository.OrdemTransporteRepository;
import repository.SolicitacaoRepository;
import repository.VeiculoRepository;
import service.AlocacaoService;
import service.ContratoService;
import service.OrdemTransporteService;
import service.SolicitacaoService;

public class Main {

    public static void main(String[] args) {
        try {
            InicializadorBanco.inicializar();

            EmpresaRepository empresaRepo = new EmpresaRepository();
            MotoristaRepository motoristaRepo = new MotoristaRepository();
            VeiculoRepository veiculoRepo = new VeiculoRepository();
            SolicitacaoRepository solicitacaoRepo = new SolicitacaoRepository(empresaRepo);
            CotacaoRepository cotacaoRepo = new CotacaoRepository(solicitacaoRepo);
            ContratoRepository contratoRepo = new ContratoRepository(cotacaoRepo);
            OrdemTransporteRepository ordemRepo = new OrdemTransporteRepository(contratoRepo);

            DadosIniciais.carregarSeVazio(empresaRepo, motoristaRepo, veiculoRepo);

            MenuConsole menu = new MenuConsole(
                    new SolicitacaoService(empresaRepo, solicitacaoRepo, cotacaoRepo),
                    new ContratoService(cotacaoRepo, contratoRepo, solicitacaoRepo),
                    new OrdemTransporteService(contratoRepo, ordemRepo),
                    new AlocacaoService(ordemRepo, veiculoRepo, motoristaRepo));
            menu.executar();
        } catch (PersistenciaException e) {
            System.err.println("Erro de banco de dados: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Causa: " + e.getCause().getMessage());
            }
        } finally {
            ConexaoSQLite.fechar();
        }
    }
}
