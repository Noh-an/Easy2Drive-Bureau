package fr.easy2drive.gestion.view.moderne;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Shape;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.transform.Scale;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;

/**
 * Logo Easy2Drive, construit en formes JavaFX à partir de images/easy2drive-logo.svg
 * (JavaFX n'affiche pas directement un fichier SVG).
 * <p>
 * Ordre des éléments du fichier : anneau du volant, branches, moyeu, texte « easy…drive », chiffre « 2 ».
 * Les couleurs ne sont pas reprises du fichier : chaque forme reçoit une classe CSS (.logo-anneau…).
 */
final class Logo {

    /** Hauteur du dessin d'origine (viewBox 0 0 333 84). */
    private static final double HAUTEUR_SVG = 84;
    /** Échelle du volant dans le fichier (transform scale(1.75)). */
    private static final double ECHELLE_VOLANT = 1.75;
    /** Épaisseur de trait du volant (stroke-width). */
    private static final double TRAIT = 5.5;

    private static final String[] TRACES = lireTraces();

    private Logo() {
    }

    /** Logo complet (volant + « easy2drive ») à la hauteur demandée. */
    static Node complet(double hauteur) {
        Group dessin = new Group(volant());
        dessin.getChildren().add(trace(TRACES[1], "logo-texte"));
        dessin.getChildren().add(trace(TRACES[2], "logo-chiffre"));
        return redimensionner(dessin, hauteur / HAUTEUR_SVG);
    }

    /** Volant seul, à la taille demandée. */
    static Node icone(double taille) {
        return redimensionner(new Group(volant()), taille / HAUTEUR_SVG);
    }

    private static Group volant() {
        Circle anneau = new Circle(24, 24, 19);
        anneau.setStrokeWidth(TRAIT);
        anneau.getStyleClass().add("logo-anneau");

        SVGPath branches = new SVGPath();
        branches.setContent(TRACES[0]);
        branches.setStrokeWidth(TRAIT);
        branches.setStrokeLineCap(StrokeLineCap.ROUND);
        branches.getStyleClass().add("logo-branches");

        Circle moyeu = new Circle(24, 24, 5.5);
        moyeu.getStyleClass().add("logo-moyeu");

        Group volant = new Group(anneau, branches, moyeu);
        volant.getTransforms().add(new Scale(ECHELLE_VOLANT, ECHELLE_VOLANT));
        return volant;
    }

    private static Shape trace(String contenu, String classe) {
        SVGPath p = new SVGPath();
        p.setContent(contenu);
        p.getStyleClass().add(classe);
        return p;
    }

    private static Node redimensionner(Group dessin, double echelle) {
        dessin.getTransforms().add(0, new Scale(echelle, echelle));
        return new Group(dessin);
    }

    /** Lit les attributs « d » des trois chemins du fichier SVG (branches, texte, chiffre). */
    private static String[] lireTraces() {
        try (InputStream in = Logo.class.getResourceAsStream("/images/easy2drive-logo.svg")) {
            if (in == null) {
                throw new IllegalStateException("images/easy2drive-logo.svg introuvable.");
            }
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            Document doc = f.newDocumentBuilder().parse(in);
            NodeList chemins = doc.getElementsByTagName("path");
            if (chemins.getLength() < 3) {
                throw new IllegalStateException("Le logo doit contenir 3 chemins (branches, texte, chiffre).");
            }
            String[] traces = new String[3];
            for (int i = 0; i < 3; i++) {
                traces[i] = ((Element) chemins.item(i)).getAttribute("d");
            }
            return traces;
        } catch (Exception e) {
            throw new IllegalStateException("Lecture du logo impossible : " + e.getMessage(), e);
        }
    }
}
