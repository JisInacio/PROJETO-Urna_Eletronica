package dao;

import database.Conexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class RelatorioDAO {

    // Busca a eleição mais recente, independentemente do status.
    public String[] buscarUltimaEleicao() throws SQLException {

        String sql = "SELECT id_eleicao, descricao, status "
                + "FROM eleicao "
                + "ORDER BY id_eleicao DESC LIMIT 1";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return new String[]{
                    String.valueOf(rs.getInt("id_eleicao")),
                    rs.getString("descricao"),
                    rs.getString("status")
                };
            }
        }

        return null;
    }

    // Método auxiliar para executar consultas e montar tabelas.
    private DefaultTableModel consultar(
            String sql, String[] colunas, int idEleicao)
            throws SQLException {

        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);

            // Algumas consultas precisam do ID duas vezes.
            if (sql.contains("DOIS_PARAMETROS")) {
                stmt.setInt(2, idEleicao);
            }

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    Object[] linha = new Object[colunas.length];

                    for (int i = 0; i < colunas.length; i++) {
                        linha[i] = rs.getObject(i + 1);
                    }

                    modelo.addRow(linha);
                }
            }
        }

        return modelo;
    }

    // 1. Resultado de todos os candidatos.
    public DefaultTableModel consultarCandidatos(int idEleicao)
            throws SQLException {

        String sql
                = "SELECT ca.nome_cargo, c.numero, c.nome, p.sigla, "
                + "COUNT(v.id_voto) AS votos "
                + "FROM candidato c "
                + "INNER JOIN cargo ca ON ca.id_cargo = c.id_cargo "
                + "INNER JOIN partido p ON p.id_partido = c.id_partido "
                + "LEFT JOIN voto v ON v.id_eleicao = c.id_eleicao "
                + "AND v.id_cargo = c.id_cargo "
                + "AND v.numero_votado = c.numero "
                + "AND v.tipo_voto = 'VALIDO' "
                + "WHERE c.id_eleicao = ? AND c.ativo = 1 "
                + "GROUP BY ca.nome_cargo, ca.ordem_votacao, "
                + "c.id_candidato, c.numero, c.nome, p.sigla "
                + "ORDER BY ca.ordem_votacao, votos DESC";

        return consultar(sql, new String[]{
            "Cargo", "Número", "Candidato", "Partido", "Votos"
        }, idEleicao);
    }

    // 2. Vencedores de cada cargo, incluindo empates.
    public DefaultTableModel consultarVencedores(int idEleicao)
            throws SQLException {

        String sql
                = "SELECT r.cargo, r.candidato, r.numero, r.partido, "
                + "r.votos FROM ("
                + "SELECT c.id_cargo, ca.nome_cargo AS cargo, "
                + "c.nome AS candidato, c.numero, p.sigla AS partido, "
                + "COUNT(v.id_voto) AS votos "
                + "FROM candidato c "
                + "INNER JOIN cargo ca ON ca.id_cargo = c.id_cargo "
                + "INNER JOIN partido p ON p.id_partido = c.id_partido "
                + "LEFT JOIN voto v ON v.id_eleicao = c.id_eleicao "
                + "AND v.id_cargo = c.id_cargo "
                + "AND v.numero_votado = c.numero "
                + "AND v.tipo_voto = 'VALIDO' "
                + "WHERE c.id_eleicao = ? AND c.ativo = 1 "
                + "GROUP BY c.id_cargo, ca.nome_cargo, c.id_candidato, "
                + "c.nome, c.numero, p.sigla"
                + ") r "
                + "INNER JOIN ("
                + "SELECT id_cargo, MAX(total_votos) AS maior_votos "
                + "FROM ("
                + "SELECT c2.id_cargo, c2.id_candidato, "
                + "COUNT(v2.id_voto) AS total_votos "
                + "FROM candidato c2 "
                + "LEFT JOIN voto v2 ON v2.id_eleicao = c2.id_eleicao "
                + "AND v2.id_cargo = c2.id_cargo "
                + "AND v2.numero_votado = c2.numero "
                + "AND v2.tipo_voto = 'VALIDO' "
                + "WHERE c2.id_eleicao = ? AND c2.ativo = 1 "
                + "GROUP BY c2.id_cargo, c2.id_candidato "
                + "HAVING COUNT(v2.id_voto) > 0"                
                + ") totais GROUP BY id_cargo"
                + ") m ON m.id_cargo = r.id_cargo "
                + "AND m.maior_votos = r.votos "
                + "ORDER BY r.cargo";

        

        DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"Cargo", "Vencedor", "Número", "Partido", "Votos"}, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);
            stmt.setInt(2, idEleicao);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getString("cargo"),
                        rs.getString("candidato"),
                        rs.getString("numero"),
                        rs.getString("partido"),
                        rs.getInt("votos")
                    });
                }
            }
        }

        return modelo;
    }

    // 3. Total de votos por cargo.
    public DefaultTableModel consultarPorCargo(int idEleicao)
            throws SQLException {

        String sql
                = "SELECT ca.nome_cargo, "
                + "COUNT(v.id_voto) AS total, "
                + "COALESCE(SUM(v.tipo_voto = 'VALIDO'), 0) AS validos, "
                + "COALESCE(SUM(v.tipo_voto = 'BRANCO'), 0) AS brancos, "
                + "COALESCE(SUM(v.tipo_voto = 'NULO'), 0) AS nulos "
                + "FROM cargo ca "
                + "LEFT JOIN voto v ON v.id_cargo = ca.id_cargo "
                + "AND v.id_eleicao = ? "
                + "GROUP BY ca.id_cargo, ca.nome_cargo, ca.ordem_votacao "
                + "ORDER BY ca.ordem_votacao";

        return consultar(sql, new String[]{
            "Cargo", "Total de votos", "Válidos", "Brancos", "Nulos"
        }, idEleicao);
    }

    // 4. Participação dos eleitores.
    public DefaultTableModel consultarParticipacao(int idEleicao)
            throws SQLException {

        String sql
                = "SELECT "
                + "(SELECT COUNT(*) FROM eleitor_eleicao "
                + "WHERE id_eleicao = ?) AS aptos, "
                + "COUNT(DISTINCT v.id_eleitor) AS votaram, "
                + "(SELECT COUNT(*) FROM eleitor_eleicao "
                + "WHERE id_eleicao = ?) - "
                + "COUNT(DISTINCT v.id_eleitor) AS faltam, "
                + "COALESCE(ROUND("
                + "COUNT(DISTINCT v.id_eleitor) * 100.0 / "
                + "NULLIF((SELECT COUNT(*) FROM eleitor_eleicao "
                + "WHERE id_eleicao = ?), 0), 2), 0) AS percentual "
                + "FROM voto v WHERE v.id_eleicao = ?";

        // Esta consulta utiliza quatro parâmetros.
        DefaultTableModel modelo = new DefaultTableModel(
                new String[]{"Eleitores aptos", "Votaram",
                    "Não votaram", "Participação (%)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idEleicao);
            stmt.setInt(2, idEleicao);
            stmt.setInt(3, idEleicao);
            stmt.setInt(4, idEleicao);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    modelo.addRow(new Object[]{
                        rs.getInt("aptos"),
                        rs.getInt("votaram"),
                        rs.getInt("faltam"),
                        rs.getDouble("percentual")
                    });
                }
            }
        }

        return modelo;
    }

    // 5. Votos brancos e nulos por cargo.
    public DefaultTableModel consultarBrancosNulos(int idEleicao)
            throws SQLException {

        String sql
                = "SELECT ca.nome_cargo, "
                + "COALESCE(SUM(v.tipo_voto = 'BRANCO'), 0) AS brancos, "
                + "COALESCE(SUM(v.tipo_voto = 'NULO'), 0) AS nulos "
                + "FROM cargo ca "
                + "LEFT JOIN voto v ON v.id_cargo = ca.id_cargo "
                + "AND v.id_eleicao = ? "
                + "GROUP BY ca.id_cargo, ca.nome_cargo, ca.ordem_votacao "
                + "ORDER BY ca.ordem_votacao";

        return consultar(sql, new String[]{
            "Cargo", "Votos brancos", "Votos nulos"
        }, idEleicao);
    }

    // 6. Votação por região.
    public DefaultTableModel consultarRegioes(int idEleicao)
            throws SQLException {

        String sql
                = "SELECT COALESCE(NULLIF(regiao, ''), "
                + "'Não informada') AS regiao, "
                + "COUNT(*) AS total, "
                + "SUM(tipo_voto = 'VALIDO') AS validos, "
                + "SUM(tipo_voto = 'BRANCO') AS brancos, "
                + "SUM(tipo_voto = 'NULO') AS nulos "
                + "FROM voto WHERE id_eleicao = ? "
                + "GROUP BY regiao ORDER BY total DESC";

        return consultar(sql, new String[]{
            "Região", "Total", "Válidos", "Brancos", "Nulos"
        }, idEleicao);
    }
}
