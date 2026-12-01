package view;

import dao.UsuarioDAO;
import model.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class TelaEditarAdministrador extends JFrame {

    private final TelaGerenciar telaGerenciar;

    private final Color VERDE = new Color(55, 75, 65);
    private final Color BEGE = new Color(233, 231, 221);

    private JTable tabela;
    private DefaultTableModel modelo;

    private JTextField campoNome;
    private JTextField campoLogin;
    private JPasswordField campoSenha;

    private int idSelecionado = -1;

    public TelaEditarAdministrador(TelaGerenciar telaGerenciar) {
        this.telaGerenciar = telaGerenciar;

        setTitle("Editar administrador");
        setSize(850, 650);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        criarInterface();
        carregarAdministradores();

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

        JLabel titulo = new JLabel("Editar administradores");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 27));
        titulo.setForeground(VERDE);
        titulo.setBounds(25, 15, 500, 40);
        fundo.add(titulo);

        modelo = new DefaultTableModel(
                new Object[]{"ID", "Nome", "Login"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        tabela.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabela.setRowHeight(27);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBounds(25, 70, 785, 210);
        fundo.add(rolagem);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selecionarAdministrador();
            }
        });

        JLabel nome = criarLabel("Nome:");
        nome.setBounds(30, 305, 150, 25);
        fundo.add(nome);

        campoNome = criarCampo();
        campoNome.setBounds(30, 332, 370, 35);
        fundo.add(campoNome);

        JLabel login = criarLabel("Login:");
        login.setBounds(430, 305, 150, 25);
        fundo.add(login);

        campoLogin = criarCampo();
        campoLogin.setBounds(430, 332, 380, 35);
        fundo.add(campoLogin);

        JLabel senha = criarLabel("Nova senha:");
        senha.setBounds(30, 385, 200, 25);
        fundo.add(senha);

        campoSenha = new JPasswordField();
        campoSenha.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campoSenha.setBounds(30, 412, 780, 35);
        fundo.add(campoSenha);

        JLabel aviso = new JLabel("Deixe a senha em branco para manter a senha atual.");
        aviso.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        aviso.setForeground(Color.DARK_GRAY);
        aviso.setBounds(30, 450, 450, 22);
        fundo.add(aviso);

        JButton atualizar = criarBotao("Salvar alterações");
        atualizar.setBounds(580, 510, 230, 40);
        atualizar.addActionListener(e -> atualizarAdministrador());
        fundo.add(atualizar);

        JButton voltar = new JButton("Voltar");
        voltar.setBounds(30, 510, 130, 40);
        voltar.addActionListener(e -> dispose());
        fundo.add(voltar);

        JButton atualizarLista = new JButton("Atualizar lista");
        atualizarLista.setBounds(390, 510, 160, 40);
        atualizarLista.addActionListener(e -> carregarAdministradores());
        fundo.add(atualizarLista);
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
        botao.setFont(new Font("Segoe UI", Font.BOLD, 14));
        botao.setFocusPainted(false);
        return botao;
    }

    private void carregarAdministradores() {

        modelo.setRowCount(0);
        limparCampos();

        try {
            UsuarioDAO dao = new UsuarioDAO();
            ArrayList<Usuario> usuarios = dao.listarTodos();

            for (Usuario usuario : usuarios) {
                if (usuario.getPerfil().equalsIgnoreCase("ADMIN")) {
                    modelo.addRow(new Object[]{
                        usuario.getId_usuario(),
                        usuario.getNome(),
                        usuario.getLogin()
                    });
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao carregar administradores:\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void selecionarAdministrador() {

        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            return;
        }

        idSelecionado = (int) modelo.getValueAt(linha, 0);

        try {
            Usuario usuario = new UsuarioDAO().buscarPorId(idSelecionado);

            if (usuario != null) {
                campoNome.setText(usuario.getNome());
                campoLogin.setText(usuario.getLogin());
                campoSenha.setText("");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao consultar administrador:\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void atualizarAdministrador() {

        if (idSelecionado == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecione um administrador na tabela.",
                    "Nenhum administrador selecionado",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String nome = campoNome.getText().trim();
        String login = campoLogin.getText().trim();
        String novaSenha = new String(campoSenha.getPassword());

        if (nome.isEmpty() || login.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nome e login são obrigatórios.",
                    "Campos obrigatórios",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            UsuarioDAO dao = new UsuarioDAO();

            if (dao.loginExiste(login, idSelecionado)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Esse login já pertence a outro usuário.",
                        "Login existente",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            Usuario atual = dao.buscarPorId(idSelecionado);

            if (atual == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Esse administrador não foi encontrado.",
                        "Registro inexistente",
                        JOptionPane.WARNING_MESSAGE
                );
                carregarAdministradores();
                return;
            }

            String senhaFinal = novaSenha.isEmpty()
                    ? atual.getSenha()
                    : novaSenha;

            Usuario atualizado = new Usuario(
                    idSelecionado,
                    nome,
                    login,
                    senhaFinal,
                    "ADMIN"
            );

            if (dao.atualizar(atualizado)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Administrador atualizado com sucesso!",
                        "Alteração realizada",
                        JOptionPane.INFORMATION_MESSAGE
                );

                carregarAdministradores();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Não foi possível atualizar o administrador.",
                        "Erro",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao atualizar administrador:\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void limparCampos() {
        idSelecionado = -1;

        if (campoNome != null) {
            campoNome.setText("");
            campoLogin.setText("");
            campoSenha.setText("");
        }
    }
}
