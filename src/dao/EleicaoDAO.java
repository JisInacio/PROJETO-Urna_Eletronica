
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
}
