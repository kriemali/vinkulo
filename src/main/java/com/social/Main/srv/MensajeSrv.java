package com.social.Main.srv;

import com.social.Main.srv.*;
import com.social.Main.bo.*;
import com.social.Main.dao.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MensajeSrv {
    public static int crearMensaje (Mensaje mensaje){
        int idMensaje = MensajeDAO.insertMensaje(mensaje);
        return idMensaje;
    }
    public static List<Mensaje> RecuperarConversacion(int emisor, int receptor){
        List<Mensaje> Conversacion = MensajeDAO.getConversacion(emisor,receptor);
        return Conversacion;
    }

    /**
     * Obtiene todos los mensajes en los que un usuario participa (como emisor o receptor)
     * @param idusuario ID del usuario para buscar sus mensajes
     * @return Lista de objetos Mensaje ordenados por fecha (más recientes primero)
     */
    public static List<Mensaje> Mensajeria(Integer idusuario) {
        // Obtenemos primero la lista de IDs de mensajes
        List<Integer> listamensajes = MensajeDAO.Mensajeria(idusuario);

        // Creamos la lista que vamos a devolver
        List<Mensaje> mensajes = new ArrayList<>();

        // Para cada ID de mensaje, recuperamos el mensaje completo y lo añadimos a la lista
        for (Integer idMensaje : listamensajes) {
            Mensaje mensaje = MensajeDAO.getbyId(idMensaje);
            // Solo añadimos mensajes válidos (no nulos)
            if (mensaje != null && mensaje.getId() != 0) {
                mensajes.add(mensaje);
            }
        }

        // Devolvemos la lista de mensajes completos
        return mensajes;
    }
}
