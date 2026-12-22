package com.restaurant.model;

import com.restaurant.model.enums.RoleType;

/** Rôle d'un utilisateur (table roles). [KHAWLA] */
public class Role {
    private int id;
    private RoleType nom;

    public Role() { }
    public Role(int id, RoleType nom) { this.id = id; this.nom = nom; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public RoleType getNom() { return nom; }
    public void setNom(RoleType nom) { this.nom = nom; }
}
