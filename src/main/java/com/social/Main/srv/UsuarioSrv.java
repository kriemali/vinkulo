package com.social.Main.srv;

import com.social.Main.bo.*;
import com.social.Main.dao.*;
import com.social.Main.srv.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UsuarioSrv {
    /**
     * @param usuario
     * @return userid
     * Comprueba que no exista el usuario por nombre de usuario, en caso afirmativo lo crea y devuelve el id del usuario creado.
     */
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

    /**
     * @param id
     * @return Usuario usuario
     * Comprueba si existe el usuario, en caso postivo devuelve un objeto usuario con toda la información de este.
     */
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

    /**
     * @param idSolicita
     * @param idRecibe   Se encarga de hacer que el usuario solicitante siga al receptor metiendo el id del receptor en la lista de amigos del solicitante
     */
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

    /**
     * @param id
     * @return borrado (t/f)
     * Borra primero lo relacionado con el usuario y posteriormente lo borra él
     */
    public boolean BorrarUsuario(int id) {
        boolean borrado = false;

        // 1. Borrar respuestas
        int[] respuestas = RespuestaDAO.getbyAutor(id);
        if (respuestas != null) {
            Arrays.stream(respuestas).forEach(RespuestaDAO::deletebyId);
        }

        // 2. Borrar comentarios (incluye borrar las respuestas de cada comentario)
        int[] comentarios = ComentarioDAO.getbyAutor(id);
        if (comentarios != null) {
            Arrays.stream(comentarios).forEach(ComentarioSrv::borrarComentario);
        }

        // 3. Borrar publicaciones (incluye borrar los comentarios de cada publicación)
        int[] publicaciones = PublicacionDAO.getbyAutor(id);
        if (publicaciones != null) {
            Arrays.stream(publicaciones).forEach(PublicacionSrv::borrarPublicacion);
        }

        // 4. Borrar mensajes escritos o recibidos por este usuario
        boolean borrarMensajes = MensajeDAO.deleteAll(id);

        // 4. Finalmente borrar el usuario
        borrado = UsuarioDAO.deletebyId(id);

        return borrado;
    }

    /**
     * @param idUsuario
     * @param nuevaFoto
     * @return realizado (t/f)
     * Almacena la imagen en cuestión en la base de datos y después la asigna al usuario.
     */
    public boolean cambiarFotoPerfil(int idUsuario, Imagen nuevaFoto) {
        //Almacenamos la imagen en la base de datos.
        int idimagen = ImagenSrv.InsertarImagen(nuevaFoto.getContenido());
        long idimagenlong = idimagen;
        Map<String, Object> camposActualizar = new HashMap<>();
        camposActualizar.put("foto_perfil", idimagenlong);
        boolean realizado = UsuarioDAO.updatebyId(idUsuario, camposActualizar);
        return realizado;
    }

    public boolean validarUsuario(String username, String password) {
        boolean valido = false;
        Usuario usuario = UsuarioDAO.getByUsername(username);
        if (username.equals(usuario.getUsername()) && password.equals(usuario.getPassword())) {
            valido = true;
        }
        return valido;
    }

    public Usuario RecuperarPorUsuario(String username) {
        Usuario usuario = UsuarioDAO.getByUsername(username);
        return usuario;
    }

    public List<Usuario> Buscador(String cadena) {
        List<Integer> resultados = UsuarioDAO.Buscador(cadena);
        List<Usuario> usuarios = new ArrayList<>();

        for (Integer id : resultados) {
            Usuario usuario = RecuperarUsuarioPorId(id);
            if (usuario != null) {
                usuarios.add(usuario);
            }
        }
        return usuarios;
    }

    /**
     * Actualiza los datos de un usuario
     * @param idUsuario ID del usuario a actualizar
     * @param nuevosDatos Mapa con los campos a actualizar
     * @return true si la actualización fue exitosa, false en caso contrario
     */
    public boolean actualizarPerfil(int idUsuario, Map<String, Object> nuevosDatos) {
        try {
            // Verificar que el usuario existe
            if (!UsuarioDAO.userIdExists(idUsuario)) {
                throw new RuntimeException("Usuario no encontrado");
            }
            
            // Si se va a actualizar el nombre de usuario, verificar que no exista otro usuario con ese nombre
            if (nuevosDatos.containsKey("username")) {
                String nuevoUsername = (String) nuevosDatos.get("username");
                Usuario usuarioActual = UsuarioDAO.getbyId(idUsuario);
            
                // Si el nuevo username es diferente al actual y ya existe, lanzar excepción
                if (!nuevoUsername.equals(usuarioActual.getUsername()) && UsuarioDAO.usernameExists(nuevoUsername)) {
                    throw new RuntimeException("El nombre de usuario ya está en uso");
                }
            }
            
            // Realizar la actualización usando updatebyId
            boolean actualizado = UsuarioDAO.updatebyId(idUsuario, nuevosDatos);
            
            if (!actualizado) {
                throw new RuntimeException("Error al actualizar el perfil");
            }
            
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Error al actualizar el perfil: " + e.getMessage());
        }
    }
}