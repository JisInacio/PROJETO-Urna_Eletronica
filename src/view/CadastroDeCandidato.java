package view;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author Aluno
 */
public class CadastroDeCandidato extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(CadastroDeCandidato.class.getName());

    private String caminhoFotoCandidato;
    private String caminhoFotoVice;
    
    public CadastroDeCandidato() {
        initComponents();
        jComboBox1.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected javax.swing.JButton createArrowButton() {
                javax.swing.JButton botao = new javax.swing.plaf.basic.BasicArrowButton(
                        javax.swing.SwingConstants.SOUTH,
                        java.awt.Color.WHITE, // Fundo do botão
                        java.awt.Color.WHITE, // Sombra interna
                        java.awt.Color.DARK_GRAY, // Cor da setinha
                        java.awt.Color.WHITE // Brilho
                );
                botao.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 1, 0, 0, java.awt.Color.LIGHT_GRAY));
                return botao;
            }

            @Override
            protected javax.swing.plaf.basic.ComboPopup createPopup() {
                javax.swing.plaf.basic.BasicComboPopup popup = new javax.swing.plaf.basic.BasicComboPopup(comboBox);
                popup.getList().setBackground(java.awt.Color.WHITE);
                popup.getList().setForeground(java.awt.Color.BLACK);
                popup.getList().setSelectionBackground(new java.awt.Color(230, 230, 230));
                popup.getList().setSelectionForeground(java.awt.Color.BLACK);
                popup.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.GRAY));
                return popup;
            }

            @Override
            public void paintCurrentValueBackground(java.awt.Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                g.setColor(java.awt.Color.WHITE);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            public void paintCurrentValue(java.awt.Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
                javax.swing.ListCellRenderer renderer = comboBox.getRenderer();
                java.awt.Component c = renderer.getListCellRendererComponent(
                        listBox, comboBox.getSelectedItem(), -1, false, false
                );
                c.setFont(comboBox.getFont());
                c.setForeground(java.awt.Color.BLACK);
                c.setBackground(java.awt.Color.WHITE);
                currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height, c instanceof javax.swing.JPanel);
            }
        });
        jComboBox1.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.GRAY));
        jComboBox1.setBackground(java.awt.Color.WHITE);
        jComboBox1.setOpaque(true);
        // Vice começa oculto; só aparece se marcar "Sim"
        mostrarVice(false);
        jRadioButton2.addActionListener(evt -> mostrarVice(true));

        // Clique nas fotos para selecionar a imagem
        configurarSelecaoFoto(labelFoto1); // foto do vice
        configurarSelecaoFoto(labelFoto2); // foto do candidato
        
    }
        // Verifica se todos os campos obrigatórios foram preenchidos
    private boolean validarCampos() {
        if (jTextField1.getText().trim().isEmpty() || jTextField1.getText().equals("Nome do Cadidato")) {
            javax.swing.JOptionPane.showMessageDialog(this, "Preencha o nome completo do candidato.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
            jTextField1.requestFocus();
            return false;
        }
        if (jTextField2.getText().trim().isEmpty() || jTextField2.getText().equals("000.000.000-00")) {
            javax.swing.JOptionPane.showMessageDialog(this, "Preencha o CPF.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
            jTextField2.requestFocus();
            return false;
        }
        if (jTextField3.getText().trim().isEmpty() || jTextField3.getText().equals("00")) {
            javax.swing.JOptionPane.showMessageDialog(this, "Preencha o número do candidato.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
            jTextField3.requestFocus();
            return false;
        }
        if (jTextField4.getText().trim().isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Preencha o partido.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
            jTextField4.requestFocus();
            return false;
        }
        if (labelFoto2.getIcon() == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecione a fotografia do candidato.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!jRadioButton2.isSelected() && !jRadioButton3.isSelected()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Informe se o candidato possui vice.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Só valida o vice se marcou "Sim"
        if (jRadioButton2.isSelected()) {
            if (jTextField5.getText().trim().isEmpty() || jTextField5.getText().equals("Nome do Vice")) {
                javax.swing.JOptionPane.showMessageDialog(this, "Preencha o nome do vice.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
                jTextField5.requestFocus();
                return false;
            }
            if (labelFoto1.getIcon() == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Selecione a fotografia do vice.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }
        return true;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        labelFoto1 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jRadioButton2 = new javax.swing.JRadioButton();
        jRadioButton3 = new javax.swing.JRadioButton();
        jPanel5 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        labelFoto2 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(233, 231, 221));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 0, 0));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 38)); // NOI18N
        jLabel4.setText("Cadastro de Candidato");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("Cargo da candidatura");
        jPanel3.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 84, -1, 33));

        jComboBox1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Presidente", "Deputado Estadual", "Deputado Federal", "Governador" }));
        jPanel3.add(jComboBox1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 119, 1052, 35));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setText("Dados do candidato");
        jPanel3.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 166, -1, 33));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel3.setText("Nome Completo");
        jPanel3.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 211, 221, 32));

        jTextField1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jTextField1.setText("Nome do Cadidato");
        jTextField1.addActionListener(this::jTextField1ActionPerformed);
        jPanel3.add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 245, 1052, 35));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel5.setText("CPF");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 292, 221, 32));

        jTextField2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jTextField2.setText("000.000.000-00");
        jPanel3.add(jTextField2, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 326, 1052, 38));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel6.setText("  Número");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 370, 221, 32));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel7.setText("Partido");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(556, 370, 221, 32));

        jTextField3.setText("00");
        jPanel3.add(jTextField3, new org.netbeans.lib.awtextra.AbsoluteConstraints(14, 404, 530, 41));

        jTextField4.addActionListener(this::jTextField4ActionPerformed);
        jPanel3.add(jTextField4, new org.netbeans.lib.awtextra.AbsoluteConstraints(556, 404, 510, 41));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel8.setText("Fotografia do vice :");
        jLabel8.setEnabled(false);
        jPanel3.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 540, 250, 80));

        labelFoto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelFoto1.setText("Selecionar Foto");
        labelFoto1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        labelFoto1.setEnabled(false);
        labelFoto1.setOpaque(true);
        jPanel3.add(labelFoto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 530, 130, 110));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setText("O cadidato possui vice?");
        jPanel3.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(333, 494, -1, 33));

        jPanel4.setBackground(new java.awt.Color(0, 0, 0));
        jPanel4.setPreferredSize(new java.awt.Dimension(3, 175));

        jPanel6.setBackground(new java.awt.Color(0, 0, 0));
        jPanel6.setPreferredSize(new java.awt.Dimension(3, 175));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 175, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel4Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        jPanel3.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(324, 463, -1, -1));

        buttonGroup1.add(jRadioButton2);
        jRadioButton2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jRadioButton2.setText("Sim");
        jPanel3.add(jRadioButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(403, 539, -1, -1));

        buttonGroup1.add(jRadioButton3);
        jRadioButton3.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jRadioButton3.setText("Não");
        jRadioButton3.addActionListener(this::jRadioButton3ActionPerformed);
        jPanel3.add(jRadioButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(403, 575, 60, -1));

        jPanel5.setBackground(new java.awt.Color(0, 0, 0));
        jPanel5.setPreferredSize(new java.awt.Dimension(3, 175));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 175, Short.MAX_VALUE)
        );

        jPanel3.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(1080, 470, -1, -1));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        jLabel10.setText("Nome Completo");
        jLabel10.setEnabled(false);
        jPanel3.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 460, 221, 32));

        jTextField5.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jTextField5.setText("Nome do Vice");
        jTextField5.setEnabled(false);
        jTextField5.addActionListener(this::jTextField5ActionPerformed);
        jPanel3.add(jTextField5, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 490, 466, 35));

        labelFoto2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        labelFoto2.setText("Selecionar Foto");
        labelFoto2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        labelFoto2.setOpaque(true);
        jPanel3.add(labelFoto2, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 500, 120, 140));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel11.setText("Fotografia do candidato");
        jPanel3.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 463, -1, 33));

        jButton1.setBackground(new java.awt.Color(255, 51, 51));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("CANCELAR");
        jButton1.addActionListener(this::jButton1ActionPerformed);
        jPanel3.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 600, 120, 30));

        jButton2.setBackground(new java.awt.Color(51, 255, 0));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("CADASTRAR");
        jButton2.addActionListener(this::jButton2ActionPerformed);
        jPanel3.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 540, 120, 30));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 1098, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 1110, 660));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 1150, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 720, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField4ActionPerformed

    private void jRadioButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton3ActionPerformed
        mostrarVice(false);
    }//GEN-LAST:event_jRadioButton3ActionPerformed

    private void jTextField5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField5ActionPerformed

    }//GEN-LAST:event_jTextField5ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        int resp = javax.swing.JOptionPane.showConfirmDialog(this, "Deseja cancelar o cadastro?", "Cancelar", javax.swing.JOptionPane.YES_NO_OPTION);
        if (resp == javax.swing.JOptionPane.YES_OPTION) {
            dispose();
        }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
    if (validarCampos()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Candidato cadastrado com sucesso!");
        // aqui entra o código que salva os dados
    }
    }//GEN-LAST:event_jButton2ActionPerformed

    // Mostra ou oculta os campos do vice
    private void mostrarVice(boolean mostrar) {
        jLabel8.setVisible(mostrar);
        labelFoto1.setVisible(mostrar);
        jLabel10.setVisible(mostrar);
        jTextField5.setVisible(mostrar);

        jLabel8.setEnabled(mostrar);
        labelFoto1.setEnabled(mostrar);
        jLabel10.setEnabled(mostrar);
        jTextField5.setEnabled(mostrar);
    }

    // Deixa o label clicável para escolher uma foto
    private void configurarSelecaoFoto(javax.swing.JLabel label) {
        label.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        label.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (label.isEnabled()) {
                    selecionarFoto(label);
                }
            }
        });
    }

    // Abre o seletor de arquivos e exibe a imagem escolhida no label
    private void selecionarFoto(javax.swing.JLabel label) {

    javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();

    chooser.setDialogTitle("Selecionar Foto");

    chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Imagens (*.jpg, *.jpeg, *.png, *.gif)",
            "jpg", "jpeg", "png", "gif"
    ));

    if (chooser.showOpenDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {

        java.io.File arquivo = chooser.getSelectedFile();

        javax.swing.ImageIcon icone = new javax.swing.ImageIcon(arquivo.getAbsolutePath());

        if (icone.getIconWidth() <= 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Não foi possível carregar a imagem.");
            return;
        }

        java.awt.Image imagem = icone.getImage().getScaledInstance(
                label.getWidth() - 2,
                label.getHeight() - 2,
                java.awt.Image.SCALE_SMOOTH
        );

        label.setIcon(new javax.swing.ImageIcon(imagem));
        label.setText("");

        if (label == labelFoto2) {
            caminhoFotoCandidato = arquivo.getAbsolutePath();
        } else if (label == labelFoto1) {
            caminhoFotoVice = arquivo.getAbsolutePath();
        }
    }
}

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
        java.awt.EventQueue.invokeLater(() -> new CadastroDeCandidato().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JRadioButton jRadioButton3;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JLabel labelFoto1;
    private javax.swing.JLabel labelFoto2;
    // End of variables declaration//GEN-END:variables
}
