package MansionZombie;

import MansionZombie.DDiseño.ResultadoBusqueda;
import MansionZombie.DDiseño.Dificultad;

public class Juego {

    private static final int INTENTOS_POR_HABITACION = 3;

    private final Dificultad dificultad;
    private final Superviviente superviviente = new Superviviente();
    private int habitacion = 1;
    private int intentos = INTENTOS_POR_HABITACION;
    private int zombies = 1;

    public Juego(Dificultad dificultad) {
        this.dificultad = dificultad;
    }

    public boolean puedeLuchar() {
        return zombies > 0;
    }

    public boolean puedeBuscar() {
        return zombies == 0 && intentos > 0;
    }

    public boolean puedeAvanzar() {
        return zombies == 0;
    }

    public boolean puedeCurarse() {
        return zombies == 0 && superviviente.tieneBotiquin();
    }

    public String rondaCombate(Zombie zombie) {
        int ataque = superviviente.atacar();
        zombie.recibirDanio(ataque);
        String texto = "> El superviviente ataca con valor " + ataque + ".\n";

        if (zombie.estaMuerto()) {
            zombies--;
        } else {
            int golpe = zombie.tirarDado();
            superviviente.recibirDanio(golpe);
            texto += "> El zombie ataca con valor " + golpe + ".\n";
        }
        return texto;
    }

    public ResultadoBusqueda buscar() {
        intentos--;
        int dado = tirarDado100();

        if (dado <= 75) {
            return hacerRuido();
        }
        if (dado <= 90) {
            return superviviente.cogerBotiquin()
                    ? ResultadoBusqueda.BOTIQUIN
                    : ResultadoBusqueda.BOTIQUIN_REPETIDO;
        }
        if (dado <= 95) {
            superviviente.anadirProteccion();
            return ResultadoBusqueda.PROTECCION;
        }
        superviviente.anadirArma();
        return ResultadoBusqueda.ARMA;
    }

    private ResultadoBusqueda hacerRuido() {
        int dado = tirarDado100();
        if (dado <= 40) {
            return ResultadoBusqueda.SIN_EFECTO;
        }
        if (dado <= 80) {
            zombies++;
            return ResultadoBusqueda.UN_ZOMBIE;
        }
        zombies += 2;
        return ResultadoBusqueda.DOS_ZOMBIES;
    }

    private int tirarDado100() {
        return (int) (Math.random() * 100) + 1;
    }

    public boolean avanzar() {
        if (habitacion == dificultad.getHabitaciones()) {
            return true;
        }
        habitacion++;
        zombies = 1;
        intentos = INTENTOS_POR_HABITACION;
        return false;
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public Superviviente getSuperviviente() {
        return superviviente;
    }

    public int getHabitacion() {
        return habitacion;
    }

    public int getIntentos() {
        return intentos;
    }

    public int getZombies() {
        return zombies;
    }
}
