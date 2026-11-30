
package view;


import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
public class TelaGerenciar extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TelaGerenciar.class.getName());

    private TelaSistema telaSistema;

    // Cores utilizadas na interface.
    private final Color VERDE = new Color(55, 75, 65);
    private final Color BEGE = new Color(233, 231, 221);
    private final Color BRANCO = new Color(255, 255, 255);
    private final Color CINZA = new Color(105, 105, 105);
    
    public TelaGerenciar() {
        this(null);
    }

    public TelaGerenciar(TelaSistema telaSistema) {
        initComponents();

        this.telaSistema = telaSistema;

        configurarVisual();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);
        setSize(1182, 694);
        setLocationRelativeTo(null);

        // Se fechar pelo X, retorna ao sistema principal.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (TelaGerenciar.this.telaSistema != null) {
                    TelaGerenciar.this.telaSistema.setVisible(true);
                }
            }
        });
    }
    
    private void configurarVisual() {

        // Fundo principal
        jPanel1.setBackground(BEGE);

        // Cabeçalho
        jPanel2.setBackground(VERDE);

        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 36));
        jLabel1.setForeground(BRANCO);

        jLabel2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        jLabel2.setForeground(new Color(230, 235, 230));

        // Painel de candidatos
        jPanel3.setBackground(BRANCO);
        jPanel3.setBorder(
                BorderFactory.createLineBorder(new Color(210, 213, 205), 1)
        );

        // Painel de administradores
        jPanel4.setBackground(BRANCO);
        jPanel4.setBorder(
                BorderFactory.createLineBorder(new Color(210, 213, 205), 1)
        );

        // Títulos
        jLabel3.setFont(new Font("Segoe UI", Font.BOLD, 22));
        jLabel3.setForeground(VERDE);

        jLabel4.setFont(new Font("Segoe UI", Font.BOLD, 22));
        jLabel4.setForeground(VERDE);

        // Mantém as cores, fontes e configurações dos botões
        // definidas pelo próprio NetBeans.
    }

    

    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        botaoCadastrarCandidatos = new javax.swing.JButton();
        botaoEditarCandidato = new javax.swing.JButton();
        botaoExcluirCandidatos = new javax.swing.JButton();
        botaoVisualizarCandidatos = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        botaoCadastrarAdministrador = new javax.swing.JButton();
        botaoEditarAdministrador = new javax.swing.JButton();
        botaoExcluirAdministrador = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(233, 231, 221));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(55, 75, 65));
        jPanel2.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Gerenciamento");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Gerencie os candidatos e os administradores da eleição");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(jLabel1))
                .addContainerGap(708, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addContainerGap(23, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1182, 115));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel3.setBackground(new java.awt.Color(55, 75, 65));
        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel3.setText("Candidatos");

        botaoCadastrarCandidatos.setBackground(new java.awt.Color(55, 75, 65));
        botaoCadastrarCandidatos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        botaoCadastrarCandidatos.setForeground(new java.awt.Color(255, 255, 255));
        botaoCadastrarCandidatos.setText("Cadastrar candidatos");
        botaoCadastrarCandidatos.setFocusable(false);
        botaoCadastrarCandidatos.addActionListener(this::botaoCadastrarCandidatosActionPerformed);

        botaoEditarCandidato.setBackground(new java.awt.Color(55, 75, 65));
        botaoEditarCandidato.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        botaoEditarCandidato.setForeground(new java.awt.Color(255, 255, 255));
        botaoEditarCandidato.setText("Editar Candidatos");
        botaoEditarCandidato.setFocusable(false);
        botaoEditarCandidato.addActionListener(this::botaoEditarCandidatoActionPerformed);

        botaoExcluirCandidatos.setBackground(new java.awt.Color(55, 75, 65));
        botaoExcluirCandidatos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        botaoExcluirCandidatos.setForeground(new java.awt.Color(255, 255, 255));
        botaoExcluirCandidatos.setText("Excluir Candidatos");
        botaoExcluirCandidatos.setFocusable(false);
        botaoExcluirCandidatos.addActionListener(this::botaoExcluirCandidatosActionPerformed);

        botaoVisualizarCandidatos.setBackground(new java.awt.Color(55, 75, 65));
        botaoVisualizarCandidatos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        botaoVisualizarCandidatos.setForeground(new java.awt.Color(255, 255, 255));
        botaoVisualizarCandidatos.setText("Visualizar Candidatos");
        botaoVisualizarCandidatos.setFocusable(false);
        botaoVisualizarCandidatos.addActionListener(this::botaoVisualizarCandidatosActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(jLabel3))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(botaoEditarCandidato, javax.swing.GroupLayout.PREFERRED_SIZE, 446, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(botaoCadastrarCandidatos, javax.swing.GroupLayout.PREFERRED_SIZE, 446, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(botaoExcluirCandidatos, javax.swing.GroupLayout.PREFERRED_SIZE, 446, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(botaoVisualizarCandidatos, javax.swing.GroupLayout.PREFERRED_SIZE, 446, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(30, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel3)
                .addGap(32, 32, 32)
                .addComponent(botaoCadastrarCandidatos, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(botaoEditarCandidato, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addComponent(botaoExcluirCandidatos, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(botaoVisualizarCandidatos, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(108, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(55, 155, 510, 430));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel4.setBackground(new java.awt.Color(55, 75, 65));
        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel4.setText("Administradores");

        botaoCadastrarAdministrador.setBackground(new java.awt.Color(55, 75, 65));
        botaoCadastrarAdministrador.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        botaoCadastrarAdministrador.setForeground(new java.awt.Color(255, 255, 255));
        botaoCadastrarAdministrador.setText("Cadastrar administrador");
        botaoCadastrarAdministrador.setFocusable(false);
        botaoCadastrarAdministrador.addActionListener(this::botaoCadastrarAdministradorActionPerformed);

        botaoEditarAdministrador.setBackground(new java.awt.Color(55, 75, 65));
        botaoEditarAdministrador.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        botaoEditarAdministrador.setForeground(new java.awt.Color(255, 255, 255));
        botaoEditarAdministrador.setText("Editar administrador");
        botaoEditarAdministrador.setFocusable(false);
        botaoEditarAdministrador.addActionListener(this::botaoEditarAdministradorActionPerformed);

        botaoExcluirAdministrador.setBackground(new java.awt.Color(55, 75, 65));
        botaoExcluirAdministrador.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        botaoExcluirAdministrador.setForeground(new java.awt.Color(255, 255, 255));
        botaoExcluirAdministrador.setText("Excluir administrador");
        botaoExcluirAdministrador.setFocusable(false);
        botaoExcluirAdministrador.addActionListener(this::botaoExcluirAdministradorActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(botaoCadastrarAdministrador, javax.swing.GroupLayout.PREFERRED_SIZE, 446, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(botaoEditarAdministrador, javax.swing.GroupLayout.PREFERRED_SIZE, 446, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addGap(27, 27, 27)
                            .addComponent(jLabel4))
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addGap(30, 30, 30)
                            .addComponent(botaoExcluirAdministrador, javax.swing.GroupLayout.PREFERRED_SIZE, 446, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(32, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel4)
                .addGap(49, 49, 49)
                .addComponent(botaoCadastrarAdministrador, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(36, 36, 36)
                .addComponent(botaoEditarAdministrador, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addComponent(botaoExcluirAdministrador, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(142, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(615, 155, 510, 430));

        jButton3.setBackground(new java.awt.Color(220, 218, 207));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton3.setForeground(new java.awt.Color(55, 75, 65));
        jButton3.setText("Voltar ao painel principal");
        jButton3.addActionListener(this::jButton3ActionPerformed);
        jPanel1.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(760, 600, 340, 42));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 1182, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 694, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void botaoEditarAdministradorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoEditarAdministradorActionPerformed
        JOptionPane.showMessageDialog(this,
                "A tela de edição de administradores será implementada na próxima etapa.",
                "Editar administrador",
                JOptionPane.INFORMATION_MESSAGE);
        
    }//GEN-LAST:event_botaoEditarAdministradorActionPerformed

    private void botaoExcluirAdministradorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoExcluirAdministradorActionPerformed
        JOptionPane.showMessageDialog(this,
                "A tela de exclusão de administradores será implementada na próxima etapa.",
                "Excluir administrador",
                JOptionPane.INFORMATION_MESSAGE);

    }//GEN-LAST:event_botaoExcluirAdministradorActionPerformed

    private void botaoCadastrarCandidatosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoCadastrarCandidatosActionPerformed

        if (telaSistema == null) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível retornar ao sistema principal.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        TelaCadastroDeCandidato tela = new TelaCadastroDeCandidato(telaSistema);

        tela.setLocationRelativeTo(null);
        tela.setVisible(true);

        this.dispose();
    
    
        
    }//GEN-LAST:event_botaoCadastrarCandidatosActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        if (telaSistema != null) {
            telaSistema.setLocationRelativeTo(null);
            telaSistema.setVisible(true);
        }

        this.dispose();


    }//GEN-LAST:event_jButton3ActionPerformed

    private void botaoEditarCandidatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoEditarCandidatoActionPerformed
        JOptionPane.showMessageDialog(this,
                "A tela de edição de candidatos será implementada na próxima etapa.",
                "Editar candidato",
                JOptionPane.INFORMATION_MESSAGE);


    }//GEN-LAST:event_botaoEditarCandidatoActionPerformed

    private void botaoExcluirCandidatosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoExcluirCandidatosActionPerformed
        JOptionPane.showMessageDialog(this,
                "A tela de exclusão de candidatos será implementada na próxima etapa.",
                "Excluir candidato",
                JOptionPane.INFORMATION_MESSAGE);

    }//GEN-LAST:event_botaoExcluirCandidatosActionPerformed

    private void botaoVisualizarCandidatosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoVisualizarCandidatosActionPerformed
        if (telaSistema == null) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível abrir a visualização de candidatos.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        TelaVerCandidatos tela = new TelaVerCandidatos(telaSistema);

        tela.setLocationRelativeTo(null);
        tela.setVisible(true);

        this.dispose();

    }//GEN-LAST:event_botaoVisualizarCandidatosActionPerformed

    private void botaoCadastrarAdministradorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botaoCadastrarAdministradorActionPerformed
        JOptionPane.showMessageDialog(this,
                "A tela de cadastro de administradores será implementada na próxima etapa.",
                "Cadastrar administrador",
                JOptionPane.INFORMATION_MESSAGE);

    }//GEN-LAST:event_botaoCadastrarAdministradorActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new TelaGerenciar().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton botaoCadastrarAdministrador;
    private javax.swing.JButton botaoCadastrarCandidatos;
    private javax.swing.JButton botaoEditarAdministrador;
    private javax.swing.JButton botaoEditarCandidato;
    private javax.swing.JButton botaoExcluirAdministrador;
    private javax.swing.JButton botaoExcluirCandidatos;
    private javax.swing.JButton botaoVisualizarCandidatos;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    // End of variables declaration//GEN-END:variables
}
