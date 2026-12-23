package com.restaurant.service;

import com.restaurant.dao.CategoryDAO;
import com.restaurant.model.Category;

import java.sql.SQLException;
import java.util.List;

public class CategoryService {

    private final CategoryDAO dao = new CategoryDAO();

    public List<Category> getAll() throws ServiceException {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            throw ServiceException.from(e, "Chargement des catégories");
        }
    }

    public Category add(String name, String description) throws ServiceException {
        Category c = build(0, name, description);
        try {
            dao.insert(c);
            return c;
        } catch (SQLException e) {
            throw ServiceException.from(e, "Ajout de la catégorie");
        }
    }

    public void update(int id, String name, String description) throws ServiceException {
        Category c = build(id, name, description);
        try {
            dao.update(c);
        } catch (SQLException e) {
            throw ServiceException.from(e, "Modification de la catégorie");
        }
    }

    public void delete(int id) throws ServiceException {
        try {
            int n = dao.countDishes(id);
            if (n > 0) {
                throw new ServiceException("Impossible de supprimer : cette catégorie contient " + n + " plat(s).");
            }
            dao.delete(id);
        } catch (SQLException e) {
            throw ServiceException.from(e, "Suppression de la catégorie");
        }
    }

    private Category build(int id, String name, String description) throws ServiceException {
        if (name == null || name.isBlank()) throw new ServiceException("Le nom de la catégorie est obligatoire.");
        name = name.trim();
        if (name.length() > 80) throw new ServiceException("Le nom de la catégorie est trop long (80 caractères maximum).");
        String desc = description == null || description.isBlank() ? null : description.trim();
        if (desc != null && desc.length() > 255) throw new ServiceException("La description est trop longue (255 caractères maximum).");
        return new Category(id, name, desc);
    }
}
