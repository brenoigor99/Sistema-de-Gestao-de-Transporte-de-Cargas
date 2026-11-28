package main;

import java.time.LocalDate;

import factory.VeiculoFactory;
import model.CategoriaCnh;
import model.EmpresaContratante;
import model.Motorista;
import model.StatusVeiculo;
import repository.EmpresaRepository;
import repository.MotoristaRepository;
import repository.VeiculoRepository;

/**
 * Cadastros de apoio (empresas, motoristas e frota). Os casos de uso escolhidos dependem deles,
 * mas o cadastro em si não faz parte do escopo; por isso são carregados apenas na primeira execução.
 */
final class DadosIniciais {

    private DadosIniciais() {
    }

    static void carregarSeVazio(EmpresaRepository empresas, MotoristaRepository motoristas,
                                VeiculoRepository veiculos) {
        if (empresas.listarTodas().isEmpty()) {
            empresas.salvar(new EmpresaContratante(0, "Aurora Alimentos", "12.345.678/0001-90",
                    "contato@aurora.com.br", "(84) 3000-1000", "Aurora Alimentos Ltda"));
            empresas.salvar(new EmpresaContratante(0, "Casa Nova Móveis", "98.765.432/0001-10",
                    "logistica@casanova.com.br", "(84) 3000-2000", "Casa Nova Comércio de Móveis S.A."));
        }
        if (motoristas.listarTodos().isEmpty()) {
            motoristas.salvar(new Motorista(0, "João Silva", "111.111.111-11", "joao@transp.com", "(84) 99999-0001",
                    "00000000001", CategoriaCnh.E, LocalDate.of(2031, 3, 15), true));
            motoristas.salvar(new Motorista(0, "Maria Souza", "222.222.222-22", "maria@transp.com", "(84) 99999-0002",
                    "00000000002", CategoriaCnh.C, LocalDate.of(2030, 8, 1), true));
            motoristas.salvar(new Motorista(0, "Carlos Lima", "333.333.333-33", "carlos@transp.com", "(84) 99999-0003",
                    "00000000003", CategoriaCnh.B, LocalDate.of(2029, 11, 30), true));
            motoristas.salvar(new Motorista(0, "Pedro Alves", "444.444.444-44", "pedro@transp.com", "(84) 99999-0004",
                    "00000000004", CategoriaCnh.E, LocalDate.of(2024, 2, 1), true)); // CNH vencida
        }
        if (veiculos.listarTodos().isEmpty()) {
            veiculos.salvar(VeiculoFactory.criar("CAMINHAO", 0, "ABC1D23", "Mercedes Atego", 8000, 40,
                    StatusVeiculo.DISPONIVEL, "BAU"));
            veiculos.salvar(VeiculoFactory.criar("CARRETA", 0, "DEF4G56", "Randon Refrigerada", 27000, 80,
                    StatusVeiculo.DISPONIVEL, "REFRIGERADO"));
            veiculos.salvar(VeiculoFactory.criar("VAN", 0, "GHI7J89", "Fiat Ducato", 1500, 11,
                    StatusVeiculo.DISPONIVEL, "SECA"));
            veiculos.salvar(VeiculoFactory.criar("VAN", 0, "KLM0N12", "Renault Master Frigorífica", 1200, 9,
                    StatusVeiculo.DISPONIVEL, "REFRIGERADA"));
            veiculos.salvar(VeiculoFactory.criar("CAMINHAO", 0, "OPQ3R45", "VW Delivery", 6000, 30,
                    StatusVeiculo.EM_MANUTENCAO, "BAU"));
        }
    }
}
