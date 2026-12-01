package dao;

import database.Conexao;
import model.Eleicao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class EleicaoDAO {

    // Busca uma eleição pelo ID.
    public Eleicao buscarPorId(int idEleicao) throws SQLException {

        String sql = "SELECT * FROM eleicao WHERE id_eleicao = ?";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return montarEleicao(rs);
                }
            }
        }

        return null;
    }

    // Monta um objeto Eleicao com os dados do banco.
    private Eleicao montarEleicao(ResultSet rs) throws SQLException {

        return new Eleicao(
                rs.getInt("id_eleicao"),
                rs.getString("descricao"),
                rs.getString("status"),
                rs.getString("data_inicio"),
                rs.getString("data_fim")
        );
    }

    // Busca a eleição que está aberta.
    public Eleicao buscarEleicaoAberta() throws SQLException {

        String sql = "SELECT * FROM eleicao WHERE status = 'ABERTA'";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (!rs.next()) {
                return null;
            }

            Eleicao eleicao = montarEleicao(rs);

            if (rs.next()) {
                throw new SQLException(
                        "Existe mais de uma eleição aberta."
                );
            }

            return eleicao;
        }
    }

    // Cadastra uma nova eleição.
    // O MySQL gera automaticamente o ID.
    public int cadastrar(Eleicao eleicao) throws SQLException {

        String sql = "INSERT INTO eleicao "
                + "(descricao, status, data_inicio, data_fim) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, eleicao.getDescricao());
            stmt.setString(2, eleicao.getStatus_eleicao());

            if (eleicao.getData_inicio() != null) {
                stmt.setString(3, eleicao.getData_inicio());
            } else {
                stmt.setNull(3, java.sql.Types.TIMESTAMP);
            }

            if (eleicao.getData_fim() != null) {
                stmt.setString(4, eleicao.getData_fim());
            } else {
                stmt.setNull(4, java.sql.Types.TIMESTAMP);
            }

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Não foi possível obter o ID da eleição.");
    }

    // Verifica se uma eleição está aberta.
    public boolean verificarEleicaoAberta(int idEleicao) throws SQLException {

        String sql = "SELECT id_eleicao FROM eleicao "
                + "WHERE id_eleicao = ? AND status = 'ABERTA'";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Atualiza o status da eleição.
    public boolean atualizarStatus(int idEleicao, String status)
            throws SQLException {

        String sql = "UPDATE eleicao SET status = ? "
                + "WHERE id_eleicao = ?";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, idEleicao);

            return stmt.executeUpdate() > 0;
        }
    }

    // Encerra uma eleição.
    public boolean encerrarEleicao(int idEleicao) throws SQLException {

        String sql = "UPDATE eleicao "
                + "SET status = 'ENCERRADA', data_fim = NOW() "
                + "WHERE id_eleicao = ? AND status = 'ABERTA'";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);

            return stmt.executeUpdate() > 0;
        }
    }

    // Verifica se a eleição encerrada possui votos.
    public boolean verificarRelatorioDisponivel(int idEleicao)
            throws SQLException {

        String sql = "SELECT COUNT(*) "
                + "FROM eleicao e "
                + "WHERE e.id_eleicao = ? "
                + "AND e.status = 'ENCERRADA' "
                + "AND EXISTS ("
                + "SELECT 1 FROM voto v "
                + "WHERE v.id_eleicao = e.id_eleicao"
                + ")";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}
