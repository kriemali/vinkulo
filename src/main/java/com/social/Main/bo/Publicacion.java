package com.social.Main.bo;

import java.lang.*;
import java.time.LocalDateTime;
import java.util.List;

public class Publicacion {
    private int id;
    private int autor;
    private String content;
    private Integer imagen;
    private Long[] comentarios;
    private LocalDateTime f_creacion;
    private Long[] likes;

    public Publicacion(int id, int autor, String content, Integer imagen,
                       LocalDateTime f_creacion, Long[] comentarios,
                       Long[] likes) {
        this.id = id;
        this.autor = autor;
        this.content = content;
        this.imagen = imagen;
        this.f_creacion = f_creacion;
        this.comentarios = comentarios;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getImagen() {
        return imagen;
    }

    public void setImagen(Integer imagen) {
        this.imagen = imagen;
    }

    public LocalDateTime getF_creacion() {
        return f_creacion;
    }

    public void setF_creacion(LocalDateTime f_creacion) {
        this.f_creacion = f_creacion;
    }

    public Long[] getComentarios() {
        return comentarios;
    }

    public void setComentarios(Long[] comentarios) {
        this.comentarios = comentarios;
    }

    public Long[] getLikes() {
        return likes;
    }

    public void setLikes(Long[] likes) {
        this.likes = likes;
    }
}