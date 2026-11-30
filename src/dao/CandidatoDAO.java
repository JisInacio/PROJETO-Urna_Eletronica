
package dao;

import database.Conexao;
import model.Candidato;
import model.Vice;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CandidatoDAO {

    // Monta um objeto Candidato a partir dos dados do banco
    private Candidato montarCandidato(ResultSet rs) throws SQLException {

        String nomeVice = rs.getString("nome_vice");
        String caminhoFotoVice = rs.getString("caminho_foto_vice");

        Vice vice = null;

        if (nomeVice != null || caminhoFotoVice != null) {
            vice = new Vice(nomeVice, caminhoFotoVice);
        }

        return new Candidato(
                rs.getInt("id_candidato"),
                rs.getString("numero"),
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getInt("id_partido"),
                rs.getInt("id_cargo"),
                rs.getString("caminho_foto"),
                vice,
                rs.getBoolean("ativo")
        );
    }

    // Busca candidato pelo número e cargo
    public Candidato buscarPorNumero(String numero, int idCargo) throws SQLException {

        String sql = "SELECT * FROM candidato "
                + "WHERE numero = ? AND id_cargo = ? AND ativo = TRUE";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, numero);
            stmt.setInt(2, idCargo);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return montarCandidato(rs);
                }
            }
        }

        return null;
    }
    
    // Verifica se já existe um candidato com esse número
    public boolean numeroJaCadastrado(String numero) throws SQLException {

        String sql = "SELECT id_candidato FROM candidato WHERE numero = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, numero);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }
    
    // Verifica se já existe um candidato com esse CPF
    public boolean cpfJaCadastrado(String cpf) throws SQLException {

        String sql = "SELECT id_candidato FROM candidato WHERE cpf = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, cpf);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Lista todos os candidatos
    public ArrayList<Candidato> listarTodos() throws SQLException {

        ArrayList<Candidato> lista = new ArrayList<>();

        String sql = "SELECT * FROM candidato";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(montarCandidato(rs));
            }
        }

        return lista;
    }

    // Cadastra um candidato
    public void cadastrar(Candidato candidato) throws SQLException {

        String sql = "INSERT INTO candidato "
                + "(id_candidato, numero, nome, cpf, id_partido, "
                + "id_cargo, caminho_foto, nome_vice, "
                + "caminho_foto_vice, ativo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, candidato.getId_candidato());
            stmt.setString(2, candidato.getNumero());
            stmt.setString(3, candidato.getNome());
            stmt.setString(4, candidato.getCpf());
            stmt.setInt(5, candidato.getId_partido());
            stmt.setInt(6, candidato.getId_cargo());
            stmt.setString(7, candidato.getCaminho_foto());

            if (candidato.getVice() != null) {
                stmt.setString(8, candidato.getVice().getNome());
                stmt.setString(9, candidato.getVice().getCaminho_foto());
            } else {
                stmt.setString(8, null);
                stmt.setString(9, null);
            }

            stmt.setBoolean(10, candidato.isAtivo());

            stmt.executeUpdate();
        }
    }

    // Atualiza os dados de um candidato
    public void atualizar(Candidato candidato) throws SQLException {

        String sql = "UPDATE candidato SET "
                + "numero = ?, nome = ?, cpf = ?, id_partido = ?, "
                + "id_cargo = ?, caminho_foto = ?, nome_vice = ?, "
                + "caminho_foto_vice = ?, ativo = ? "
                + "WHERE id_candidato = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, candidato.getNumero());
            stmt.setString(2, candidato.getNome());
            stmt.setString(3, candidato.getCpf());
            stmt.setInt(4, candidato.getId_partido());
            stmt.setInt(5, candidato.getId_cargo());
            stmt.setString(6, candidato.getCaminho_foto());

            if (candidato.getVice() != null) {
                stmt.setString(7, candidato.getVice().getNome());
                stmt.setString(8, candidato.getVice().getCaminho_foto());
            } else {
                stmt.setString(7, null);
                stmt.setString(8, null);
            }

            stmt.setBoolean(9, candidato.isAtivo());
            stmt.setInt(10, candidato.getId_candidato());

            stmt.executeUpdate();
        }
    }

    // Desativa um candidato
    public void desativar(int idCandidato) throws SQLException {

        String sql = "UPDATE candidato SET ativo = FALSE "
                + "WHERE id_candidato = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCandidato);
            stmt.executeUpdate();
        }
    }
    
    public int proximoId() throws SQLException {

    String sql = "SELECT COALESCE(MAX(id_candidato), 0) + 1 AS proximo_id FROM candidato";

    try (Connection conexao = Conexao.getConexao();
         PreparedStatement stmt = conexao.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {

        if (rs.next()) {
            return rs.getInt("proximo_id");
        }
    }

        return 1;
    }
    
    // Conta os candidatos que estão ativos.
    public int contarCandidatosAtivos() throws SQLException {

        String sql = "SELECT COUNT(*) AS quantidade "
                   + "FROM candidato WHERE ativo = TRUE";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("quantidade");
            }
        }

        return 0;
    }

    // Conta os candidatos ativos que possuem vice cadastrado.
    public int contarCandidatosComVice() throws SQLException {

        String sql = "SELECT COUNT(*) AS quantidade "
                   + "FROM candidato "
                   + "WHERE ativo = TRUE "
                   + "AND (nome_vice IS NOT NULL "
                   + "OR caminho_foto_vice IS NOT NULL)";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("quantidade");
            }
        }

        return 0;
    }
    
    // Lista os cargos para preencher o filtro.
    public ArrayList<String> listarCargosParaFiltro() throws SQLException {

        ArrayList<String> lista = new ArrayList<>();

        String sql = "SELECT DISTINCT ca.nome_cargo "
                + "FROM cargo ca "
                + "INNER JOIN candidato c ON c.id_cargo = ca.id_cargo "
                + "ORDER BY ca.nome_cargo";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(rs.getString("nome_cargo"));
            }
        }

        return lista;
    }

