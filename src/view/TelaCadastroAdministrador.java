package view;

import dao.UsuarioDAO;
import model.Usuario;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class TelaCadastroAdministrador extends JFrame {

    private final TelaGerenciar telaGerenciar;

    private final Color VERDE = new Color(55, 75, 65);
    private final Color BEGE = new Color(233, 231, 221);

    private JTextField campoNome;
    private JTextField campoLogin;
    private JPasswordField campoSenha;
    private JPasswordField campoConfirmarSenha;

    public TelaCadastroAdministrador(TelaGerenciar telaGerenciar) {
        this.telaGerenciar = telaGerenciar;

        setTitle("Cadastrar administrador");
        setSize(600, 510);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);

        criarInterface();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                telaGerenciar.setVisible(true);
            }
        });
    }

    private void criarInterface() {

        JPanel fundo = new JPanel(null);
        fundo.setBackground(BEGE);
        setContentPane(fundo);

        JLabel titulo = new JLabel("Cadastrar administrador");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 27));
        titulo.setForeground(VERDE);
        titulo.setBounds(35, 25, 500, 40);
        fundo.add(titulo);

        JLabel nome = criarLabel("Nome completo:");
        nome.setBounds(40, 95, 200, 25);
        fundo.add(nome);

        campoNome = criarCampo();
        campoNome.setBounds(40, 122, 500, 35);
        fundo.add(campoNome);

        JLabel login = criarLabel("Login:");
        login.setBounds(40, 175, 200, 25);
        fundo.add(login);

        campoLogin = criarCampo();
        campoLogin.setBounds(40, 202, 500, 35);
        fundo.add(campoLogin);

        JLabel senha = criarLabel("Senha:");
        senha.setBounds(40, 255, 200, 25);
        fundo.add(senha);

        campoSenha = new JPasswordField();
        campoSenha.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campoSenha.setBounds(40, 282, 500, 35);
        fundo.add(campoSenha);

        JLabel confirmar = criarLabel("Confirmar senha:");
        confirmar.setBounds(40, 335, 200, 25);
        fundo.add(confirmar);

        campoConfirmarSenha = new JPasswordField();
        campoConfirmarSenha.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campoConfirmarSenha.setBounds(40, 362, 500, 35);
        fundo.add(campoConfirmarSenha);

        JButton cadastrar = criarBotao("Cadastrar");
        cadastrar.setBounds(310, 425, 230, 40);
        cadastrar.addActionListener(e -> cadastrarAdministrador());
        fundo.add(cadastrar);

        JButton voltar = new JButton("Voltar");
        voltar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        voltar.setBounds(40, 425, 120, 40);
        voltar.addActionListener(e -> dispose());
        fundo.add(voltar);
    }

    private JLabel criarLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 15));
        return label;
    }

    private JTextField criarCampo() {
        JTextField campo = new JTextField();
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        return campo;
    }

    private JButton criarBotao(String texto) {
        JButton botao = new JButton(texto);
        botao.setBackground(VERDE);
        botao.setForeground(Color.WHITE);
        botao.setFont(new Font("Segoe UI", Font.BOLD, 15));
        botao.setFocusPainted(false);
        return botao;
    }

    private void cadastrarAdministrador() {

        String nome = campoNome.getText().trim();
        String login = campoLogin.getText().trim();

        char[] senhaDigitada = campoSenha.getPassword();
        char[] confirmacaoDigitada = campoConfirmarSenha.getPassword();

        String senha = new String(senhaDigitada);
        String confirmacao = new String(confirmacaoDigitada);

        java.util.Arrays.fill(senhaDigitada, '\0');
        java.util.Arrays.fill(confirmacaoDigitada, '\0');

        if (nome.isEmpty() || login.isEmpty()
                || senha.isEmpty() || confirmacao.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Preencha todos os campos.",
                    "Campos obrigatórios",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!senha.equals(confirmacao)) {
            JOptionPane.showMessageDialog(
                    this,
                    "As senhas não coincidem.",
                    "Senha inválida",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            UsuarioDAO dao = new UsuarioDAO();

            if (dao.buscarPorLogin(login) != null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Esse login já está sendo utilizado.",
                        "Login existente",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            Usuario usuario = new Usuario(
                    0,
                    nome,
                    login,
                    senha,
                    "ADMIN"
            );

            if (dao.cadastrar(usuario)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Administrador cadastrado com sucesso!",
                        "Cadastro realizado",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dispose();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Não foi possível cadastrar o administrador.",
                        "Erro",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao acessar o banco de dados:\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
