package com.gestionstock.controller;

import com.gestionstock.model.Categorie;
import com.gestionstock.model.Fournisseur;
import com.gestionstock.model.Produit;
import com.gestionstock.service.ProduitService;
import com.gestionstock.service.ProduitServiceImpl;
import com.gestionstock.util.JPAUtil;

import jakarta.persistence.EntityManager;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.List;

public class AjoutProduitController {

    @FXML
    private TextField champNom;

    @FXML
    private TextField champPrix;

    @FXML
    private TextField champStock;

    @FXML
    private TextField champStockMin;

    @FXML
    private ComboBox<Categorie> comboCategorie;

    @FXML
    private ComboBox<Fournisseur> comboFournisseur;

    @FXML
    private Button boutonAjouter;

    @FXML
    private Button boutonAnnuler;


    private final ProduitService produitService =
            new ProduitServiceImpl();


    // ============================================================
    // INITIALISATION
    // ============================================================

    @FXML
    public void initialize() {

        configurerCategorie();

        configurerFournisseur();

        chargerCategories();

        chargerFournisseurs();
    }


    // ============================================================
    // AFFICHAGE DES CATEGORIES
    // ============================================================

    private void configurerCategorie() {

        comboCategorie.setConverter(
                new StringConverter<Categorie>() {

                    @Override
                    public String toString(Categorie categorie) {

                        if (categorie == null) {
                            return "";
                        }

                        return categorie.getNom();
                    }

                    @Override
                    public Categorie fromString(String string) {
                        return null;
                    }
                }
        );
    }


    // ============================================================
    // AFFICHAGE DES FOURNISSEURS
    // ============================================================

    private void configurerFournisseur() {

        comboFournisseur.setConverter(
                new StringConverter<Fournisseur>() {

                    @Override
                    public String toString(Fournisseur fournisseur) {

                        if (fournisseur == null) {
                            return "";
                        }

                        return fournisseur.getNom();
                    }

                    @Override
                    public Fournisseur fromString(String string) {
                        return null;
                    }
                }
        );
    }


    // ============================================================
    // CHARGER LES CATEGORIES
    // ============================================================

    private void chargerCategories() {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            List<Categorie> categories =
                    em.createQuery(
                            "SELECT c FROM Categorie c ORDER BY c.nom",
                            Categorie.class
                    ).getResultList();

            comboCategorie.getItems().setAll(categories);

        } catch (Exception e) {

            afficherErreur(
                    "Erreur",
                    "Impossible de charger les catégories."
            );

            e.printStackTrace();
        }
    }


    // ============================================================
    // CHARGER LES FOURNISSEURS
    // ============================================================

    private void chargerFournisseurs() {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            List<Fournisseur> fournisseurs =
                    em.createQuery(
                            "SELECT f FROM Fournisseur f ORDER BY f.nom",
                            Fournisseur.class
                    ).getResultList();

            comboFournisseur.getItems().setAll(fournisseurs);

        } catch (Exception e) {

            afficherErreur(
                    "Erreur",
                    "Impossible de charger les fournisseurs."
            );

            e.printStackTrace();
        }
    }


    // ============================================================
    // AJOUTER LE PRODUIT
    // ============================================================

    @FXML
    private void ajouterProduit() {

        String nom = champNom.getText().trim();

        String prixTexte = champPrix.getText().trim();

        String stockTexte = champStock.getText().trim();

        String stockMinTexte = champStockMin.getText().trim();

        Categorie categorie =
                comboCategorie.getValue();

        Fournisseur fournisseur =
                comboFournisseur.getValue();


        // --------------------------------------------------------
        // VERIFICATION DU NOM
        // --------------------------------------------------------

        if (nom.isEmpty()) {

            afficherErreur(
                    "Champ obligatoire",
                    "Veuillez saisir le nom du produit."
            );

            return;
        }


        // --------------------------------------------------------
        // VERIFICATION DU PRIX
        // --------------------------------------------------------

        if (prixTexte.isEmpty()) {

            afficherErreur(
                    "Champ obligatoire",
                    "Veuillez saisir le prix du produit."
            );

            return;
        }


        // --------------------------------------------------------
        // VERIFICATION DU STOCK
        // --------------------------------------------------------

        if (stockTexte.isEmpty()) {

            afficherErreur(
                    "Champ obligatoire",
                    "Veuillez saisir la quantité en stock."
            );

            return;
        }


        // --------------------------------------------------------
        // VERIFICATION DU STOCK MINIMUM
        // --------------------------------------------------------

        if (stockMinTexte.isEmpty()) {

            afficherErreur(
                    "Champ obligatoire",
                    "Veuillez saisir le stock minimum."
            );

            return;
        }


        double prix;

        int stock;

        int stockMin;


        try {

            // Accepter 10,50 ou 10.50
            prix = Double.parseDouble(
                    prixTexte.replace(",", ".")
            );

            stock = Integer.parseInt(stockTexte);

            stockMin = Integer.parseInt(stockMinTexte);

        } catch (NumberFormatException e) {

            afficherErreur(
                    "Valeur incorrecte",
                    "Le prix doit être un nombre et les stocks doivent être des nombres entiers."
            );

            return;
        }


        // --------------------------------------------------------
        // VERIFICATION DES VALEURS
        // --------------------------------------------------------

        if (prix < 0) {

            afficherErreur(
                    "Prix incorrect",
                    "Le prix ne peut pas être négatif."
            );

            return;
        }


        if (stock < 0) {

            afficherErreur(
                    "Stock incorrect",
                    "Le stock ne peut pas être négatif."
            );

            return;
        }


        if (stockMin < 0) {

            afficherErreur(
                    "Stock minimum incorrect",
                    "Le stock minimum ne peut pas être négatif."
            );

            return;
        }


        // --------------------------------------------------------
        // CREATION DU PRODUIT
        // --------------------------------------------------------

        Produit produit = new Produit(
                nom,
                stock,
                stockMin,
                prix,
                categorie,
                fournisseur
        );


        // --------------------------------------------------------
        // ENREGISTREMENT EN BASE
        // --------------------------------------------------------

        try {

            produitService.addProduit(produit);

            afficherInformation(
                    "Produit ajouté",
                    "Le produit \"" + nom + "\" a été ajouté avec succès."
            );

            fermerFenetre();

        } catch (Exception e) {

            e.printStackTrace();

            afficherErreur(
                    "Erreur",
                    "Impossible d'ajouter le produit.\n\n"
                            + e.getMessage()
            );
        }
    }


    // ============================================================
    // ANNULER
    // ============================================================

    @FXML
    private void annuler() {

        fermerFenetre();
    }


    // ============================================================
    // FERMER LA FENETRE
    // ============================================================

    private void fermerFenetre() {

        Stage stage =
                (Stage) boutonAnnuler.getScene().getWindow();

        stage.close();
    }


    // ============================================================
    // MESSAGE D'ERREUR
    // ============================================================

    private void afficherErreur(
            String titre,
            String message
    ) {

        Alert alert =
                new Alert(Alert.AlertType.ERROR);

        alert.setTitle(titre);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }


    // ============================================================
    // MESSAGE D'INFORMATION
    // ============================================================

    private void afficherInformation(
            String titre,
            String message
    ) {

        Alert alert =
                new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle(titre);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }
}