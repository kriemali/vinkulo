package com.social.Main.srv;

import com.social.Main.bo.*;
import com.social.Main.dao.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UsuarioSrv {

    public int crearUsuario(Usuario usuario) {
        int userid = 0;
        String username = usuario.getUsername();
        boolean existe = UsuarioDAO.usernameExists(username);
        if (!existe) {
            userid = UsuarioDAO.insertUsuario(usuario);
        } else {
            throw new RuntimeException("Usuario ya existe");
        }

        return (userid);
    }

    public Usuario RecuperarUsuarioPorId(int id) {
        Usuario usuario = null;
        // Verificar primero si el usuario existe
        if (!UsuarioDAO.userIdExists(id)) {
            throw new RuntimeException("Nombre de usuario no encontrado");

        } else { // Si el usuario existe, recuperarlo
            usuario = UsuarioDAO.getbyId(id);
            return usuario;
        }
    }

    public void SeguirPersona(int idSolicita, int idRecibe) {
        Usuario usuario = UsuarioDAO.getbyId(idSolicita);
        boolean existeReceptor = UsuarioDAO.userIdExists(idRecibe);
        if (!existeReceptor) {
            throw new RuntimeException("Usuario ya es seguido por solicitante");
        }
        Long[] lista = usuario.getFriendlist();
        Long idRecibeLong = Long.valueOf(idRecibe);
        for (Long idAmigo : lista) {
            if (idAmigo.equals(idRecibeLong)) {
                throw new RuntimeException("Usuario ya es seguido por solicitante");
            }
        }
        //Si no hay excepciones hasta ahora se puede realizar la modificación
        List<Long> newFriendList = new ArrayList<>();
        // Añadir la lista actual si no es nula
        if (lista != null) {
            newFriendList.addAll(Arrays.asList(lista));
        }

        // Añadir el nuevo amigo
        newFriendList.add(idRecibeLong);
        // Convertir la lista a array para almacenar en la base de datos
        Long[] updatedFriendList = newFriendList.toArray(new Long[0]);

        // Preparar el mapa para la actualización
        Map<String, Object> camposActualizar = new HashMap<>();
        camposActualizar.put("FriendList", updatedFriendList); //Nueva FriendList del solicitante

        // Actualizar en la base de datos usando el metodo updatebyId
        boolean success = UsuarioDAO.updatebyId(idSolicita, camposActualizar);
        if (!success) {
            throw new RuntimeException("Error al actualizar la lista de amigos");
        }
    }
    public void BorrarUsuario (int id){
        //Borrar toda relacion con este usuario: respuestas,comentarios,publicaciones,(Mensajes (emisor o receptor))

        //Respuestas::
        int[] respuestas = RespuestaDAO.getbyAutor(id);
        Arrays.stream(respuestas).forEach(RespuestaDAO::deletebyId);

        //Comentarios //todo hay que borrar todas las respuestas donde comentarioId sea el dado. Crear deletebycomentario en respuestaDAO
        int[] comentarios = ComentarioDAO.getbyAutor(id);
        //Arrays.stream(comentarios).forEach(ComentarioSrv::borrarComentario);

        //Publicaciones //todo hay que borrar todos los comentarios donde publicacionid sea el dado. Creardeletebypublicacion en ComentarioDAO
        int[] publicaciones = PublicacionDAO.getbyAutor(id);
        //Arrays.stream(publicaciones).forEach(PublicacionSrv::borrarPublicacion);

    }
}