// Lista os partidos para preencher o filtro.
    public ArrayList<String> listarPartidosParaFiltro() throws SQLException {

        ArrayList<String> lista = new ArrayList<>();

        String sql = "SELECT DISTINCT p.sigla, p.nome_partido "
                + "FROM partido p "
                + "INNER JOIN candidato c ON c.id_partido = p.id_partido "
                + "ORDER BY p.sigla";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(rs.getString("sigla") + " - "
                        + rs.getString("nome_partido"));
            }
        }

        return lista;
    }

// Busca os candidatos aplicando pesquisa e filtros.
    public ArrayList<Object[]> listarParaTabela(
            String pesquisa, String cargo, String partido) throws SQLException {

        ArrayList<Object[]> lista = new ArrayList<>();

        String sql = "SELECT c.nome, c.numero, "
                + "p.sigla, p.nome_partido, "
                + "ca.nome_cargo AS nome_cargo "
                + "FROM candidato c "
                + "INNER JOIN partido p ON c.id_partido = p.id_partido "
                + "INNER JOIN cargo ca ON c.id_cargo = ca.id_cargo "
                + "WHERE (c.nome LIKE ? OR c.numero LIKE ?) "
                + "AND (? = 'Todos' OR ca.nome_cargo = ?) "
                + "AND (? = 'Todos' OR CONCAT(p.sigla, ' - ', "
                + "p.nome_partido) = ?) "
                + "ORDER BY c.nome";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            String busca = "%" + pesquisa + "%";

            stmt.setString(1, busca);
            stmt.setString(2, busca);
            stmt.setString(3, cargo);
            stmt.setString(4, cargo);
            stmt.setString(5, partido);
            stmt.setString(6, partido);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    String nomePartido = rs.getString("sigla")
                            + " - " + rs.getString("nome_partido");

                    lista.add(new Object[]{
                        rs.getString("nome"),
                        rs.getString("numero"),
                        nomePartido,
                        rs.getString("nome_cargo")
                    });
                }
            }
        }

        return lista;
    }


}
