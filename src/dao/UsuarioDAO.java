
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
}
