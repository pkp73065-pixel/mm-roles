package pl.kolofortuny;

/** Czysta matematyka koła. Kąty w radianach, zgodnie z zegarem, 0 = prawa strona (strzałka). */
public final class WheelMath {
    public static final double TAU = Math.PI * 2;

    private WheelMath() {}

    public static double mod(double a) {
        double r = a % TAU;
        return r < 0 ? r + TAU : r;
    }

    /** Numer pola znajdującego się pod strzałką przy danym obrocie koła. */
    public static int indexAtArrow(double rotation, int count) {
        return Math.min(count - 1, (int) (mod(-rotation) / (TAU / count)));
    }

    /** Obrót końcowy: co najmniej "turns" pełnych obrotów, pod strzałką pole "winner". */
    public static double target(double start, int winner, int count, double offset, int turns) {
        double local = (winner + offset) * (TAU / count);
        return start + mod(-local - start) + turns * TAU;
    }

    /** Szybki start, płynne zwalnianie. */
    public static double ease(double t) {
        return 1 - Math.pow(1 - t, 3.5);
    }
}
