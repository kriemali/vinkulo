package com.social.Main.bo;
import java.time.LocalDateTime;
public class Mensaje {
    private int id;
    private int emisor;
    private int receptor;
    private String contenido;
    private LocalDateTime f_envio;
    private boolean leido;

    public Mensaje(int id, int emisor, int receptor, String contenido, LocalDateTime f_envio, boolean leido) {
        this.id = id;
        this.emisor = emisor;
        this.receptor = receptor;
        this.contenido = contenido;
        this.f_envio = f_envio;
        this.leido = leido;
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

    public LocalDateTime getF_envio() {
        return f_envio;
    }

    public void setF_envio(LocalDateTime f_envio) {
        this.f_envio = f_envio;
    }

    public boolean isLeido() {
        return leido;
    }

    public void setLeido(boolean leido) {
        this.leido = leido;
    }
}