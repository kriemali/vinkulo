package com.social.Main.srv;

import com.social.Main.bo.*;
import com.social.Main.dao.*;

public class UsuarioSrv {
    public int crearUsuario(Usuario usuario) {
        int userid = 0;
        String username = usuario.getUsername();
        boolean existe = UsuarioDAO.usernameExists(username);
        if (!existe) {
            userid = UsuarioDAO.crearUsuario(usuario);
        }
        return (userid);
    }

    public Usuario RecuperarUsuarioPorId(int id) {
        // Verificar primero si el usuario existe
        if (!UsuarioDAO.userIdExists(id)) {
            return null; // Usuario no existe, retornar null
        }

        // Si el usuario existe, recuperarlo
        Usuario usuario = UsuarioDAO.getUsuarioById(id);
        return usuario;
    }
}