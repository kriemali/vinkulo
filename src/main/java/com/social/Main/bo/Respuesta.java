package com.social.Main.bo;

import java.time.LocalDateTime;

public class Respuesta {
    private int id;
    private int autor;
    private int comentario;
    private String content;
    private LocalDateTime f_creacion;

    public Respuesta(int id, int autor, int comentario, String content, LocalDateTime f_creacion) {
        this.id = id;
        this.autor = autor;
        this.comentario = comentario;
        this.content = content;
        this.f_creacion = f_creacion;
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

    public int getComentario() {
        return comentario;
    }

    public void setComentario(int comentario) {
        this.comentario = comentario;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getF_creacion() {
        return f_creacion;
    }

    public void setF_creacion(LocalDateTime f_creacion) {
        this.f_creacion = f_creacion;
    }
}