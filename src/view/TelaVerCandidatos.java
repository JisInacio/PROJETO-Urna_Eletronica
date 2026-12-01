
package view;

import dao.CandidatoDAO;
import java.awt.Color;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.JLabel;
import javax.swing.table.DefaultTableCellRenderer;
import model.Candidato;

public class TelaVerCandidatos extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaVerCandidatos.class.getName());
    
    private TelaSistema telaSistema;
    private final CandidatoDAO candidatoDAO = new CandidatoDAO();
    private TelaGerenciar telaGerenciar;
    private String operacao = "VISUALIZAR";
    private boolean carregandoFiltros = false;
    private JLabel labelQuantidade;
    
    

        public TelaVerCandidatos() {
        this(null);
    }

    public TelaVerCandidatos(TelaSistema telaSistema) {
        initComponents();

        this.telaSistema = telaSistema;

        configurarTela();
        carregarFiltros();
        atualizarTabela();
    }
    
    public TelaVerCandidatos(TelaGerenciar telaGerenciar, String operacao) {

        initComponents();

        this.telaGerenciar = telaGerenciar;
        this.operacao = operacao;

        configurarTela();
        carregarFiltros();
        atualizarTabela();
    }
    
    // Configura a aparência inicial da tela.
    private void configurarTela() {

        setTitle("Consulta de Candidatos");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {

                if (telaGerenciar != null) {
                    telaGerenciar.setLocationRelativeTo(null);
                    telaGerenciar.setVisible(true);

                } else if (telaSistema != null) {
                    telaSistema.setLocationRelativeTo(null);
                    telaSistema.setVisible(true);
                }
            }
        });

        // Barra de pesquisa.
        campoBarraPesquisa.setFont(new java.awt.Font("Segoe UI", 0, 15));
        campoBarraPesquisa.setBorder(
                javax.swing.BorderFactory.createCompoundBorder(
                        javax.swing.BorderFactory.createLineBorder(
                                new Color(190, 190, 180)),
                        javax.swing.BorderFactory.createEmptyBorder(5, 10, 5, 10)
                )
        );

        // Filtros.
        comboCargo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        comboPartido.setFont(new java.awt.Font("Segoe UI", 0, 14));

        // Tabela.
        configurarTabela();

        // Botão Voltar.
        botaoVoltar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        botaoVoltar.setBackground(new Color(55, 75, 65));
        botaoVoltar.setForeground(Color.WHITE);
        botaoVoltar.setFocusPainted(false);
        botaoVoltar.setBorderPainted(false);
        botaoVoltar.setCursor(new java.awt.Cursor(
                java.awt.Cursor.HAND_CURSOR));

        // Quantidade de candidatos.
        labelQuantidade = new JLabel("Candidatos encontrados: 0");
        labelQuantidade.setFont(new java.awt.Font("Segoe UI", 1, 13));
        labelQuantidade.setForeground(new Color(55, 75, 65));

        jPanel1.add(labelQuantidade,
                new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 640, 400, 25));

        // Placeholder.
        configurarPlaceholderPesquisa();
        
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    selecionarCandidato();
                }
            }
        });
    }
    
    private void editarCandidato(int idCandidato) {

        try {
            Candidato candidato = candidatoDAO.buscarPorId(idCandidato);

            if (candidato == null) {
                JOptionPane.showMessageDialog(this,
                        "Candidato não encontrado.");
                return;
            }

            // Abre o cadastro preenchido com os dados do candidato.
            new TelaCadastroDeCandidato(telaGerenciar, candidato).setVisible(true);

            this.dispose();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Erro ao buscar candidato: " + e.getMessage());
        }
    }

    

    // Configura as colunas e a aparência da tabela.
    private void configurarTabela() {

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "Nome do candidato",
                    "Número",
                    "Partido",
                    "Cargo",
                    "ID"
                }
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        jTable1.setModel(modelo);

        jTable1.setFont(new java.awt.Font("Segoe UI", 0, 14));
        jTable1.setRowHeight(38);
        jTable1.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);

        jTable1.setSelectionBackground(new Color(190, 210, 190));
        jTable1.setSelectionForeground(new Color(35, 55, 40));

        jTable1.setShowVerticalLines(false);
        jTable1.setShowHorizontalLines(true);
        jTable1.setGridColor(new Color(225, 225, 215));
        jTable1.setFillsViewportHeight(true);

        // Cabeçalho personalizado.
        DefaultTableCellRenderer renderizadorCabecalho
                = new DefaultTableCellRenderer();

        renderizadorCabecalho.setHorizontalAlignment(JLabel.LEFT);
        renderizadorCabecalho.setBackground(new Color(55, 75, 65));
        renderizadorCabecalho.setForeground(Color.WHITE);
        renderizadorCabecalho.setFont(
                new java.awt.Font("Segoe UI", 1, 14));
        renderizadorCabecalho.setOpaque(true);

        jTable1.getTableHeader().setDefaultRenderer(
                renderizadorCabecalho);

        jTable1.getTableHeader().setReorderingAllowed(false);
        jTable1.getTableHeader().setPreferredSize(
                new java.awt.Dimension(0, 38));

        // Linhas alternadas.
        DefaultTableCellRenderer renderizadorCelulas
                = new DefaultTableCellRenderer() {

            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable tabela,
                    Object valor,
                    boolean selecionado,
                    boolean foco,
                    int linha,
                    int coluna) {

                super.getTableCellRendererComponent(
                        tabela, valor, selecionado, foco, linha, coluna);

                if (selecionado) {
                    setBackground(new Color(190, 210, 190));
                    setForeground(new Color(35, 55, 40));
                } else {
                    if (linha % 2 == 0) {
                        setBackground(Color.WHITE);
                    } else {
                        setBackground(new Color(242, 241, 234));
                    }

                    setForeground(Color.BLACK);
                }

                setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));

                return this;
            }
        };

        for (int i = 0; i < jTable1.getColumnCount(); i++) {
            jTable1.getColumnModel().getColumn(i)
                    .setCellRenderer(renderizadorCelulas);
        }

        // Largura das colunas.
        jTable1.getColumnModel().getColumn(0).setPreferredWidth(300);
        jTable1.getColumnModel().getColumn(1).setPreferredWidth(120);
        jTable1.getColumnModel().getColumn(2).setPreferredWidth(430);
        jTable1.getColumnModel().getColumn(3).setPreferredWidth(200);

        
        // Oculta a coluna do ID, mas mantém o dado na tabela.
        jTable1.getColumnModel().getColumn(4).setMinWidth(0);
        jTable1.getColumnModel().getColumn(4).setMaxWidth(0);
        jTable1.getColumnModel().getColumn(4).setPreferredWidth(0);
        
        // Área de rolagem.
        jScrollPane2.setBorder(
                javax.swing.BorderFactory.createLineBorder(
                        new Color(190, 190, 180)));
    }

    
    
    // Retorna o ID do candidato selecionado na tabela.
    private int obterIdSelecionado() {

        int linha = jTable1.getSelectedRow();

        if (linha == -1) {
            return -1;
        }

        return (int) jTable1.getValueAt(linha, 4);
    }
    
    private void selecionarCandidato() {

        int idCandidato = obterIdSelecionado();

        if (idCandidato == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecione um candidato primeiro.");
            return;
        }

        if (operacao.equals("VISUALIZAR")) {
            JOptionPane.showMessageDialog(this,
                    "Candidato selecionado: " + idCandidato);
        } else if (operacao.equals("EDITAR")) {
            editarCandidato(idCandidato);
        } else if (operacao.equals("EXCLUIR")) {
            excluirCandidato(idCandidato);
        }
    }
    
    private void excluirCandidato(int idCandidato) {

        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza de que deseja excluir este candidato?\n"
                + "Ele será removido definitivamente do banco de dados.",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (candidatoDAO.excluir(idCandidato)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Candidato excluído com sucesso!",
                        "Exclusão concluída",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                // Já recebeu votos: não pode ser apagado do banco.
                candidatoDAO.desativar(idCandidato);

                JOptionPane.showMessageDialog(
                        this,
                        "Este candidato já recebeu votos, por isso não pode\n"
                        + "ser apagado do banco (os votos dele ficariam sem\n"
                        + "candidato nos resultados).\n"
                        + "Ele foi desativado e não aparece mais na lista.",
                        "Candidato desativado",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

            carregarFiltros();
            atualizarTabela();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao excluir candidato: " + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    // Carrega os cargos e partidos existentes no banco.
    private void carregarFiltros() {

        carregandoFiltros = true;

        try {

            comboCargo.removeAllItems();
            comboPartido.removeAllItems();

            comboCargo.addItem("Todos");
            comboPartido.addItem("Todos");

            ArrayList<String> cargos =
                    candidatoDAO.listarCargosParaFiltro();

            for (String cargo : cargos) {
                comboCargo.addItem(cargo);
            }

            ArrayList<String> partidos =
                    candidatoDAO.listarPartidosParaFiltro();

            for (String partido : partidos) {
                comboPartido.addItem(partido);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao carregar os filtros: " + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {
            carregandoFiltros = false;
        }
    }

        // Atualiza a tabela conforme a pesquisa e os filtros.
    private void atualizarTabela() {

        try {

            String pesquisa = campoBarraPesquisa.getText().trim();

            if (pesquisa.equals(PLACEHOLDER_PESQUISA)) {
                pesquisa = "";
            }

            String cargo = comboCargo.getSelectedItem() == null
                    ? "Todos"
                    : comboCargo.getSelectedItem().toString();

            String partido = comboPartido.getSelectedItem() == null
                    ? "Todos"
                    : comboPartido.getSelectedItem().toString();

            ArrayList<Object[]> candidatos
                    = candidatoDAO.listarParaTabela(
                            pesquisa, cargo, partido
                    );

            DefaultTableModel modelo
                    = (DefaultTableModel) jTable1.getModel();

            modelo.setRowCount(0);

            for (Object[] candidato : candidatos) {
                modelo.addRow(candidato);
            }

            // Atualiza a quantidade de candidatos encontrados.
            int quantidade = candidatos.size();

            if (quantidade == 1) {
                labelQuantidade.setText("1 candidato encontrado");
            } else {
                labelQuantidade.setText(
                        quantidade + " candidatos encontrados");
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao carregar os candidatos: " + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // Atualiza a tabela quando a pesquisa é modificada.
    private void pesquisarCandidatos() {

        if (!carregandoFiltros) {
            atualizarTabela();
        }
    }
    
    
        private final String PLACEHOLDER_PESQUISA
            = "Pesquisar por nome ou número...";

    private void configurarPlaceholderPesquisa() {

        campoBarraPesquisa.setText(PLACEHOLDER_PESQUISA);
        campoBarraPesquisa.setForeground(Color.GRAY);

        campoBarraPesquisa.addFocusListener(new java.awt.event.FocusAdapter() {

            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {

                if (campoBarraPesquisa.getText().equals(PLACEHOLDER_PESQUISA)) {
                    campoBarraPesquisa.setText("");
                    campoBarraPesquisa.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {

                if (campoBarraPesquisa.getText().trim().isEmpty()) {
                    campoBarraPesquisa.setText(PLACEHOLDER_PESQUISA);
                    campoBarraPesquisa.setForeground(Color.GRAY);
                }
            }
        });
    }

    

    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        campoBarraPesquisa = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        comboPartido = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        comboCargo = new javax.swing.JComboBox<>();
        botaoVoltar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(233, 231, 221));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        campoBarraPesquisa.addActionListener(this::campoBarraPesquisaActionPerformed);
        campoBarraPesquisa.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                campoBarraPesquisaKeyReleased(evt);
            }
        });
        jPanel1.add(campoBarraPesquisa, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 70, 1110, 40));

        jLabel1.setBackground(new java.awt.Color(0, 0, 0));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Candidatos cadastrados");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 20, -1, -1));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setText("Partido");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 130, -1, -1));

        comboPartido.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        comboPartido.addActionListener(this::comboPartidoActionPerformed);
        jPanel1.add(comboPartido, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 160, 540, 40));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setText("Cargo");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 130, -1, -1));

        comboCargo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        comboCargo.addActionListener(this::comboCargoActionPerformed);
        jPanel1.add(comboCargo, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 160, 550, 40));

        botaoVoltar.setBackground(new java.awt.Color(255, 51, 51));
        botaoVoltar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        botaoVoltar.setText("Voltar");
        botaoVoltar.addActionListener(this::botaoVoltarActionPerformed);
        jPanel1.add(botaoVoltar, new org.netbeans.lib.awtextra.AbsoluteConstraints(1030, 640, 100, 30));

        jScrollPane2.setToolTipText("");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(jTable1);

        jPanel1.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 230, 1120, 400));
        jScrollPane2.getAccessibleContext().setAccessibleName("");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 1182, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 694, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void botaoVoltarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoVoltarActionPerformed

        if (telaGerenciar != null) {
            telaGerenciar.setVisible(true);
            telaGerenciar.setLocationRelativeTo(null);
        } else if (telaSistema != null) {
            telaSistema.setVisible(true);
            telaSistema.setLocationRelativeTo(null);
        }

        dispose();


    }//GEN-LAST:event_botaoVoltarActionPerformed

    private void campoBarraPesquisaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_campoBarraPesquisaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_campoBarraPesquisaActionPerformed

    private void campoBarraPesquisaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_campoBarraPesquisaKeyReleased
        pesquisarCandidatos();

    }//GEN-LAST:event_campoBarraPesquisaKeyReleased

    private void comboCargoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboCargoActionPerformed
        pesquisarCandidatos();

    }//GEN-LAST:event_comboCargoActionPerformed

    private void comboPartidoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboPartidoActionPerformed
        pesquisarCandidatos();

    }//GEN-LAST:event_comboPartidoActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new TelaVerCandidatos().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton botaoVoltar;
    private javax.swing.JTextField campoBarraPesquisa;
    private javax.swing.JComboBox<String> comboCargo;
    private javax.swing.JComboBox<String> comboPartido;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
