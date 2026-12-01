
package dao;

import database.Conexao;
import model.Eleitor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class EleitorDAO {

    // Busca um eleitor pelo CPF ou titulo
    public Eleitor buscarPorCpfTitulo(String cpfTitulo) {

        String sql = "SELECT * FROM eleitor WHERE cpf_titulo = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, cpfTitulo);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {

                    Eleitor eleitor = new Eleitor(
                        resultado.getInt("id_eleitor"),
                        resultado.getString("nome"),
                        resultado.getString("cpf_titulo"),
                        resultado.getString("zona"),
                        resultado.getString("secao"),
                        resultado.getBoolean("status_voto")
                    );

                    return eleitor;
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar eleitor: " + e.getMessage());
        }

        return null;
    }

    // Atualiza o status do eleitor após votar
    public boolean atualizarStatusVoto(int idEleitor) {

        String sql = "UPDATE eleitor SET status_voto = TRUE "
                   + "WHERE id_eleitor = ? AND status_voto = FALSE";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleitor);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar eleitor: " + e.getMessage());
            return false;
        }
    }
    
    
    public ArrayList<Eleitor> listarTodos() {

        ArrayList<Eleitor> lista = new ArrayList<>();

        String sql = "SELECT * FROM eleitor ORDER BY id_eleitor";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Eleitor eleitor = new Eleitor(
                        rs.getInt("id_eleitor"),
                        rs.getString("nome"),
                        rs.getString("cpf_titulo"),
                        rs.getString("zona"),
                        rs.getString("secao"),
                        rs.getBoolean("status_voto")
                );

                lista.add(eleitor);
            }

        } catch (SQLException e) {

            System.out.println("Erro ao listar eleitores: " + e.getMessage());
        }

        return lista;
    }
    
    
    
}
