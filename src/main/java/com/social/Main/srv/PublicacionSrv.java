package com.social.Main.srv;

import com.social.Main.bo.*;
import com.social.Main.dao.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PublicacionSrv {
    /**
     * Elimina una publicación y todos los comentarios asociados a ella,
     * basándose en el identificador proporcionado.
     *
     * @param id el identificador de la publicación que se desea eliminar junto con sus comentarios asociados
     * @return true si la eliminación de la publicación y sus comentarios fue exitosa, false en caso contrario
     */
    public static boolean borrarPublicacion(int id){
        boolean borrado = false;
        Publicacion publicacion  = PublicacionDAO.getbyId(id);
        //Borrar todos las comentarios asignadas a esta publicacion
        Long[] comentarios = publicacion.getComentarios();
        if (comentarios != null){
            for (Long idComentario : comentarios){
                int idInt = idComentario.intValue();
                ComentarioSrv.borrarComentario(idInt);
            }
        }
        //Vaciar la lista de comentarios en la publicación para evitar referencias huérfanas
        Map<String, Object> camposActualizar = new HashMap<>();
        camposActualizar.put("comments", null);
        camposActualizar.put("likes", null); // También vaciar los likes para asegurar limpieza completa
        PublicacionDAO.updatebyId(id, camposActualizar);
        //Finalmente borramos la publicacion actual
        borrado = PublicacionDAO.deletebyId(id);

        return borrado;
    }

    /**
     *
     * @param publicacion
     * @return idpublicacion
     * Se le entrega los datos para una nueva publicacion la crea y devuelve el id de la nueva creada.
     */
    public static int crearPublicacion(Publicacion publicacion){
        int idpublicacion = PublicacionDAO.insertPublicacion(publicacion);
        return idpublicacion;
    }

    /**
     *
     * @param idpublicacion
     * @return Publiacion publicacion
     * Se le da el id de la publicacion a recuperar y devuelve todos sus datos.
     */
    public static Publicacion recuperarPorId(int idpublicacion){
        Publicacion publicacion = PublicacionDAO.getbyId(idpublicacion);
        return publicacion;
    }

    /**
     *
     * @param id
     * @return listaDevolver
     * Devuelve los datos de todas las publicaciones donde el id otorgado sea el del autor.
     */
    public static List<Publicacion> RecuperarPorAutor(int id){
        boolean UsuarioExiste = UsuarioDAO.userIdExists(id);
        if (!UsuarioExiste){
            throw new RuntimeException("Usuario no existe");
        }
        List<Publicacion> listaDevolver = new ArrayList<>();
        int[] listaIdPublicaciones = PublicacionDAO.getbyAutor(id);
        for (int idPublicacion : listaIdPublicaciones){
            Publicacion publicacionActual = PublicacionDAO.getbyId(idPublicacion);
            listaDevolver.add(publicacionActual);
        }
        return listaDevolver;
    }

    /**
     *
     * @param idpublicacion
     * @param nuevaFoto
     * @return realizado(t/f)
     * Almacena la nueva imagen en base de datos y la asigna a la publicacion a la que se quiere añadir la imagen.
     */
    public boolean ponerImagen(int idpublicacion, Imagen nuevaFoto) {
        //Almacenamos la imagen en la base de datos.
        int idimagen = ImagenSrv.InsertarImagen(nuevaFoto.getContenido());
        long idimagenlong = idimagen;
        Map<String, Object> camposActualizar = new HashMap<>();
        camposActualizar.put("imagen", idimagenlong);
        boolean realizado = UsuarioDAO.updatebyId(idpublicacion, camposActualizar);
        return realizado;
    }

    public List<Publicacion> recuperarPublicaciones(){
        List<Publicacion> listaDevolver = new ArrayList<>();
        int[] listaIdPublicaciones = PublicacionDAO.getMostRecentPublicaciones();
        for (int idPublicacion : listaIdPublicaciones){
            Publicacion publicacionActual = PublicacionDAO.getbyId(idPublicacion);
            listaDevolver.add(publicacionActual);
        }
        return listaDevolver;
    }

    public boolean darlike(Integer idpublicacion, Integer idusuario) {
        Publicacion publicacion = recuperarPorId(idpublicacion);
        Long[] likes = publicacion.getLikes();

        // Convertir el ID del usuario a Long para comparar con el array
        Long idUsuarioLong = idusuario.longValue();

        // Verificar si el array de likes existe
        if (likes != null) {
            // Comprobar si el usuario ya dio like
            for (Long idLike : likes) {
                if (idLike.equals(idUsuarioLong)) {
                    // El usuario ya dio like, no hacer nada
                    return false;
                }
            }

            // Si llegamos aquí, el usuario no ha dado like todavía
            // Crear un nuevo array con un elemento más
            Long[] nuevosLikes = new Long[likes.length + 1];
            System.arraycopy(likes, 0, nuevosLikes, 0, likes.length);
            nuevosLikes[likes.length] = idUsuarioLong;

            // Actualizar la publicación en la base de datos
            Map<String, Object> camposActualizar = new HashMap<>();
            camposActualizar.put("likes", nuevosLikes);

            return PublicacionDAO.updatebyId(idpublicacion, camposActualizar);
        } else {
            // Si no hay likes previos, crear un nuevo array con un solo elemento
            Long[] nuevosLikes = new Long[]{idUsuarioLong};

            // Actualizar la publicación en la base de datos
            Map<String, Object> camposActualizar = new HashMap<>();
            camposActualizar.put("likes", nuevosLikes);

            return PublicacionDAO.updatebyId(idpublicacion, camposActualizar);
        }
    }

    /**
     * Actualiza el contenido de una publicación
     * @param idPublicacion ID de la publicación a modificar
     * @param nuevoContenido Nuevo contenido para la publicación
     * @return true si la actualización fue exitosa, false en caso contrario
     */
    public boolean actualizarContenidoPublicacion(int idPublicacion, String nuevoContenido) {
        try {
            // Verificar que la publicación existe
            Publicacion publicacion = recuperarPorId(idPublicacion);
            if (publicacion == null) {
                throw new RuntimeException("La publicación no existe");
            }
            
            // Verificar que el contenido no esté vacío
            if (nuevoContenido == null || nuevoContenido.trim().isEmpty()) {
                throw new RuntimeException("El contenido no puede estar vacío");
            }
            
            // Crear mapa con el campo a actualizar
            Map<String, Object> camposActualizar = new HashMap<>();
            camposActualizar.put("content", nuevoContenido.trim());
            
            // Actualizar la publicación utilizando updatebyId
            boolean actualizado = PublicacionDAO.updatebyId(idPublicacion, camposActualizar);
            
            if (!actualizado) {
                throw new RuntimeException("Error al actualizar la publicación");
            }
            
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar la publicación: " + e.getMessage());
        }
    }
}