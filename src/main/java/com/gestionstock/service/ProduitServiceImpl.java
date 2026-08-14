package com.gestionstock.service;

import com.gestionstock.model.Produit;
import com.gestionstock.util.JPAUtil;

import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class ProduitServiceImpl implements ProduitService {


    // ============================================================
    // TROUVER TOUS LES PRODUITS
    // ============================================================

    @Override
    public List<Produit> findAllProduits() {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            return em.createQuery(
                    "SELECT p FROM Produit p " +
                            "LEFT JOIN FETCH p.categorie " +
                            "LEFT JOIN FETCH p.fournisseur " +
                            "ORDER BY p.nom",
                    Produit.class
            ).getResultList();
        }
    }


    // ============================================================
    // TROUVER UN PRODUIT PAR ID
    // ============================================================

    @Override
    public Optional<Produit> findById(int id) {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            return Optional.ofNullable(
                    em.find(Produit.class, id)
            );
        }
    }


    // ============================================================
    // TROUVER LES PRODUITS D'UNE CATEGORIE
    // ============================================================

    @Override
    public List<Produit> findByCategorie(int categorieId) {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            return em.createQuery(
                            "SELECT p FROM Produit p " +
                                    "WHERE p.categorie.id = :catId " +
                                    "ORDER BY p.nom",
                            Produit.class
                    )
                    .setParameter("catId", categorieId)
                    .getResultList();
        }
    }


    // ============================================================
    // AJOUTER UN PRODUIT
    // ============================================================

    @Override
    public void addProduit(Produit p) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            em.persist(p);

            em.getTransaction().commit();

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw new RuntimeException(
                    "Erreur lors de la sauvegarde du produit",
                    e
            );

        } finally {

            em.close();
        }
    }


    // ============================================================
    // MODIFIER UN PRODUIT
    // ============================================================

    @Override
    public void updateProduit(Produit p) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            em.merge(p);

            em.getTransaction().commit();

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw new RuntimeException(
                    "Erreur lors de la modification du produit",
                    e
            );

        } finally {

            em.close();
        }
    }


    // ============================================================
    // SUPPRIMER UN PRODUIT
    // ============================================================

    @Override
    public void deleteProduit(int id) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            Produit produit =
                    em.find(Produit.class, id);

            if (produit != null) {

                em.remove(produit);
            }

            em.getTransaction().commit();

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw new RuntimeException(
                    "Erreur lors de la suppression du produit",
                    e
            );

        } finally {

            em.close();
        }
    }


    // ============================================================
    // PRODUITS AVEC STOCK BAS
    // ============================================================

    @Override
    public List<Produit> findByStockBas() {

        try (EntityManager em = JPAUtil.getEntityManager()) {

            return em.createQuery(
                    "SELECT p FROM Produit p " +
                            "WHERE p.quantiteStock < p.quantiteMin " +
                            "ORDER BY p.quantiteStock",
                    Produit.class
            ).getResultList();
        }
    }
}