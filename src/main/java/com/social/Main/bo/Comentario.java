package com.social.Main.bo;

import java.util.List;
import java.time.LocalDateTime;

public class Comentario {
    private int id;
    private int autor;
    private int publicacion;
    private String contenido;
    private Long[] respuestas;
    private LocalDateTime f_creacion;
    private Long[] likes;

    public Comentario(int id, int autor, int publicacion, LocalDateTime f_creacion, String contenido, Long[] respuestas, Long[] likes) {
        this.id = id;
        this.autor = autor;
        this.publicacion = publicacion;
        this.f_creacion = f_creacion;
        this.contenido = contenido;
        this.respuestas = respuestas;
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

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public Long[] getLikes() {
        return likes;
    }

    public void setLikes(Long[] likes) {
        this.likes = likes;
    }


    public Long[] getRespuestas() {
        return respuestas;
    }

    public void setRespuestas(Long[] respuestas) {
        this.respuestas = respuestas;
    }
}