package dao;

import database.Conexao;
import model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class UsuarioDAO {

    // Busca um usuário pelo login.
    public Usuario buscarPorLogin(String login) throws SQLException {

        String sql = "SELECT * FROM usuario WHERE login = ?";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, login);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return montarUsuario(resultado);
                }
            }
        }

        return null;
    }

    // Busca um usuário pelo ID.
    public Usuario buscarPorId(int idUsuario) throws SQLException {

        String sql = "SELECT * FROM usuario WHERE id_usuario = ?";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return montarUsuario(resultado);
                }
            }
        }

        return null;
    }

    // Lista todos os usuários cadastrados.
    public ArrayList<Usuario> listarTodos() throws SQLException {

        ArrayList<Usuario> listaUsuarios = new ArrayList<>();

        String sql = "SELECT * FROM usuario ORDER BY nome";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {
                listaUsuarios.add(montarUsuario(resultado));
            }
        }

        return listaUsuarios;
    }

    // Cadastra um novo usuário.
    public boolean cadastrar(Usuario usuario) throws SQLException {

        String sql = "INSERT INTO usuario "
                + "(nome, login, senha, perfil) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getLogin());
            stmt.setString(3, usuario.getSenha());
            stmt.setString(4, usuario.getPerfil().toUpperCase());

            return stmt.executeUpdate() > 0;
        }
    }

    // Atualiza os dados de um usuário.
    public boolean atualizar(Usuario usuario) throws SQLException {

        String sql = "UPDATE usuario SET "
                + "nome = ?, login = ?, senha = ?, perfil = ? "
                + "WHERE id_usuario = ?";

        try (Connection conexao = Conexao.getConexao()) {

            // Verifica se o usuário é o último administrador.
            Usuario atual = buscarPorIdNaConexao(conexao, usuario.getId_usuario());

            if (atual == null) {
                return false;
            }

            if (atual.getPerfil().equalsIgnoreCase("ADMIN")
                    && !usuario.getPerfil().equalsIgnoreCase("ADMIN")
                    && contarAdministradores(conexao) <= 1) {

                return false;
            }

            try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

                stmt.setString(1, usuario.getNome());
                stmt.setString(2, usuario.getLogin());
                stmt.setString(3, usuario.getSenha());
                stmt.setString(4, usuario.getPerfil().toUpperCase());
                stmt.setInt(5, usuario.getId_usuario());

                return stmt.executeUpdate() > 0;
            }
        }
    }

    // Exclui um usuário pelo ID.
    public boolean excluir(int idUsuario) throws SQLException {

        String sql = "DELETE FROM usuario WHERE id_usuario = ?";

        try (Connection conexao = Conexao.getConexao()) {

            Usuario usuario = buscarPorIdNaConexao(conexao, idUsuario);

            if (usuario == null) {
                return false;
            }

            // Impede a exclusão do último administrador.
            if (usuario.getPerfil().equalsIgnoreCase("ADMIN")
                    && contarAdministradores(conexao) <= 1) {

                return false;
            }

            try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

                stmt.setInt(1, idUsuario);

                return stmt.executeUpdate() > 0;
            }
        }
    }

    // Verifica se um login já está cadastrado.
    // Na edição, ignora o próprio usuário.
    public boolean loginExiste(String login, int idUsuario) throws SQLException {

        String sql = "SELECT COUNT(*) FROM usuario "
                + "WHERE login = ? AND id_usuario <> ?";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, login);
            stmt.setInt(2, idUsuario);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // Conta quantos administradores existem.
    public int contarAdministradores() throws SQLException {

        try (Connection conexao = Conexao.getConexao()) {
            return contarAdministradores(conexao);
        }
    }

    // Autentica somente usuários com perfil ADMIN.
    public Usuario autenticarAdmin(String login, String senha) throws SQLException {

        String sql = "SELECT * FROM usuario "
                + "WHERE login = ? AND senha = ? AND perfil = 'ADMIN'";

        try (Connection conexao = Conexao.getConexao(); PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, login);
            stmt.setString(2, senha);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return montarUsuario(resultado);
                }
            }
        }

        return null;
    }

    // Monta um objeto Usuario a partir do resultado do banco.
    private Usuario montarUsuario(ResultSet resultado) throws SQLException {

        return new Usuario(
                resultado.getInt("id_usuario"),
                resultado.getString("nome"),
                resultado.getString("login"),
                resultado.getString("senha"),
                resultado.getString("perfil")
        );
    }

    // Busca usuário utilizando uma conexão já aberta.
    private Usuario buscarPorIdNaConexao(Connection conexao, int idUsuario)
            throws SQLException {

        String sql = "SELECT * FROM usuario WHERE id_usuario = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return montarUsuario(resultado);
                }
            }
        }

        return null;
    }

    // Conta administradores utilizando uma conexão já aberta.
    private int contarAdministradores(Connection conexao) throws SQLException {

        String sql = "SELECT COUNT(*) FROM usuario WHERE perfil = 'ADMIN'";

        try (PreparedStatement stmt = conexao.prepareStatement(sql); ResultSet resultado = stmt.executeQuery()) {

            if (resultado.next()) {
                return resultado.getInt(1);
            }
        }

        return 0;
    }
}
