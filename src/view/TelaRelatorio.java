package view;

import dao.RelatorioDAO;
import java.sql.SQLException;
import javax.swing.*;
import java.awt.*;

public class TelaRelatorio extends javax.swing.JFrame {

    private TelaSistema telaSistema;
    private RelatorioDAO relatorioDAO;

    private JLabel labelEleicao;
    private JTable tabelaCandidatos;
    private JTable tabelaVencedores;
    private JTable tabelaCargos;
    private JTable tabelaParticipacao;
    private JTable tabelaBrancosNulos;
    private JTable tabelaRegioes;

    public TelaRelatorio(TelaSistema telaSistema) {

        this.telaSistema = telaSistema;
        this.relatorioDAO = new RelatorioDAO();

        setTitle("Relatórios da Eleição");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        criarInterface();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                if (TelaRelatorio.this.telaSistema != null) {
                    TelaRelatorio.this.telaSistema.setVisible(true);
                }
            }
        });

        carregarRelatorios();
    }

    // Monta toda a interface sem utilizar o editor visual.
    private void criarInterface() {

        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
        painelPrincipal.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        painelPrincipal.setBackground(new Color(233, 231, 221));

        JPanel painelSuperior = new JPanel(new BorderLayout());
        painelSuperior.setBackground(new Color(233, 231, 221));

        JLabel titulo = new JLabel("Relatórios da Eleição");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));

        labelEleicao = new JLabel("Carregando eleição...");
        labelEleicao.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JPanel painelTextos = new JPanel();
        painelTextos.setLayout(new BoxLayout(
                painelTextos, BoxLayout.Y_AXIS
        ));
        painelTextos.setBackground(new Color(233, 231, 221));

        painelTextos.add(titulo);
        painelTextos.add(Box.createVerticalStrut(8));
        painelTextos.add(labelEleicao);

        JButton botaoAtualizar = new JButton("Atualizar relatórios");
        botaoAtualizar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        botaoAtualizar.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        botaoAtualizar.addActionListener(e -> carregarRelatorios());

        JButton botaoVoltar = new JButton("Voltar");
        botaoVoltar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        botaoVoltar.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        botaoVoltar.addActionListener(e -> dispose());

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelBotoes.setBackground(new Color(233, 231, 221));
        painelBotoes.add(botaoAtualizar);
        painelBotoes.add(botaoVoltar);

        painelSuperior.add(painelTextos, BorderLayout.CENTER);
        painelSuperior.add(painelBotoes, BorderLayout.EAST);

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabelaCandidatos = criarTabela();
        tabelaVencedores = criarTabela();
        tabelaCargos = criarTabela();
        tabelaParticipacao = criarTabela();
        tabelaBrancosNulos = criarTabela();
        tabelaRegioes = criarTabela();

        abas.addTab(
                "Candidatos",
                criarPainelTabela(tabelaCandidatos)
        );

        abas.addTab(
                "Vencedores",
                criarPainelTabela(tabelaVencedores)
        );

        abas.addTab(
                "Por cargo",
                criarPainelTabela(tabelaCargos)
        );

        abas.addTab(
                "Participação",
                criarPainelTabela(tabelaParticipacao)
        );

        abas.addTab(
                "Brancos e nulos",
                criarPainelTabela(tabelaBrancosNulos)
        );

        abas.addTab(
                "Por região",
                criarPainelTabela(tabelaRegioes)
        );

        painelPrincipal.add(painelSuperior, BorderLayout.NORTH);
        painelPrincipal.add(abas, BorderLayout.CENTER);

        setContentPane(painelPrincipal);
    }

    // Cria uma tabela não editável.
    private JTable criarTabela() {

        JTable tabela = new JTable();

        tabela.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabela.setRowHeight(27);
        tabela.setAutoCreateRowSorter(true);
        tabela.setFillsViewportHeight(true);

        tabela.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 14)
        );

        return tabela;
    }

    // Coloca a tabela dentro de uma área com rolagem.
    private JScrollPane criarPainelTabela(JTable tabela) {

        JScrollPane painel = new JScrollPane(tabela);

        painel.setBorder(
                BorderFactory.createEmptyBorder(10, 5, 5, 5)
        );

        return painel;
    }

    // Executa as seis consultas e atualiza as tabelas.
    private void carregarRelatorios() {

        try {

            String[] eleicao = relatorioDAO.buscarUltimaEleicao();

            if (eleicao == null) {

                labelEleicao.setText("Nenhuma eleição cadastrada.");

                tabelaCandidatos.setModel(
                        new javax.swing.table.DefaultTableModel()
                );
                tabelaVencedores.setModel(
                        new javax.swing.table.DefaultTableModel()
                );
                tabelaCargos.setModel(
                        new javax.swing.table.DefaultTableModel()
                );
                tabelaParticipacao.setModel(
                        new javax.swing.table.DefaultTableModel()
                );
                tabelaBrancosNulos.setModel(
                        new javax.swing.table.DefaultTableModel()
                );
                tabelaRegioes.setModel(
                        new javax.swing.table.DefaultTableModel()
                );

                return;
            }

            int idEleicao = Integer.parseInt(eleicao[0]);

            labelEleicao.setText(
                    "Eleição: " + eleicao[1]
                    + "     |     Status: " + eleicao[2]
                    + "     |     Código: " + idEleicao
            );

            tabelaCandidatos.setModel(
                    relatorioDAO.consultarCandidatos(idEleicao)
            );

            tabelaVencedores.setModel(
                    relatorioDAO.consultarVencedores(idEleicao)
            );

            tabelaCargos.setModel(
                    relatorioDAO.consultarPorCargo(idEleicao)
            );

            tabelaParticipacao.setModel(
                    relatorioDAO.consultarParticipacao(idEleicao)
            );

            tabelaBrancosNulos.setModel(
                    relatorioDAO.consultarBrancosNulos(idEleicao)
            );

            tabelaRegioes.setModel(
                    relatorioDAO.consultarRegioes(idEleicao)
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível carregar os relatórios.\n\n"
                    + e.getMessage(),
                    "Erro ao consultar o banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
