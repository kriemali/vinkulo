package com.social.Main.srv;

import com.social.Main.srv.*;
import com.social.Main.bo.*;
import com.social.Main.dao.*;

import java.util.List;

public class MensajeSrv {
    public static int crearMensaje (Mensaje mensaje){
        int idMensaje = MensajeDAO.insertMensaje(mensaje);
        return idMensaje;
    }
    public static List<Mensaje> RecuperarConversacion(int emisor, int receptor){
        List<Mensaje> Conversacion = MensajeDAO.getConversacion(emisor,receptor);
        return Conversacion;
    }

    // todo RecuperarConversacionesUsuario
}
