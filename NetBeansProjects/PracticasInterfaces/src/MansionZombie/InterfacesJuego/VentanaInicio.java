
package MansionZombie.InterfacesJuego;

import MansionZombie.DDiseño.Dificultad;
import MansionZombie.Juego;

/**
 *
 * @author Alumno Mañana
 */
public class VentanaInicio extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaInicio.class.getName());

    public VentanaInicio() {
        initComponents();
        setLocationRelativeTo(null);
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnVerHistorico = new javax.swing.JButton();
        btnCargarPartida = new javax.swing.JButton();
        btnJugar = new javax.swing.JButton();
        boxDificultad = new javax.swing.JComboBox<>();
        lblFondoMenuPrincipal = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Mansión Zombie");
        setResizable(false);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnVerHistorico.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnVerHistorico.setText("Ver histórico");
        btnVerHistorico.addActionListener(this::btnVerHistoricoActionPerformed);
        getContentPane().add(btnVerHistorico, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 250, -1, -1));

        btnCargarPartida.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCargarPartida.setText("CargarPartida");
        btnCargarPartida.addActionListener(this::btnCargarPartidaActionPerformed);
        getContentPane().add(btnCargarPartida, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 250, -1, -1));

        btnJugar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnJugar.setText("Jugar");
        btnJugar.addActionListener(this::btnJugarActionPerformed);
        getContentPane().add(btnJugar, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 110, -1, -1));

        boxDificultad.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        boxDificultad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "FACIL", "MEDIO", "DIFICIL" }));
        getContentPane().add(boxDificultad, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 150, -1, -1));

        lblFondoMenuPrincipal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFondoMenuPrincipal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/images.jpg"))); // NOI18N
        getContentPane().add(lblFondoMenuPrincipal, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, -30, 400, 340));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnJugarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnJugarActionPerformed
        Dificultad dificultad = Dificultad.valueOf((String) boxDificultad.getSelectedItem());
        Juego juego = new Juego(dificultad);
        javax.swing.JOptionPane.showMessageDialog(this, "Partida creada: " + juego.getDificultad().getHabitaciones() + " habitaciones");
    }//GEN-LAST:event_btnJugarActionPerformed

    private void btnCargarPartidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarPartidaActionPerformed
        javax.swing.JOptionPane.showMessageDialog(this, "fdas");
    }//GEN-LAST:event_btnCargarPartidaActionPerformed

    private void btnVerHistoricoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerHistoricoActionPerformed
        javax.swing.JOptionPane.showMessageDialog(this, "fdas");
    }//GEN-LAST:event_btnVerHistoricoActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new VentanaInicio().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> boxDificultad;
    private javax.swing.JButton btnCargarPartida;
    private javax.swing.JButton btnJugar;
    private javax.swing.JButton btnVerHistorico;
    private javax.swing.JLabel lblFondoMenuPrincipal;
    // End of variables declaration//GEN-END:variables
}
