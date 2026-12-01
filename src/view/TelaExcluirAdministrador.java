package view;

import dao.UsuarioDAO;
import model.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class TelaExcluirAdministrador extends JFrame {

    private final TelaGerenciar telaGerenciar;
    private final int idAdministradorLogado;

    private final Color VERDE = new Color(55, 75, 65);
    private final Color BEGE = new Color(233, 231, 221);

    private JTable tabela;
    private DefaultTableModel modelo;

    public TelaExcluirAdministrador(
            TelaGerenciar telaGerenciar,
            int idAdministradorLogado) {

        this.telaGerenciar = telaGerenciar;
        this.idAdministradorLogado = idAdministradorLogado;

        setTitle("Excluir administrador");
        setSize(800, 530);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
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

        JLabel titulo = new JLabel("Excluir administradores");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 27));
        titulo.setForeground(VERDE);
        titulo.setBounds(25, 20, 500, 40);
        fundo.add(titulo);

        JLabel descricao = new JLabel(
                "Selecione na tabela o administrador que deseja excluir."
        );
        descricao.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descricao.setBounds(25, 65, 600, 25);
        fundo.add(descricao);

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
        tabela.setRowHeight(28);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBounds(25, 110, 735, 270);
        fundo.add(rolagem);

        JButton excluir = new JButton("Excluir selecionado");
        excluir.setBackground(new Color(150, 50, 50));
        excluir.setForeground(Color.WHITE);
        excluir.setFont(new Font("Segoe UI", Font.BOLD, 14));
        excluir.setFocusPainted(false);
        excluir.setBounds(500, 420, 260, 40);
        excluir.addActionListener(e -> excluirAdministrador());
        fundo.add(excluir);

        JButton atualizar = new JButton("Atualizar lista");
        atualizar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        atualizar.setBounds(300, 420, 170, 40);
        atualizar.addActionListener(e -> carregarAdministradores());
        fundo.add(atualizar);

        JButton voltar = new JButton("Voltar");
        voltar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        voltar.setBounds(25, 420, 120, 40);
        voltar.addActionListener(e -> dispose());
        fundo.add(voltar);
    }

    private void carregarAdministradores() {

        modelo.setRowCount(0);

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

    private void excluirAdministrador() {

        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecione um administrador na tabela.",
                    "Nenhum administrador selecionado",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int idUsuario = (int) modelo.getValueAt(linha, 0);
        String nome = modelo.getValueAt(linha, 1).toString();

        if (idUsuario == idAdministradorLogado) {
            JOptionPane.showMessageDialog(
                    this,
                    "Você não pode excluir a própria conta enquanto estiver conectado.",
                    "Operação não permitida",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente excluir o administrador " + nome + "?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            UsuarioDAO dao = new UsuarioDAO();

            if (dao.excluir(idUsuario)) {
                JOptionPane.showMessageDialog(
                        this,
                        "Administrador excluído com sucesso!",
                        "Exclusão realizada",
                        JOptionPane.INFORMATION_MESSAGE
                );

                carregarAdministradores();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Não foi possível excluir esse administrador.\n"
                        + "Verifique se ele é o último administrador cadastrado.",
                        "Exclusão não realizada",
                        JOptionPane.WARNING_MESSAGE
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao excluir administrador:\n" + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
