package MansionZombie;

import MansionZombie.DDiseño.Personaje;

public class Superviviente extends Personaje {

    private static final int VIDA_MAXIMA = 20;
    private static final int CURA_BOTIQUIN = 4;
    private boolean botiquin = false;
    private int armas = 0;
    private int protecciones = 0;

    public Superviviente() {
        this.puntosVida = VIDA_MAXIMA;
        this.puntosAtaque = 4;
    }
    
    public int atacar() {
        return tirarDado() + armas;
    }

    @Override
    public void recibirDanio(int danio) {
        super.recibirDanio(Math.max(0, danio - protecciones));
    }

    public void curarse() {
        if (botiquin) {
            puntosVida = Math.min(VIDA_MAXIMA, puntosVida + CURA_BOTIQUIN);
            botiquin = false;
        }
    }

    public boolean cogerBotiquin() {
        if (botiquin) {
            return false;
        }
        botiquin = true;
        return true;
    }

    public void anadirArma() {
        armas++;
    }

    public void anadirProteccion() {
        protecciones++;
    }

    public boolean tieneBotiquin() {
        return botiquin;
    }

    public int getArmas() {
        return armas;
    }

    public int getProtecciones() {
        return protecciones;
    }
}
