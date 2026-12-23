package com.restaurant.service;

import java.sql.SQLException;

/** Erreur métier ou technique avec un message déjà lisible par l'utilisateur. */
public class ServiceException extends Exception {

    public ServiceException(String message) { super(message); }

    public ServiceException(String message, Throwable cause) { super(message, cause); }

    /** Traduit les erreurs MySQL fréquentes en messages compréhensibles. */
    public static ServiceException from(SQLException e, String context) {
        switch (e.getErrorCode()) {
            case 1062:
                return new ServiceException("Cette valeur existe déjà (doublon).", e);
            case 1451:
                return new ServiceException("Suppression impossible : cet élément est utilisé ailleurs "
                        + "(recettes, commandes, historique...).", e);
            case 1452:
                return new ServiceException("Référence invalide : l'élément lié n'existe pas.", e);
            case 3819:
            case 4025:
                return new ServiceException("Valeur refusée par la base de données (contrainte non respectée).", e);
            default:
                return new ServiceException(context + " : " + e.getMessage(), e);
        }
    }
}
