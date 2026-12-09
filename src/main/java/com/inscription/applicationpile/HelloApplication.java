package com.inscription.applicationpile;


import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

public class HelloApplication extends Application {

    private Stage fenetre;
    private Pile pile;
    private double valeur1;
    private double valeur2;
    private int nbDepiles;

    private VBox zonePile;
    private Label titrePile, zone1, zone2, resultat, message;
    private TextField champValeur;
    private Button boutonEmpiler, boutonDepiler, boutonVider, boutonOperation;
    private RadioButton addition, soustraction, multiplication, division;

    @Override
    public void start(Stage stagePrincipal) {
        fenetre = stagePrincipal;
        ouvrirCreation();
    }

    // écran de création
    private void ouvrirCreation() {
        Label titre = new Label("Création de la pile", new FontIcon("fas-layer-group"));
        titre.getStyleClass().add("titre");

        Label etiquette = new Label("Taille de la pile (1 à 10)");
        etiquette.getStyleClass().add("etiquette");

        TextField champTaille = new TextField();
        champTaille.setMaxWidth(240);

        Label erreur = creerMessage();

        Button boutonCreer = creerBouton("Créer la pile", "fas-check", "bouton-principal");
        boutonCreer.setDefaultButton(true);//touche entrée
        boutonCreer.setOnAction(e -> {
            try {
                int taille = Integer.parseInt(champTaille.getText().trim());
                if (taille < 1 || taille > 10) {
                    afficherErreur(erreur, "La taille doit être entre 1 et 10.");
                } else {
                    ouvrirApplication(taille);
                }
            } catch (NumberFormatException ex) {
                afficherErreur(erreur, "Saisis un nombre entier.");
            }
        });

        VBox carte = new VBox(14, titre, etiquette, champTaille, erreur, boutonCreer);
        carte.setAlignment(Pos.CENTER);

        afficherEcran(carte, "Création de la pile", 420, 360);
    }

    // écran principal
    private void ouvrirApplication(int taille) {
        pile = new Pile(taille);
        nbDepiles = 0;

        // colonne de gauche
        titrePile = new Label();
        titrePile.getStyleClass().add("etiquette");

        zonePile = new VBox(4);
        zonePile.getStyleClass().add("pile");

        Region espace = new Region();
        VBox.setVgrow(espace, Priority.ALWAYS);

        Button boutonNouvelle = creerBouton("Nouvelle pile", "fas-redo", "bouton-secondaire");
        boutonNouvelle.setOnAction(e -> ouvrirCreation());

        VBox gauche = new VBox(10, titrePile, zonePile, espace, boutonNouvelle);
        gauche.setAlignment(Pos.TOP_CENTER);

        // colonne de droite
        Label etiquetteValeur = new Label("Valeur", new FontIcon("fas-keyboard"));
        etiquetteValeur.getStyleClass().add("etiquette");
        champValeur = new TextField();
        boutonEmpiler = creerBouton("Empiler", "fas-arrow-down", "bouton-principal");
        boutonEmpiler.setDefaultButton(true);
        boutonEmpiler.setOnAction(e -> empiler());
        HBox ligneSaisie = new HBox(10, etiquetteValeur, champValeur, boutonEmpiler);
        ligneSaisie.setAlignment(Pos.CENTER);

        boutonDepiler = creerBouton("Dépiler", "fas-arrow-up", "bouton-principal");
        boutonDepiler.setOnAction(e -> depiler());
        boutonVider = creerBouton("Vider", "fas-trash", "bouton-secondaire");
        boutonVider.setOnAction(e -> vider());
        HBox ligneDepiler = new HBox(10, boutonDepiler, boutonVider);
        ligneDepiler.setAlignment(Pos.CENTER);

        zone1 = new Label();
        zone2 = new Label();
        HBox zones = new HBox(30, creerBlocZone("Dépiler 1", zone1), creerBlocZone("Dépiler 2", zone2));
        zones.setAlignment(Pos.CENTER);

        boutonOperation = creerBouton("Opération", "fas-calculator", "bouton-principal");
        boutonOperation.setOnAction(e -> calculer());

        addition = new RadioButton("+");
        soustraction = new RadioButton("−");
        multiplication = new RadioButton("×");
        division = new RadioButton("÷");
        ToggleGroup groupe = new ToggleGroup();
        addition.setToggleGroup(groupe);
        soustraction.setToggleGroup(groupe);
        multiplication.setToggleGroup(groupe);
        division.setToggleGroup(groupe);
        addition.setSelected(true);
        HBox choix = new HBox(18, addition, soustraction, multiplication, division);
        choix.setAlignment(Pos.CENTER);

        resultat = new Label("Résultat : ...");
        resultat.getStyleClass().add("resultat");
        message = creerMessage();

        VBox droite = new VBox(18, ligneSaisie, ligneDepiler, zones,
                boutonOperation, choix, resultat, message);
        droite.setAlignment(Pos.TOP_CENTER);

        // assemblage
        Label titre = new Label("Application de pile", new FontIcon("fas-layer-group"));
        titre.getStyleClass().add("titre");
        HBox contenu = new HBox(30, gauche, droite);
        contenu.setAlignment(Pos.CENTER);
        VBox carte = new VBox(20, titre, contenu);
        carte.setAlignment(Pos.CENTER);

        mettreAJour();
        afficherEcran(carte, "Application de pile", 740, 600);
    }

