package com.social.Main.dao;

import com.social.Main.bo.*;
import com.social.Main.srv.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class UsuarioDAO {
    public static int insertUsuario(Usuario usuario) {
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
        String sql = "SELECT COUNT(*) FROM Usuario WHERE id = ?";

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

    public static Usuario getbyId(int id) { //PARA OBTENER USUARIO
        Usuario usuario = null;
        String sql = "SELECT * FROM Usuario WHERE id=?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Recuperar los arrays de la base de datos
                    Long[] friendList = null;

                    // Obtener los arrays desde PostgreSQL
                    java.sql.Array sqlFriendList = rs.getArray("FriendList");
                    if (sqlFriendList != null) {
                        friendList = (Long[]) sqlFriendList.getArray();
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

    public static boolean deletebyId(int id) {
        String sql = "DELETE FROM USUARIO WHERE id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0; // Devuelve `true` si se eliminó la publicación
        } catch (SQLException e) {
            System.out.println("Error UsuarioDAO: " + e);
            return false;
        }
    }

    public static boolean updatebyId(int id, Map<String, Object> CamposActualizar) {
        if (CamposActualizar.isEmpty()) {
            return false; // No hay campos para actualizar
        }

        StringBuilder query = new StringBuilder("UPDATE USUARIO SET ");
        List<Object> values = new ArrayList<>();

        for (Map.Entry<String, Object> entry : CamposActualizar.entrySet()) {
            query.append(entry.getKey()).append(" = ?, ");
            values.add(entry.getValue());
        }

        // Eliminar la última coma y agregar la condición WHERE
        query.setLength(query.length() - 2);
        query.append(" WHERE id = ?");
        values.add(id);

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query.toString())) {

            // Asignar valores dinámicos al `PreparedStatement`
            for (int i = 0; i < values.size(); i++) {
                stmt.setObject(i + 1, values.get(i));
            }

            return stmt.executeUpdate() > 0; // Retorna `true` si la actualización fue exitosa
        } catch (SQLException e) {
            System.out.println("Error UsuarioDAO: " + e);
            return false;
        }
    }

    public static Usuario getByUsername(String username){
        Usuario usuario = null;
        String sql = "SELECT * FROM Usuario WHERE username=?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Recuperar los arrays de la base de datos
                    Long[] friendList = null;

                    // Obtener los arrays desde PostgreSQL
                    java.sql.Array sqlFriendList = rs.getArray("FriendList");
                    if (sqlFriendList != null) {
                        friendList = (Long[]) sqlFriendList.getArray();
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
    
    public static List<Integer> Buscador(String usuario) {
    List<Integer> resultados = new ArrayList<>();
    String sql = "SELECT id FROM Usuario WHERE username ILIKE ? OR fullname ILIKE ?";
    
    // Si el parámetro está vacío o es nulo, devolver lista vacía
    if (usuario == null || usuario.trim().isEmpty()) {
        return resultados;
    }
    
    // Preparar el patrón de búsqueda para usar con LIKE
    String patron = "%" + usuario + "%";
    
    try (Connection conn = Connect.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        // Configurar los parámetros para la búsqueda
        stmt.setString(1, patron);
        stmt.setString(2, patron);
        
        // Ejecutar la consulta
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                resultados.add(rs.getInt("id"));
            }
        }
    } catch (SQLException e) {
        System.err.println("Error en la búsqueda de usuarios: " + e.getMessage());
        e.printStackTrace();
    }
    
    return resultados;
}
}