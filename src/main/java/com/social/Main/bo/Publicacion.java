package com.social.Main.bo;
import java.lang.*;
import java.time.LocalDateTime;
import java.util.List;

public class Publicacion {
    private int id;
    private int autor;
    private String descripcion;
    private List<Integer> ImagenList;
    private LocalDateTime f_creacion;
    private LocalDateTime f_editado;
    private List<Comentario> comentarios;
    private boolean editado;
    private List<Integer> likes;
    
    public Publicacion(int id, int autor, String descripcion, List<Integer> ImagenList, 
            LocalDateTime f_creacion, LocalDateTime f_editado, List<Comentario> comentarios, 
            boolean editado, List<Integer> likes) {
        this.id = id;
        this.autor = autor;
        this.descripcion = descripcion;
        this.ImagenList = ImagenList;
        this.f_creacion = f_creacion;
        this.f_editado = f_editado;
        this.comentarios = comentarios;
        this.editado = editado;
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<Integer> getImagenList() {
        return ImagenList;
    }

    public void setImagenList(List<Integer> ImagenList) {
        this.ImagenList = ImagenList;
    }

    public LocalDateTime getF_creacion() {
        return f_creacion;
    }

    public void setF_creacion(LocalDateTime f_creacion) {
        this.f_creacion = f_creacion;
    }

    public LocalDateTime getF_editado() {
        return f_editado;
    }

    public void setF_editado(LocalDateTime f_editado) {
        this.f_editado = f_editado;
    }

    public List<Comentario> getComentarios() {
        return comentarios;
    }

    public void setComentarios(List<Comentario> comentarios) {
        this.comentarios = comentarios;
    }

    public boolean isEditado() {
        return editado;
    }

    public void setEditado(boolean editado) {
        this.editado = editado;
    }

    public List<Integer> getLikes() {
        return likes;
    }

    public void setLikes(List<Integer> likes) {
        this.likes = likes;
    }
}