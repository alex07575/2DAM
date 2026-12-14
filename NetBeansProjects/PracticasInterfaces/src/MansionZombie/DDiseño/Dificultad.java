package MansionZombie.DDiseño;

public enum Dificultad {
    FACIL(5), MEDIO(7), DIFICIL(10);

    private final int habitaciones;

    Dificultad(int habitaciones) {
        this.habitaciones = habitaciones;
    }

    public int getHabitaciones() {
        return habitaciones;
    }
}
