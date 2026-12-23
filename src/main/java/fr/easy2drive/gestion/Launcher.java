package fr.easy2drive.gestion;

/**
 * Lanceur pour l'exécution depuis un IDE sans module path
 * (évite « JavaFX runtime components are missing »). En ligne de commande : mvn javafx:run.
 */
public final class Launcher {
    private Launcher() {
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
