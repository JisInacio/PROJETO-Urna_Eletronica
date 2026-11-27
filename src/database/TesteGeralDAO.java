
package database;

import dao.*;
import model.*;

public class TesteGeralDAO {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("       TESTE GERAL DOS DAOs");
        System.out.println("================================");

        // TESTE DE CONEXAO
        try {
            Conexao.getConexao().close();
            System.out.println("\n[OK] Conexao com o banco de dados");
        } catch (Exception e) {
            System.out.println("\n[ERRO] Conexao: " + e.getMessage());
            return;
        }

        // TESTE ELEITORDAO
        try {
            EleitorDAO eleitorDAO = new EleitorDAO();
            Eleitor eleitor = eleitorDAO.buscarPorCpfTitulo("12345678900");

            if (eleitor != null) {
                System.out.println("[OK] EleitorDAO - " + eleitor.getNome());
            } else {
                System.out.println("[ERRO] EleitorDAO - Eleitor nao encontrado");
            }
        } catch (Exception e) {
            System.out.println("[ERRO] EleitorDAO: " + e.getMessage());
        }

        // TESTE ELEICAODAO
        try {
            EleicaoDAO eleicaoDAO = new EleicaoDAO();
            Eleicao eleicao = eleicaoDAO.buscarPorId(1);

            if (eleicao != null) {
                System.out.println("[OK] EleicaoDAO - " + eleicao.getDescricao());
            } else {
                System.out.println("[ERRO] EleicaoDAO - Eleicao nao encontrada");
            }
        } catch (Exception e) {
            System.out.println("[ERRO] EleicaoDAO: " + e.getMessage());
        }

        // TESTE CARGODAO
        try {
            CargoDAO cargoDAO = new CargoDAO();

            if (!cargoDAO.listarTodos().isEmpty()) {
                System.out.println("[OK] CargoDAO - Cargos encontrados");
            } else {
                System.out.println("[ERRO] CargoDAO - Nenhum cargo encontrado");
            }
        } catch (Exception e) {
            System.out.println("[ERRO] CargoDAO: " + e.getMessage());
        }

        // TESTE CANDIDATODAO
        try {
            CandidatoDAO candidatoDAO = new CandidatoDAO();

            if (!candidatoDAO.listarTodos().isEmpty()) {
                System.out.println("[OK] CandidatoDAO - Candidatos encontrados");
            } else {
                System.out.println("[ERRO] CandidatoDAO - Nenhum candidato encontrado");
            }
        } catch (Exception e) {
            System.out.println("[ERRO] CandidatoDAO: " + e.getMessage());
        }

        // TESTE PARTIDODAO
        try {
            PartidoDAO partidoDAO = new PartidoDAO();

            if (!partidoDAO.listarTodos().isEmpty()) {
                System.out.println("[OK] PartidoDAO - Partidos encontrados");
            } else {
                System.out.println("[ERRO] PartidoDAO - Nenhum partido encontrado");
            }
        } catch (Exception e) {
            System.out.println("[ERRO] PartidoDAO: " + e.getMessage());
        }

        // TESTE USUARIODAO
        try {
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            Usuario usuario = usuarioDAO.buscarPorLogin("admin");

            if (usuario != null) {
                System.out.println("[OK] UsuarioDAO - Usuario encontrado");
            } else {
                System.out.println("[ERRO] UsuarioDAO - Usuario nao encontrado");
            }
        } catch (Exception e) {
            System.out.println("[ERRO] UsuarioDAO: " + e.getMessage());
        }

        // TESTE VOTODAO
        try {
            VotoDAO votoDAO = new VotoDAO();

            if (votoDAO.listarTodos() != null) {
                System.out.println("[OK] VotoDAO - Consulta executada");
            } else {
                System.out.println("[ERRO] VotoDAO - Falha na consulta");
            }
        } catch (Exception e) {
            System.out.println("[ERRO] VotoDAO: " + e.getMessage());
        }

        System.out.println("\n================================");
        System.out.println("       FIM DOS TESTES");
        System.out.println("================================");
    }
}
