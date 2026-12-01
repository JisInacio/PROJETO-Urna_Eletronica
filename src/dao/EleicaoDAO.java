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

    // Garante que exista uma eleição aberta e devolve o ID dela.
    //
    // 1) Se já existe uma eleição ABERTA, devolve o ID dela.
    // 2) Se não existe, mas há uma eleição recém-criada no banco
    //    (status AGUARDANDO, que é o padrão do banco), ela é aberta
    //    agora e o ID dela é devolvido.
    // 3) Se não existe nenhuma das duas, devolve -1.
    //
    // Com isso, criar uma eleição no banco já libera a urna, e a
    // eleição só volta a ficar fechada quando a votação termina
    // (encerrarEleicao).
    public int abrirEleicaoAtual() throws SQLException {

        try (Connection conexao = Conexao.getConexao()) {

            // 1) Procura eleição já aberta.
            int idAberta = -1;
            int quantidade = 0;

            String sqlAbertas
                    = "SELECT id_eleicao FROM eleicao WHERE status = 'ABERTA'";

            try (PreparedStatement stmt = conexao.prepareStatement(sqlAbertas); ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    idAberta = rs.getInt("id_eleicao");
                    quantidade++;
                }
            }

            if (quantidade > 1) {
                throw new SQLException(
                        "Existe mais de uma eleição aberta. "
                        + "Deixe apenas uma aberta.");
            }

            if (quantidade == 1) {
                return idAberta;
            }

            // 2) Nenhuma aberta: pega a eleição mais recente que ainda
            //    não foi aberta.
            int idNova = -1;

            String sqlNova = "SELECT id_eleicao FROM eleicao "
                    + "WHERE status = 'AGUARDANDO' "
                    + "ORDER BY id_eleicao DESC LIMIT 1";

            try (PreparedStatement stmt = conexao.prepareStatement(sqlNova); ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    idNova = rs.getInt("id_eleicao");
                }
            }

            if (idNova == -1) {
                return -1;
            }

            String sqlAbrir = "UPDATE eleicao "
                    + "SET status = 'ABERTA', "
                    + "data_inicio = COALESCE(data_inicio, NOW()), "
                    + "data_fim = NULL "
                    + "WHERE id_eleicao = ? AND status = 'AGUARDANDO'";

            try (PreparedStatement stmt = conexao.prepareStatement(sqlAbrir)) {
                stmt.setInt(1, idNova);
                stmt.executeUpdate();
            }

            return idNova;
        }
    }

    // Cadastra uma nova eleição.
    // O MySQL gera automaticamente o ID.
    // Só é permitido criar uma nova eleição quando todas as outras
    // já estiverem encerradas.
    public int cadastrar(Eleicao eleicao) throws SQLException {

        String sqlVerifica = "SELECT COUNT(*) FROM eleicao "
                + "WHERE status <> 'ENCERRADA'";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sqlVerifica); ResultSet rs = stmt.executeQuery()) {

            if (rs.next() && rs.getInt(1) > 0) {
                throw new SQLException(
                        "Já existe uma eleição em andamento. "
                        + "Encerre-a antes de criar outra.");
            }
        }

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
