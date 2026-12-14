package MansionZombie.DDiseño;

public abstract class Personaje {

    protected int puntosVida;
    protected int puntosAtaque;

    public int getPuntosVida() {
        return puntosVida;
    }

    public int getPuntosAtaque() {
        return puntosAtaque;
    }

    public int tirarDado() {
        return (int) (Math.random() * puntosAtaque) + 1;
    }

    public void recibirDanio(int danio) {
        puntosVida -= danio;
    }

    public boolean estaMuerto() {
        return puntosVida <= 0;
    }

    @Override
    public String toString() {
        return "/npuntosVida=" + puntosVida + ", puntosAtaque=" + puntosAtaque + '}';
    }

}
