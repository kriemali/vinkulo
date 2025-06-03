package com.social.Main.srv;

import com.social.Main.bo.*;
import com.social.Main.dao.*;

public class PublicacionSrv {
    /**
     * Elimina una publicación y todos los comentarios asociados a ella,
     * basándose en el identificador proporcionado.
     *
     * @param id el identificador de la publicación que se desea eliminar junto con sus comentarios asociados
     * @return true si la eliminación de la publicación y sus comentarios fue exitosa, false en caso contrario
     */
    public static boolean BorrarPublicacion(int id){
        boolean borrado = false;
        Publicacion publicacion  = PublicacionDAO.getbyId(id);
        //Borrar todos las comentarios asignadas a esta publicacion
        Long[] comentarios = publicacion.getComentarios();
        if (comentarios != null){
            for (Long idComentario : comentarios){
                int idInt = idComentario.intValue();
                ComentarioSrv.BorrarComentario(idInt);
            }
        }
        //Finalmente borramos la publicacion actual
        borrado = PublicacionDAO.deletebyId(id);

        return borrado;
    }

    public static int crearPublicacion(Publicacion publicacion){
        int idpublicacion = PublicacionDAO.insertPublicacion(publicacion);
        return idpublicacion;
    }

    public static Publicacion recuperarPublicacionporId(int idpublicacion){
        Publicacion publicacion = PublicacionDAO.getbyId(idpublicacion);
        return publicacion;
    }

    //todo recuperarPorAutor
}
