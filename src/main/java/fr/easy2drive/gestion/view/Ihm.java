package fr.easy2drive.gestion.view;

import fr.easy2drive.gestion.App;
import javafx.scene.Parent;
import javafx.scene.Scene;

/**
 * Une interface homme-machine (IHM) complète de l'application.
 * <p>
 * Deux implémentations existent : {@code IhmClassique} (écrans d'origine, style JavaFX par défaut)
 * et {@code IhmModerne} (maquettes, thème AtlantaFX). Elles appellent les mêmes services : seule
 * la présentation change. {@link App} passe de l'une à l'autre sans fermer la session.
 */
public interface Ihm {

    /** Identifiant enregistré dans les préférences (« classique » ou « moderne »). */
    String code();

    /** Libellé du bouton qui permet de passer à l'autre IHM depuis celle-ci. */
    String libelleBascule();

    /** Taille de fenêtre conseillée. */
    double largeur();

    double hauteur();

    /** Applique le thème de cette IHM (feuille de style d'agent et feuilles de la scène). */
    void appliquerTheme(Scene scene);

    /** Écran de connexion. */
    Parent ecranConnexion(App app);

    /** Écran principal, affiché une fois l'utilisateur connecté. */
    Parent ecranPrincipal(App app);
}
