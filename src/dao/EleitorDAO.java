package dao;

import database.Conexao;
import model.Eleitor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class EleitorDAO {

    // Busca um eleitor pelo CPF ou título
    public Eleitor buscarPorCpfTitulo(String cpfTitulo) {

        String sql = "SELECT * FROM eleitor WHERE cpf_titulo = ?";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, cpfTitulo);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {

                    return new Eleitor(
                            resultado.getInt("id_eleitor"),
                            resultado.getString("nome"),
                            resultado.getString("cpf_titulo"),
                            resultado.getString("zona"),
                            resultado.getString("secao"),
                            resultado.getBoolean("status_voto")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar eleitor: " + e.getMessage());
        }

        return null;
    }

    // Garante que todos os eleitores cadastrados estejam vinculados à
    // eleição (tabela eleitor_eleicao). O voto exige esse vínculo.
    // Quem já estava vinculado é ignorado.
    public void vincularEleitoresNaEleicao(int idEleicao) throws SQLException {

        String sql = "INSERT IGNORE INTO eleitor_eleicao "
                + "(id_eleitor, id_eleicao) "
                + "SELECT id_eleitor, ? FROM eleitor";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);
            stmt.executeUpdate();
        }
    }

    // Lista os eleitores indicando se já votaram NESTA eleição.
    // "Já votou" = existe voto dele nesta eleição. Por isso uma eleição
    // nova começa com todos liberados, sem precisar zerar nada.
    public ArrayList<Eleitor> listarParaEleicao(int idEleicao)
            throws SQLException {

        ArrayList<Eleitor> lista = new ArrayList<>();

        String sql = "SELECT e.id_eleitor, e.nome, e.cpf_titulo, "
                + "e.zona, e.secao, "
                + "EXISTS (SELECT 1 FROM voto v "
                + "WHERE v.id_eleitor = e.id_eleitor "
                + "AND v.id_eleicao = ?) AS ja_votou "
                + "FROM eleitor e "
                + "ORDER BY e.id_eleitor";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    lista.add(new Eleitor(
                            rs.getInt("id_eleitor"),
                            rs.getString("nome"),
                            rs.getString("cpf_titulo"),
                            rs.getString("zona"),
                            rs.getString("secao"),
                            rs.getBoolean("ja_votou")
                    ));
                }
            }
        }

        return lista;
    }
}
