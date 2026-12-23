package com.restaurant.service;

import com.restaurant.dao.SupplierDAO;
import com.restaurant.model.Supplier;

import java.sql.SQLException;
import java.util.List;

public class SupplierService {

    private final SupplierDAO dao = new SupplierDAO();

    public List<Supplier> getAll() throws ServiceException {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            throw ServiceException.from(e, "Chargement des fournisseurs");
        }
    }

    public Supplier add(Supplier s) throws ServiceException {
        validate(s);
        try {
            dao.insert(s);
            return s;
        } catch (SQLException e) {
            throw ServiceException.from(e, "Ajout du fournisseur");
        }
    }

    public void update(Supplier s) throws ServiceException {
        validate(s);
        try {
            dao.update(s);
        } catch (SQLException e) {
            throw ServiceException.from(e, "Modification du fournisseur");
        }
    }

    public void delete(int id) throws ServiceException {
        try {
            dao.delete(id);
        } catch (SQLException e) {
            throw ServiceException.from(e, "Suppression du fournisseur");
        }
    }

    private void validate(Supplier s) throws ServiceException {
        if (s.getName() == null || s.getName().isBlank()) throw new ServiceException("Le nom du fournisseur est obligatoire.");
        s.setName(s.getName().trim());
        if (s.getName().length() > 100) throw new ServiceException("Le nom est trop long (100 caractères maximum).");

        s.setPhone(blankToNull(s.getPhone()));
        if (s.getPhone() != null && !s.getPhone().matches("^[0-9+ ()./-]{6,20}$")) {
            throw new ServiceException("Numéro de téléphone invalide (6 à 20 chiffres, +, espaces ou tirets).");
        }
        s.setEmail(blankToNull(s.getEmail()));
        if (s.getEmail() != null && (!s.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") || s.getEmail().length() > 100)) {
            throw new ServiceException("Adresse email invalide.");
        }
        s.setAddress(blankToNull(s.getAddress()));
        if (s.getAddress() != null && s.getAddress().length() > 255) {
            throw new ServiceException("L'adresse est trop longue (255 caractères maximum).");
        }
    }

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }
}
