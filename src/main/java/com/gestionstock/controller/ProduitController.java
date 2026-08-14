package com.gestionstock.controller;

import com.gestionstock.model.Categorie;
import com.gestionstock.model.Fournisseur;
import com.gestionstock.model.Produit;
import com.gestionstock.service.ProduitService;
import com.gestionstock.service.ProduitServiceImpl;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class ProduitController {

    @FXML
    private TableView<Produit> tableProduits;

    @FXML
    private TableColumn<Produit, String> colonneNom;

    @FXML
    private TableColumn<Produit, Double> colonnePrix;

    @FXML
    private TableColumn<Produit, Integer> colonneStock;

    @FXML
    private TableColumn<Produit, Integer> colonneStockMin;

    @FXML
    private TableColumn<Produit, String> colonneCategorie;

    @FXML
    private TableColumn<Produit, String> colonneFournisseur;

    @FXML
    private TextField champRecherche;

    private final ProduitService produitService = new ProduitServiceImpl();

    private ObservableList<Produit> listeProduits;


    // ============================================================
    // INITIALISATION
    // ============================================================

    @FXML
    public void initialize() {
        configurerColonnes();
        chargerDonnees();
    }


    // ============================================================
    // CONFIGURATION DES COLONNES
    // ============================================================

    private void configurerColonnes() {

        colonneNom.setCellValueFactory(
                new PropertyValueFactory<>("nom")
        );

        colonnePrix.setCellValueFactory(
                new PropertyValueFactory<>("prix")
        );

        colonneStock.setCellValueFactory(
                new PropertyValueFactory<>("quantiteStock")
        );

        colonneStockMin.setCellValueFactory(
                new PropertyValueFactory<>("quantiteMin")
        );

        colonneCategorie.setCellValueFactory(data -> {

            Categorie categorie = data.getValue().getCategorie();

            return new SimpleStringProperty(
                    categorie != null ? categorie.getNom() : ""
            );
        });

        colonneFournisseur.setCellValueFactory(data -> {

            Fournisseur fournisseur = data.getValue().getFournisseur();

            return new SimpleStringProperty(
                    fournisseur != null ? fournisseur.getNom() : ""
            );
        });
    }


    // ============================================================
    // CHARGER LES PRODUITS
    // ============================================================

    private void chargerDonnees() {

        List<Produit> produits = produitService.findAllProduits();

        listeProduits = FXCollections.observableArrayList(produits);

        tableProduits.setItems(listeProduits);
    }


    // ============================================================
    // RECHERCHE
    // ============================================================

    @FXML
    private void rechercherProduits() {

        String recherche = champRecherche.getText();

        if (recherche == null || recherche.isBlank()) {
            tableProduits.setItems(listeProduits);
            return;
        }

        String rechercheMinuscule =
                recherche.trim().toLowerCase();

        ObservableList<Produit> resultats =
                listeProduits.filtered(produit ->

                        produit.getNom() != null
                                && produit.getNom()
                                .toLowerCase()
                                .contains(rechercheMinuscule)
                );

        tableProduits.setItems(resultats);
    }


    // ============================================================
    // OUVRIR LA FENÊTRE D'AJOUT
    // ============================================================

    @FXML
    private void ouvrirDialogueAjout() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    ProduitController.class.getResource(
                            "/com/gestionstock/ajout-produit.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = new Stage();

            stage.setTitle("Ajouter un produit");

            stage.initModality(Modality.APPLICATION_MODAL);

            stage.initOwner(
                    tableProduits.getScene().getWindow()
            );

            Scene scene = new Scene(root);

            stage.setScene(scene);

            stage.setResizable(false);

            stage.showAndWait();

            // Actualiser le tableau après fermeture
            chargerDonnees();

        } catch (IOException e) {

            e.printStackTrace();

            afficherErreur(
                    "Impossible d'ouvrir la fenêtre d'ajout.",
                    e.getMessage()
            );
        }
    }


    // ============================================================
    // SUPPRIMER UN PRODUIT
    // ============================================================

    @FXML
    private void supprimerProduit() {

        Produit produitSelectionne =
                tableProduits.getSelectionModel()
                        .getSelectedItem();

        if (produitSelectionne == null) {

            Alert alerteInfo =
                    new Alert(Alert.AlertType.INFORMATION);

            alerteInfo.setTitle("Aucune sélection");

            alerteInfo.setHeaderText(null);

            alerteInfo.setContentText(
                    "Veuillez sélectionner un produit à supprimer."
            );

            alerteInfo.showAndWait();

            return;
        }


        Alert alerteConfirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        alerteConfirmation.setTitle(
                "Confirmation de suppression"
        );

        alerteConfirmation.setHeaderText(null);

        alerteConfirmation.setContentText(
                "Voulez-vous vraiment supprimer le produit \""
                        + produitSelectionne.getNom()
                        + "\" ?"
        );

        Optional<ButtonType> reponse =
                alerteConfirmation.showAndWait();


        if (reponse.isPresent()
                && reponse.get() == ButtonType.OK) {

            produitService.deleteProduit(
                    produitSelectionne.getId()
            );

            chargerDonnees();
        }
    }


    // ============================================================
    // AFFICHER UNE ERREUR
    // ============================================================

    private void afficherErreur(
            String titre,
            String message
    ) {

        Alert alerte =
                new Alert(Alert.AlertType.ERROR);

        alerte.setTitle("Erreur");

        alerte.setHeaderText(titre);

        alerte.setContentText(message);

        alerte.showAndWait();
    }
}