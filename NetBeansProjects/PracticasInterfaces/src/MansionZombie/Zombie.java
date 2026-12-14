package MansionZombie;
import MansionZombie.DDiseño.Personaje;


public class Zombie extends Personaje{

    protected int habitacion;
    
    public Zombie(int habitacion) {
        puntosVida = (int) (Math.random() * 2) + 2 + (habitacion - 1);
        puntosAtaque = (int) (Math.random() * 2) + 2 + (habitacion - 1);
    }  
}
