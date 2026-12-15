package com.restaurant.model;

import com.restaurant.model.enums.RoleType;

/** Utilisateur du système (table utilisateurs). [KHAWLA] */
public class User {
    private int id;
    private String nom;
    private String prenom;
    private String login;
    private String motDePasse; // hash BCrypt
    private RoleType role;
    private boolean actif = true;

    public User() { }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public RoleType getRole() { return role; }
    public void setRole(RoleType role) { this.role = role; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}
