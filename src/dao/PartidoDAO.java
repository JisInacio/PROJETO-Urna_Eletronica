
package dao;

import database.Conexao;
import model.Partido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PartidoDAO {

    public Partido buscarPorId(int idPartido) {

        String sql = "SELECT * FROM partido WHERE id_partido = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idPartido);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return new Partido(
                        resultado.getInt("id_partido"),
                        resultado.getInt("numero_partido"),
                        resultado.getString("sigla"),
                        resultado.getString("nome_partido")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar partido: " + e.getMessage());
        }

        return null;
    }

    public Partido buscarPorNumero(int numeroPartido) {

        String sql = "SELECT * FROM partido WHERE numero_partido = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, numeroPartido);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return new Partido(
                        resultado.getInt("id_partido"),
                        resultado.getInt("numero_partido"),
                        resultado.getString("sigla"),
                        resultado.getString("nome_partido")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar partido: " + e.getMessage());
        }

        return null;
    }

    public ArrayList<Partido> listarTodos() throws SQLException{

        ArrayList<Partido> listaPartidos = new ArrayList<>();

        String sql = "SELECT * FROM partido ORDER BY numero_partido";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {

                Partido partido = new Partido(
                    resultado.getInt("id_partido"),
                    resultado.getInt("numero_partido"),
                    resultado.getString("sigla"),
                    resultado.getString("nome_partido")
                );

                listaPartidos.add(partido);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar partidos: " + e.getMessage());
        }

        return listaPartidos;
    }

    public boolean cadastrar(Partido partido) {

        String sql = "INSERT INTO partido "
                   + "(id_partido, sigla, nome_partido, numero_partido) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, partido.getId_partido());
            stmt.setString(2, partido.getSigla());
            stmt.setString(3, partido.getNome_partido());
            stmt.setInt(4, partido.getNumero_partido());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar partido: " + e.getMessage());
            return false;
        }
    }

    public boolean atualizar(Partido partido) {

        String sql = "UPDATE partido SET sigla = ?, "
                   + "nome_partido = ?, numero_partido = ? "
                   + "WHERE id_partido = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, partido.getSigla());
            stmt.setString(2, partido.getNome_partido());
            stmt.setInt(3, partido.getNumero_partido());
            stmt.setInt(4, partido.getId_partido());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar partido: " + e.getMessage());
            return false;
        }
    }
    
    // Conta a quantidade de partidos cadastrados.
    public int contarPartidos() throws SQLException {

        String sql = "SELECT COUNT(*) AS quantidade FROM partido";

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
