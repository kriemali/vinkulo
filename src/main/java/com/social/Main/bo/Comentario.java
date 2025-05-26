package com.social.Main.bo;
import java.util.List;
import java.time.LocalDateTime;

public class Comentario {
    private int id;
    private int autor;
    private int publicacion;
    private LocalDateTime f_creacion;
    private boolean editado;
    private String contenido;
    private List<Integer> likes;

    public Comentario(int id, int autor, int publicacion, LocalDateTime f_creacion, boolean editado, String contenido, List<Integer> likes) {
        this.id = id;
        this.autor = autor;
        this.publicacion = publicacion;
        this.f_creacion = f_creacion;
        this.editado = editado;
        this.contenido = contenido;
        this.likes = likes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAutor() {
        return autor;
    }

    public void setAutor(int autor) {
        this.autor = autor;
    }

    public int getPublicacion() {
        return publicacion;
    }

    public void setPublicacion(int publicacion) {
        this.publicacion = publicacion;
    }

    public LocalDateTime getF_creacion() {
        return f_creacion;
    }

    public void setF_creacion(LocalDateTime f_creacion) {
        this.f_creacion = f_creacion;
    }

    public boolean isEditado() {
        return editado;
    }

    public void setEditado(boolean editado) {
        this.editado = editado;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public List<Integer> getLikes() {
        return likes;
    }

    public void setLikes(List<Integer> likes) {
        this.likes = likes;
    }
}