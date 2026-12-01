package dao;

import database.Conexao;
import model.Voto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class VotoDAO {

    // Registra o voto junto do eleitor (o banco exige id_eleitor).
    public boolean registrarVoto(Voto voto, int idEleitor) {

        String sql = "INSERT INTO voto "
                + "(id_eleitor, id_eleicao, id_cargo, numero_votado, "
                + "tipo_voto, data_hora, regiao) "
                + "VALUES (?, ?, ?, ?, ?, NOW(), ?)";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleitor);
            stmt.setInt(2, voto.getId_eleicao());
            stmt.setInt(3, voto.getId_cargo());
            stmt.setString(4, voto.getNumero_votado());
            stmt.setString(5, voto.getTipo_voto());
            stmt.setString(6, voto.getRegiao());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao registrar voto: " + e.getMessage());
            return false;
        }
    }


    // Verifica se existe uma eleição aberta e retorna seu ID.
    public int buscarEleicaoAberta() {

        String sql = "SELECT id_eleicao FROM eleicao "
                + "WHERE status = 'ABERTA' LIMIT 1";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("id_eleicao");
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar eleição aberta: " + e.getMessage());
        }

        return -1;
    }

    // Verifica a senha de um administrador cadastrado.
    public boolean verificarSenhaAdmin(String senha) {

        String sql = "SELECT id_usuario FROM usuario "
                + "WHERE perfil = 'ADMIN' AND senha = ?";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, senha);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            System.out.println("Erro ao verificar administrador: " + e.getMessage());
            return false;
        }
    }

    // Lista todos os votos.
    public ArrayList<Voto> listarTodos() throws SQLException {

        ArrayList<Voto> lista = new ArrayList<>();

        String sql = "SELECT * FROM voto ORDER BY id_voto";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Voto voto = new Voto(
                        rs.getInt("id_voto"),
                        rs.getInt("id_eleicao"),
                        rs.getInt("id_cargo"),
                        rs.getString("numero_votado"),
                        rs.getString("tipo_voto"),
                        rs.getString("data_hora"),
                        rs.getString("regiao")
                );

                lista.add(voto);
            }
        }

        return lista;
    }

    // Conta os votos válidos de determinado candidato.
    public int contarVotosPorCandidato(
            int idEleicao, int idCargo, String numero) {

        String sql = "SELECT COUNT(*) AS total FROM voto "
                + "WHERE id_eleicao = ? "
                + "AND id_cargo = ? "
                + "AND numero_votado = ? "
                + "AND tipo_voto = 'VALIDO'";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);
            stmt.setInt(2, idCargo);
            stmt.setString(3, numero);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao contar votos: " + e.getMessage());
        }

        return 0;
    }

    // Conta todos os votos de uma eleição.
    public int contarVotos(int idEleicao) {

        String sql = "SELECT COUNT(*) AS total FROM voto "
                + "WHERE id_eleicao = ?";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao contar votos: " + e.getMessage());
        }

        return 0;
    }
    
    // Conta os eleitores cadastrados para definir o limite da simulação.
    public int contarEleitoresCadastrados() {

        String sql = "SELECT COUNT(*) AS total FROM eleitor";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            System.out.println("Erro ao contar eleitores: " + e.getMessage());
        }

        return 0;
    }
}
