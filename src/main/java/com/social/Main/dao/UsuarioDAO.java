package com.social.Main.dao;

import com.social.Main.bo.*;
import com.social.Main.srv.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {
    public static int crearUsuario(Usuario usuario) {
        int idcreado = 0;
        String sql = "INSERT INTO USUARIO(username,password,fullname,email) VALUES (?,?,?,?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getUsername());
            stmt.setString(2, usuario.getPassword());
            stmt.setString(3, usuario.getFullname());
            stmt.setString(4, usuario.getEmail());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("No se ha insertado el usuario, no se ha añadido ninguna fila");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idcreado = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
        return (idcreado);
    }

    public static boolean usernameExists(String username) {
        boolean exists = false;
        String sql = "SELECT COUNT(*) FROM USUARIO WHERE username = ?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    exists = rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
        return exists;
    }

    public static boolean userIdExists(int id) {
        boolean exists = false;
        String sql = "SELECT COUNT(*) FROM \"Usuario\" WHERE id = ?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    exists = rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
        return exists;
    }

    public static Usuario getUsuarioById(int id) { //PARA OBTENER USUARIO
        Usuario usuario = null;
        String sql = "SELECT id, username, password, fullname, email, \"FriendList\", \"PendingList\", \"SentList\", admin, foto_perfil FROM \"Usuario\" WHERE id = ?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Recuperar los arrays de la base de datos
                    Long[] friendList = null;
                    Long[] pendingList = null;
                    Long[] sentList = null;

                    // Obtener los arrays desde PostgreSQL
                    java.sql.Array sqlFriendList = rs.getArray("FriendList");
                    if (sqlFriendList != null) {
                        friendList = (Long[]) sqlFriendList.getArray();
                    }

                    java.sql.Array sqlPendingList = rs.getArray("PendingList");
                    if (sqlPendingList != null) {
                        pendingList = (Long[]) sqlPendingList.getArray();
                    }

                    java.sql.Array sqlSentList = rs.getArray("SentList");
                    if (sqlSentList != null) {
                        sentList = (Long[]) sqlSentList.getArray();
                    }

                    // Obtener foto_perfil como Integer para manejar null
                    Integer fotoPerfil = null;
                    if (rs.getObject("foto_perfil") != null) {
                        fotoPerfil = rs.getInt("foto_perfil");
                    }

                    // Crear el objeto Usuario con todos los datos
                    usuario = new Usuario(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("fullname"),
                            rs.getString("email"),
                            friendList,
                            pendingList,
                            sentList,
                            fotoPerfil,
                            rs.getBoolean("admin")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }

        return usuario;
    }
}