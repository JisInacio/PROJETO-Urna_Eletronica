
package dao;

import database.Conexao;
import model.Eleicao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EleicaoDAO {

    // Busca uma eleicao pelo ID
    public Eleicao buscarPorId(int idEleicao) {

        String sql = "SELECT * FROM eleicao WHERE id_eleicao = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {

                    return new Eleicao(
                        resultado.getInt("id_eleicao"),
                        resultado.getString("descricao"),
                        resultado.getString("status"),
                        resultado.getString("data_inicio"),
                        resultado.getString("data_fim")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar eleicao: " + e.getMessage());
        }

        return null;
    }

    // Verifica se a eleicao esta aberta
    public boolean verificarEleicaoAberta(int idEleicao) {

        String sql = "SELECT status FROM eleicao "
                   + "WHERE id_eleicao = ? AND status = 'ABERTA'";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);

            try (ResultSet resultado = stmt.executeQuery()) {
                return resultado.next();
            }

        } catch (SQLException e) {
            System.out.println("Erro ao verificar eleicao: " + e.getMessage());
            return false;
        }
    }

    // Atualiza o status da eleicao
    public boolean atualizarStatus(int idEleicao, String status) {

        String sql = "UPDATE eleicao SET status = ? "
                   + "WHERE id_eleicao = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, idEleicao);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar eleicao: " + e.getMessage());
            return false;
        }
    }
    
    // Encerra a eleição e registra a data e hora do encerramento
    public boolean encerrarEleicao(int idEleicao) {

        String sql = "UPDATE eleicao "
                + "SET status = 'ENCERRADA', data_fim = NOW() "
                + "WHERE id_eleicao = ? AND status = 'ABERTA'";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao encerrar eleição: " + e.getMessage());
            return false;
        }
    }
    
    // Verifica se a eleição foi encerrada e possui pelo menos um voto
    public boolean verificarRelatorioDisponivel(int idEleicao) {

        String sql = "SELECT COUNT(*) "
                + "FROM eleicao e "
                + "WHERE e.id_eleicao = ? "
                + "AND e.status = 'ENCERRADA' "
                + "AND EXISTS ("
                + "    SELECT 1 FROM voto v "
                + "    WHERE v.id_eleicao = e.id_eleicao"
                + ")";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao verificar disponibilidade do relatório: "
                    + e.getMessage());
        }

        return false;
    }
}
