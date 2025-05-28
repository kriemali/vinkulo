package com.social.Main.bo;

import java.time.LocalDateTime;

public class Mensaje {
    private int id;
    private int emisor;
    private int receptor;
    private String contenido;
    private LocalDateTime f_enviado;

    public Mensaje(int id, int emisor, int receptor, String contenido, LocalDateTime f_enviado) {
        this.id = id;
        this.emisor = emisor;
        this.receptor = receptor;
        this.contenido = contenido;
        this.f_enviado = f_enviado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEmisor() {
        return emisor;
    }

    public void setEmisor(int emisor) {
        this.emisor = emisor;
    }

    public int getReceptor() {
        return receptor;
    }

    public void setReceptor(int receptor) {
        this.receptor = receptor;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public LocalDateTime getF_enviado() {
        return f_enviado;
    }

    public void setF_enviado(LocalDateTime f_enviado) {
        this.f_enviado = f_enviado;
    }
}