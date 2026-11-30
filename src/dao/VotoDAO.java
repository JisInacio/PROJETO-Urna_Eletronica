
package dao;

import database.Conexao;
import model.Voto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class VotoDAO {

    // Registra um voto no banco de dados
    public boolean registrarVoto(Voto voto) {

        String sql = "INSERT INTO voto "
                   + "(id_voto, id_eleicao, id_cargo, numero_votado, "
                   + "tipo_voto, data_hora, regiao) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, voto.getId_voto());
            stmt.setInt(2, voto.getId_eleicao());
            stmt.setInt(3, voto.getId_cargo());
            stmt.setString(4, voto.getNumero_votado());
            stmt.setString(5, voto.getTipo_voto());
            stmt.setString(6, voto.getData_hora());
            stmt.setString(7, voto.getRegiao());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao registrar voto: " + e.getMessage());
            return false;
        }
    }

    // Lista todos os votos registrados
    public ArrayList<Voto> listarTodos() {

        ArrayList<Voto> listaVotos = new ArrayList<>();

        String sql = "SELECT * FROM voto";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {

                Voto voto = new Voto(
                    resultado.getInt("id_voto"),
                    resultado.getInt("id_eleicao"),
                    resultado.getInt("id_cargo"),
                    resultado.getString("numero_votado"),
                    resultado.getString("tipo_voto"),
                    resultado.getString("data_hora"),
                    resultado.getString("regiao")
                );

                listaVotos.add(voto);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar votos: " + e.getMessage());
        }

        return listaVotos;
    }

    // Conta os votos válidos de um candidato
    public int contarVotosPorCandidato(int idEleicao, int idCargo, String numero) {

        String sql = "SELECT COUNT(*) FROM voto "
                   + "WHERE id_eleicao = ? AND id_cargo = ? "
                   + "AND numero_votado = ? AND tipo_voto = 'VALIDO'";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);
            stmt.setInt(2, idCargo);
            stmt.setString(3, numero);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao contar votos: " + e.getMessage());
        }

        return 0;
    }
}
