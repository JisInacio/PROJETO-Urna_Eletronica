
package dao;

import database.Conexao;
import model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class UsuarioDAO {

    public Usuario buscarPorLogin(String login) {

        String sql = "SELECT * FROM usuario WHERE login = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, login);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return new Usuario(
                        resultado.getInt("id_usuario"),
                        resultado.getString("nome"),
                        resultado.getString("login"),
                        resultado.getString("senha"),
                        resultado.getString("perfil")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao buscar usuario: " + e.getMessage());
        }

        return null;
    }

    public ArrayList<Usuario> listarTodos() {

        ArrayList<Usuario> listaUsuarios = new ArrayList<>();

        String sql = "SELECT * FROM usuario";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {

                Usuario usuario = new Usuario(
                    resultado.getInt("id_usuario"),
                    resultado.getString("nome"),
                    resultado.getString("login"),
                    resultado.getString("senha"),
                    resultado.getString("perfil")
                );

                listaUsuarios.add(usuario);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar usuarios: " + e.getMessage());
        }

        return listaUsuarios;
    }

    public boolean cadastrar(Usuario usuario) {

        String sql = "INSERT INTO usuario "
                   + "(id_usuario, nome, login, senha, perfil) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, usuario.getId_usuario());
            stmt.setString(2, usuario.getNome());
            stmt.setString(3, usuario.getLogin());
            stmt.setString(4, usuario.getSenha());
            stmt.setString(5, usuario.getPerfil());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao cadastrar usuario: " + e.getMessage());
            return false;
        }
    }
    
     /**
     * Autentica um usuário que possua perfil de administrador.
     *
     * O acesso só é permitido quando login, senha e perfil
     * correspondem a um registro existente no banco de dados.
     *
     * return o usuário autenticado ou null caso não seja encontrado.
     * throws SQLException caso ocorra algum erro na conexão ou consulta.
     */
    
    public Usuario autenticarAdmin(String login, String senha) throws SQLException {

        String sql = "SELECT id_usuario, nome, login, senha, perfil " + "FROM usuario " + "WHERE login = ? AND senha = ? AND perfil = 'ADMIN'";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, login);
            stmt.setString(2, senha);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {

                    return new Usuario(
                        resultado.getInt("id_usuario"),
                        resultado.getString("nome"),
                        resultado.getString("login"),
                        resultado.getString("senha"),
                        resultado.getString("perfil")
                    );
                }
            }
        }

        return null;
    }
}
