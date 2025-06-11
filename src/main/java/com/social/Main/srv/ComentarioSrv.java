package com.social.Main.srv;


import com.social.Main.bo.*;
import com.social.Main.dao.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Service
public class ComentarioSrv {

    /**
     * 
     * @param id
     * @return borrado(t/f)
     * Borra todas las respuestas de un comentario y posteriormente borra el comentario en cuestión
     * También elimina la referencia al comentario en la publicación asociada
     */
    public static boolean borrarComentario(int id){
        boolean borrado = false;
        Comentario comentario = ComentarioDAO.getbyId(id);
        if (comentario == null){
            borrado = true;
            return borrado;
        }
        
        // Obtener la publicación asociada al comentario
        Publicacion publicacion = PublicacionDAO.getbyId(comentario.getPublicacion());
        if (publicacion != null && publicacion.getComentarios() != null) {
            // Crear una nueva lista de comentarios sin el comentario que vamos a borrar
            Long idComentarioLong = Long.valueOf(id);
            Long[] comentariosActuales = publicacion.getComentarios();
            List<Long> nuevosComentariosList = new ArrayList<>();
            
            // Filtrar los comentarios para excluir el que vamos a borrar
            for (Long idComentario : comentariosActuales) {
                if (!idComentario.equals(idComentarioLong)) {
                    nuevosComentariosList.add(idComentario);
                }
            }
            
            // Convertir la lista filtrada a un array
            Long[] nuevosComentarios = nuevosComentariosList.toArray(new Long[0]);
            
            // Actualizar la publicación con la nueva lista de comentarios
            Map<String, Object> camposActualizar = new HashMap<>();
            camposActualizar.put("comments", nuevosComentarios);
            
            // Actualizar la publicación en la base de datos
            boolean publicacionActualizada = PublicacionDAO.updatebyId(publicacion.getId(), camposActualizar);
            
            if (!publicacionActualizada) {
                // Si hay un error al actualizar la publicación, registrar error pero continuar con el borrado
                System.err.println("Error al actualizar la lista de comentarios en la publicación ID: " + publicacion.getId());
            }
        }
        
        //Borrar todas las respuestas asignadas a este comentario
        Long[] respuestas = comentario.getRespuestas();
        if (respuestas != null){
            for (Long idRespuesta : respuestas){
                int idInt = idRespuesta.intValue();
                RespuestaDAO.deletebyId(idInt);
            }
        }
        
        //Vaciar la lista de respuestas en el comentario para evitar referencias huérfanas
        Map<String, Object> camposActualizar = new HashMap<>();
        camposActualizar.put("respuestas", null);
        ComentarioDAO.updatebyId(id, camposActualizar);
        
        //Finalmente borramos el comentario actual
        borrado = ComentarioDAO.deletebyId(id);
        
        return borrado;
    }

    /**
     *
     * @param idPublicacion
     * @param comentario
     * @return Creado (T/F)
     * Primero crea el comentario, después añade el id de este en la lista de comentarios que tiene la publicacion.
     */
    public static boolean Comentar(int idPublicacion, Comentario comentario){
        boolean creado = false;
        //Primero creamos el comentario en cuestión
        int idComentario = ComentarioDAO.insertComentario(comentario);
        if (idComentario == 0){
            throw new RuntimeException("ComentarioSrv: No se ha creado el comentario");
        }
        //Si se consigue crear el comentario, este ahora se asigna a la publicacion
        Publicacion publicacion = PublicacionDAO.getbyId(idPublicacion);
        Long[] comentarios = publicacion.getComentarios();
        
        // Añadir el nuevo comentario a la lista de comentarios de la publicación
        Long idComentarioLong = Long.valueOf(idComentario);
        Long[] nuevosComentarios;
        
        if (comentarios == null) {
            // Si no hay comentarios previos, crear un nuevo array con este comentario
            nuevosComentarios = new Long[1];
            nuevosComentarios[0] = idComentarioLong;
        } else {
            // Si ya hay comentarios, crear un nuevo array con espacio para uno más
            nuevosComentarios = new Long[comentarios.length + 1];
            System.arraycopy(comentarios, 0, nuevosComentarios, 0, comentarios.length);
            nuevosComentarios[comentarios.length] = idComentarioLong;
        }
        
        // Actualizar la publicación con el nuevo array de comentarios
        java.util.Map<String, Object> camposActualizar = new java.util.HashMap<>();
        camposActualizar.put("comments", nuevosComentarios);
        
        creado = PublicacionDAO.updatebyId(idPublicacion, camposActualizar);

        if (!creado){
            ComentarioDAO.deletebyId(idComentario);
            throw new RuntimeException("Se creo el comentario pero no se anadio correctamente asi que se hizo rollback");
        }
        return creado;
    }

    /**
     *
     * @param idComentario
     * @return Comentario comentario
     * Devuelve el comentario en cuestión, todos sus datos.
     */
    public static Comentario recuperarPorId(int idComentario){
        Comentario comentario = ComentarioDAO.getbyId(idComentario);
        return comentario;
    }

    /**
     *
     * @param idAutor
     * @return Lista de comentarios
     * Devuelve una lista con todos los comentarios de los que idAutor es autor.
     */
    public static List<Comentario> recuperarPorAutor(int idAutor){
        //Obtenemos la lista de id de cada comentario escrito por el autor idAutor
        int[] ListaIdComentario = ComentarioDAO.getbyAutor(idAutor);
        //
        List<Comentario> comentarios = new ArrayList<>();
        //Creamos una lista de objetos comentarios que contiene los datos de cada comentario
        for (int idcomentario:ListaIdComentario){
            comentarios.add(ComentarioSrv.recuperarPorId(idcomentario));
        }
        //Devolvemos la nueva lista
        return comentarios;
    }

    /**
     *
     * @param idpublicacion
     * @return list(Comentario)
     *     Devuelve una lista con todos los comentarios de una publicacion
     */
    public static List<Comentario> recuperarPorPublicacion(int idpublicacion){
        //Obtenemos la lista de id de cada comentario escrito por el autor idAutor
        int[] ListaIdComentario = ComentarioDAO.getbyPubl(idpublicacion);
        //
        List<Comentario> comentarios = new ArrayList<>();
        //Creamos una lista de objetos comentarios que contiene los datos de cada comentario
        for (int idcomentario:ListaIdComentario){
            comentarios.add(ComentarioSrv.recuperarPorId(idcomentario));
        }
        //Devolvemos la nueva lista
        return comentarios;
    }
 }