package com.social.Main.bo;
import java.lang.*;
import java.util.List;
import java.sql.Array;
import java.util.Arrays;

public class Usuario {
    private int id;
    private String username;
    private String password;
    private String fullname;
    private String email;
    private Long[] Friendlist;    // Cambiado de List<Integer> a Long[]
    private Long[] Pendinglist;   // Cambiado de List<Integer> a Long[]
    private Long[] Sentlist;      // Cambiado de List<Integer> a Long[]
    private Integer fotoperfil;   // Cambiado de int a Integer para manejar null
    private boolean admin;

    public Usuario(int id, String username, String password, String fullname, String email, 
                  Long[] Friendlist, Long[] Pendinglist, Long[] Sentlist,
                  Integer fotoperfil, boolean admin) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullname = fullname;
        this.email = email;
        this.Friendlist = Friendlist;
        this.Pendinglist = Pendinglist;
        this.Sentlist = Sentlist;
        this.fotoperfil = fotoperfil;
        this.admin = admin;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long[] getFriendlist() {
        return Friendlist;
    }

    public void setFriendlist(Long[] Friendlist) {
        this.Friendlist = Friendlist;
    }

    public Long[] getPendinglist() {
        return Pendinglist;
    }

    public void setPendinglist(Long[] Pendinglist) {
        this.Pendinglist = Pendinglist;
    }

    public Long[] getSentlist() {
        return Sentlist;
    }

    public void setSentlist(Long[] Sentlist) {
        this.Sentlist = Sentlist;
    }

    public Integer getFotoperfil() {
        return fotoperfil;
    }

    public void setFotoperfil(Integer fotoperfil) {
        this.fotoperfil = fotoperfil;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }
}