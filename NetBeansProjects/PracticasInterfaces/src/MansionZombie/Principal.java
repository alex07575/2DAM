package MansionZombie;

import MansionZombie.InterfacesJuego.VentanaInicio;

public class Principal {

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new VentanaInicio().setVisible(true));
    }
}
