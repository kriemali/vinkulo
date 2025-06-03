package com.social.Main.srv;

import com.social.Main.bo.*;
import com.social.Main.dao.*;

import java.util.ArrayList;
import java.util.List;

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
}
