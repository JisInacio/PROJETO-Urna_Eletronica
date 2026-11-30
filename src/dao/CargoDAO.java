
package dao;

import database.Conexao;
import model.Cargo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CargoDAO {

    // Lista todos os cargos na ordem de votacao
    public ArrayList<Cargo> listarTodos() throws SQLException{

        ArrayList<Cargo> listaCargos = new ArrayList<>();

        String sql = "SELECT * FROM cargo ORDER BY ordem_votacao";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {

                Cargo cargo = new Cargo(
                    resultado.getInt("id_cargo"),
                    resultado.getInt("qtd_digitos"),
                    resultado.getInt("ordem_votacao"),
                    resultado.getString("nome_cargo")
                );

                listaCargos.add(cargo);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar cargos: " + e.getMessage());
        }

        return listaCargos;
    }

    // Busca um cargo pelo ID
    public Cargo buscarPorId(int idCargo) {

        String sql = "SELECT * FROM cargo WHERE id_cargo = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCargo);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {

                    return new Cargo(
                        resultado.getInt("id_cargo"),
                        resultado.getInt("qtd_digitos"),
                        resultado.getInt("ordem_votacao"),
                        resultado.getString("nome_cargo")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar cargo: " + e.getMessage());
        }

        return null;
    }
    
    // Conta a quantidade de cargos cadastrados.
    public int contarCargos() throws SQLException {

        String sql = "SELECT COUNT(*) AS quantidade FROM cargo";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("quantidade");
            }
        }

        return 0;
    }
}
