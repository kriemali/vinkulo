package com.social.Main.srv;

import com.social.Main.bo.*;
import com.social.Main.dao.*;
import org.springframework.stereotype.Service;

@Service
public class RespuestaSrv {
    /**
     *
     * @param idComentario
     * @param respuesta
     * @return creado(T/F)
     * Crea una respuesta despues añade el id de esta a la lista de respuestas del comentario.
     */
    public static boolean Responder(int idComentario, Respuesta respuesta){
        boolean creado = false;
        //Primero creamos la respuesta en cuestión
        int idrespuesta = RespuestaDAO.insertRespuesta(respuesta);
        if (idrespuesta == 0){
            new RuntimeException("RespuestaSrv: No se ha creado la respuesta");
            return false;
        }
        //Si se consigue crear la respuesta, esta ahora se asigna al comentario
        Comentario comentario = ComentarioDAO.getbyId(idComentario);
        Long[] respuestas = comentario.getRespuestas();

        // Añadir la respuesta a la lista de respuestas del comentario
        Long idRespuestaLong = Long.valueOf(idrespuesta);
        Long[] nuevasrespuestas;

        if (respuestas == null) {
            // Si no hay respuestas previos, crear un nuevo array con este comentario
            nuevasrespuestas = new Long[1];
            nuevasrespuestas[0] = idRespuestaLong;
        } else {
            // Si ya hay respuestas, crear un nuevo array con espacio para uno más
            nuevasrespuestas = new Long[respuestas.length + 1];
            System.arraycopy(respuestas, 0, nuevasrespuestas, 0, respuestas.length);
            nuevasrespuestas[respuestas.length] = idRespuestaLong;
        }

        // Actualizar la publicación con el nuevo array de respuestas
        java.util.Map<String, Object> camposActualizar = new java.util.HashMap<>();
        camposActualizar.put("respuestas", nuevasrespuestas);

        creado = ComentarioDAO.updatebyId(idComentario, camposActualizar);
        if (!creado){
            boolean borrar = RespuestaDAO.deletebyId(idrespuesta);
            new RuntimeException("Se creo la respuesta pero no se anadio correctamente asi que se hizo rollback");
            return creado;
        }
        return creado;
    }

    public static boolean BorrarRespuesta(int idRespuesta){
        boolean borrada = RespuestaDAO.deletebyId(idRespuesta);
        return borrada;
    }

    //todo recuperarPorAutor
}