    // actions des boutons
    private void empiler() {
        try {
            String saisie = champValeur.getText().trim().replace(",", ".");
            double valeur = Double.parseDouble(saisie);
            if (Double.isFinite(valeur)) {
                pile.empiler(valeur);
                champValeur.clear();
                message.setVisible(false);
                mettreAJour();
            } else {
                afficherErreur(message, "Saisis un nombre valide.");
            }
        } catch (NumberFormatException e) {
            afficherErreur(message, "Saisis un nombre valide.");
        }
        champValeur.requestFocus();
    }

    private void depiler() {
        double valeur = pile.depiler();
        if (nbDepiles == 0) {
            valeur1 = valeur;
        } else {
            valeur2 = valeur;
        }
        nbDepiles++;
        message.setVisible(false);
        mettreAJour();
    }

    private void vider() {
        nbDepiles = 0;
        message.setVisible(false);
        mettreAJour();
    }

    private void calculer() {
        double r;
        if (addition.isSelected()) {
            r = valeur2 + valeur1;
        } else if (soustraction.isSelected()) {
            r = valeur2 - valeur1;
        } else if (multiplication.isSelected()) {
            r = valeur2 * valeur1;
        } else {
            if (valeur1 == 0) {
                afficherErreur(message, "Division par zéro impossible.");
                return;
            }
            r = valeur2 / valeur1;
        }
        pile.empiler(r);
        nbDepiles = 0;
        resultat.setText("Résultat : " + formater(r));
        message.setVisible(false);
        mettreAJour();
    }

    // la mise à jour de l'écran
    private void mettreAJour() {
        zone1.setText(nbDepiles >= 1 ? formater(valeur1) : "");
        zone2.setText(nbDepiles == 2 ? formater(valeur2) : "");

        boutonEmpiler.setDisable(pile.estPleine());
        boutonDepiler.setDisable(pile.estVide() || nbDepiles == 2);
        boutonVider.setDisable(nbDepiles == 0);
        boutonOperation.setDisable(nbDepiles < 2 || pile.estPleine());

        titrePile.setText("PILE (" + pile.getNombre() + "/" + pile.getCapacite() + ")");

        zonePile.getChildren().clear();
        for (int i = pile.getCapacite() - 1; i >= 0; i--) {
            Label caseP = new Label();
            caseP.getStyleClass().add("case");
            if (i < pile.getNombre()) {
                caseP.setText(formater(pile.lire(i)));
                if (i == pile.getNombre() - 1) {
                    caseP.getStyleClass().add("case-sommet");
                } else {
                    caseP.getStyleClass().add("case-pleine");
                }
            }
            zonePile.getChildren().add(caseP);
        }
    }

    // méthodes utilitaires
    private Button creerBouton(String texte, String icone, String style) {
        Button bouton = new Button(texte, new FontIcon(icone));
        bouton.getStyleClass().add(style);
        return bouton;
    }

    private Label creerMessage() {
        Label label = new Label();
        label.getStyleClass().add("erreur");
        label.setWrapText(true);
        label.setVisible(false);
        return label;
    }

    private void afficherErreur(Label label, String texte) {
        label.setText(texte);
        label.setVisible(true);
    }

    private VBox creerBlocZone(String nom, Label zone) {
        Label etiquette = new Label(nom);
        etiquette.getStyleClass().add("etiquette");
        zone.getStyleClass().add("zone");
        VBox bloc = new VBox(6, etiquette, zone);
        bloc.setAlignment(Pos.CENTER);
        return bloc;
    }

    private String formater(double v) {
        String texte = String.valueOf(v);
        if (texte.endsWith(".0")) {
            texte = texte.substring(0, texte.length() - 2);
        }
        return texte;
    }

    private void afficherEcran(VBox carte, String titre, int largeur, int hauteur) {
        carte.getStyleClass().add("carte");
        carte.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane fond = new StackPane(carte);
        fond.getStyleClass().add("fond");
        Scene scene = new Scene(fond, largeur, hauteur);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        fenetre.setTitle(titre);
        fenetre.setScene(scene);
        fenetre.sizeToScene();
        fenetre.centerOnScreen();
        fenetre.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

// classe Pile
class Pile {
    private final double[] elements;
    private int nombre = 0;

    Pile(int capacite) {
        elements = new double[capacite];
    }

    void empiler(double valeur) {
        elements[nombre] = valeur;
        nombre++;
    }

    double depiler() {
        nombre--;
        return elements[nombre];
    }

    double lire(int i) {
        return elements[i];
    }

    boolean estVide() {
        return nombre == 0;
    }

    boolean estPleine() {
        return nombre == elements.length;
    }

    int getNombre() {
        return nombre;
    }

    int getCapacite() {
        return elements.length;
    }
}