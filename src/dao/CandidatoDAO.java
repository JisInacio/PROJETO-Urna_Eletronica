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

    // Subconsulta que devolve o ID da eleição atual: a mais recente
    // que ainda não foi encerrada. Se todas estiverem encerradas,
    // devolve NULL e nenhum candidato é encontrado.
    private static final String ELEICAO_ATUAL
            = "(SELECT id_eleicao FROM eleicao "
            + "WHERE status <> 'ENCERRADA' "
            + "ORDER BY id_eleicao DESC LIMIT 1)";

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

    // Busca candidato pelo número e cargo, na eleição aberta.
    public Candidato buscarPorNumero(String numero, int idCargo)
            throws SQLException {

        String sql = "SELECT * FROM candidato "
                + "WHERE numero = ? AND id_cargo = ? AND ativo = TRUE "
                + "AND id_eleicao = " + ELEICAO_ATUAL;

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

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

    // Verifica se o número já está cadastrado naquele cargo,
    // dentro da eleição aberta.
    public boolean numeroJaCadastrado(String numero, int idCargo)
            throws SQLException {

        String sql = "SELECT id_candidato FROM candidato "
                + "WHERE numero = ? AND id_cargo = ? "
                + "AND id_eleicao = " + ELEICAO_ATUAL;

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, numero);
            stmt.setInt(2, idCargo);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Verifica se outro candidato já utiliza esse número no mesmo
    // cargo, dentro da eleição aberta.
    public boolean numeroJaCadastrado(
            String numero, int idCargo, int idCandidato) throws SQLException {

        String sql = "SELECT id_candidato FROM candidato "
                + "WHERE numero = ? AND id_cargo = ? "
                + "AND id_candidato <> ? "
                + "AND id_eleicao = " + ELEICAO_ATUAL;

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, numero);
            stmt.setInt(2, idCargo);
            stmt.setInt(3, idCandidato);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Verifica se o CPF já está cadastrado na eleição aberta.
    public boolean cpfJaCadastrado(String cpf, int idCandidato)
            throws SQLException {

        String sql = "SELECT id_candidato FROM candidato "
                + "WHERE cpf = ? AND id_candidato <> ? "
                + "AND id_eleicao = " + ELEICAO_ATUAL;

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            stmt.setInt(2, idCandidato);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Lista todos os candidatos (de todas as eleições)
    public ArrayList<Candidato> listarTodos() throws SQLException {

        ArrayList<Candidato> lista = new ArrayList<>();

        String sql = "SELECT * FROM candidato";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(montarCandidato(rs));
            }
        }

        return lista;
    }

    // Cadastra um candidato na eleição que estiver aberta.
    public void cadastrar(Candidato candidato) throws SQLException {

        // Se a eleição foi criada no banco e ainda não foi aberta,
        // ela é aberta aqui automaticamente.
        int idEleicao = new EleicaoDAO().abrirEleicaoAtual();

        if (idEleicao == -1) {
            throw new SQLException(
                    "Não existe nenhuma eleição. "
                    + "Crie uma eleição antes de cadastrar candidatos.");
        }

        String sql = "insert into candidato "
                + "(numero, nome, cpf, id_partido, id_cargo, id_eleicao, "
                + "caminho_foto, nome_vice, caminho_foto_vice, ativo) "
                + "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, candidato.getNumero());
            stmt.setString(2, candidato.getNome());
            stmt.setString(3, candidato.getCpf());
            stmt.setInt(4, candidato.getId_partido());
            stmt.setInt(5, candidato.getId_cargo());
            stmt.setInt(6, idEleicao);
            stmt.setString(7, candidato.getCaminho_foto());

            if (candidato.getVice() != null) {
                stmt.setString(8, candidato.getVice().getNome());
                stmt.setString(9, candidato.getVice().getCaminho_foto());
            } else {
                stmt.setNull(8, java.sql.Types.VARCHAR);
                stmt.setNull(9, java.sql.Types.VARCHAR);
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

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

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

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCandidato);
            stmt.executeUpdate();
        }
    }

    // Exclui definitivamente um candidato do banco de dados.
    // Só exclui se ele ainda NÃO recebeu votos válidos; caso contrário,
    // os votos dele ficariam sem candidato nos resultados.
    // Devolve true se apagou e false se não apagou.
    public boolean excluir(int idCandidato) throws SQLException {

        String sql = "DELETE FROM candidato "
                + "WHERE id_candidato = ? "
                + "AND NOT EXISTS ("
                + "SELECT 1 FROM voto v "
                + "WHERE v.id_eleicao = candidato.id_eleicao "
                + "AND v.id_cargo = candidato.id_cargo "
                + "AND v.numero_votado = candidato.numero "
                + "AND v.tipo_voto = 'VALIDO')";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCandidato);

            return stmt.executeUpdate() > 0;
        }
    }

    public int proximoId() throws SQLException {

        String sql = "SELECT COALESCE(MAX(id_candidato), 0) + 1 "
                + "AS proximo_id FROM candidato";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("proximo_id");
            }
        }

        return 1;
    }

    // Conta os candidatos ativos da eleição aberta.
    public int contarCandidatosAtivos() throws SQLException {

        String sql = "SELECT COUNT(*) AS quantidade "
                + "FROM candidato WHERE ativo = TRUE "
                + "AND id_eleicao = " + ELEICAO_ATUAL;

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("quantidade");
            }
        }

        return 0;
    }

    // Conta os candidatos ativos da eleição aberta que possuem vice.
    public int contarCandidatosComVice() throws SQLException {

        String sql = "SELECT COUNT(*) AS quantidade "
                + "FROM candidato "
                + "WHERE ativo = TRUE "
                + "AND id_eleicao = " + ELEICAO_ATUAL + " "
                + "AND (nome_vice IS NOT NULL "
                + "OR caminho_foto_vice IS NOT NULL)";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("quantidade");
            }
        }

        return 0;
    }

    // Lista os cargos (da eleição aberta) para preencher o filtro.
    public ArrayList<String> listarCargosParaFiltro() throws SQLException {

        ArrayList<String> lista = new ArrayList<>();

        String sql = "SELECT DISTINCT ca.nome_cargo "
                + "FROM cargo ca "
                + "INNER JOIN candidato c ON c.id_cargo = ca.id_cargo "
                + "WHERE c.id_eleicao = " + ELEICAO_ATUAL + " "
                + "ORDER BY ca.nome_cargo";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(rs.getString("nome_cargo"));
            }
        }

        return lista;
    }

    // Lista os partidos (da eleição aberta) para preencher o filtro.
    public ArrayList<String> listarPartidosParaFiltro() throws SQLException {

        ArrayList<String> lista = new ArrayList<>();

        String sql = "SELECT DISTINCT p.sigla, p.nome_partido "
                + "FROM partido p "
                + "INNER JOIN candidato c ON c.id_partido = p.id_partido "
                + "WHERE c.id_eleicao = " + ELEICAO_ATUAL + " "
                + "ORDER BY p.sigla";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(rs.getString("sigla") + " - "
                        + rs.getString("nome_partido"));
            }
        }

        return lista;
    }

    // Busca os candidatos da eleição aberta aplicando pesquisa e filtros.
    public ArrayList<Object[]> listarParaTabela(
            String pesquisa, String cargo, String partido) throws SQLException {

        ArrayList<Object[]> lista = new ArrayList<>();

        String sql = "SELECT c.nome, c.numero, "
                + "p.sigla, p.nome_partido, "
                + "ca.nome_cargo AS nome_cargo, "
                + "c.id_candidato "
                + "FROM candidato c "
                + "INNER JOIN partido p ON c.id_partido = p.id_partido "
                + "INNER JOIN cargo ca ON c.id_cargo = ca.id_cargo "
                + "WHERE c.ativo = TRUE "
                + "AND c.id_eleicao = " + ELEICAO_ATUAL + " "
                + "AND (c.nome LIKE ? OR c.numero LIKE ?) "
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
                        rs.getString("nome_cargo"),
                        rs.getInt("id_candidato")
                    });
                }
            }
        }

        return lista;
    }

    // Busca um candidato pelo seu ID.
    public Candidato buscarPorId(int idCandidato) throws SQLException {

        String sql = "SELECT * FROM candidato "
                + "WHERE id_candidato = ?";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idCandidato);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return montarCandidato(rs);
                }
            }
        }

        return null;
    }
}
