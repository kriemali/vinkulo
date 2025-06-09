package com.social.Main.dao;

import com.social.Main.bo.*;
import com.social.Main.srv.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PublicacionDAO {
    /**
     * @param publicacion objeto relleno con los datos a insertar
     * @return id de la nueva publicacion creada
     */
    public static int insertPublicacion(Publicacion publicacion) {
        int idcreado = 0;
        String sql = "INSERT INTO PUBLICACION(autor,content,imagen) VALUES (?,?,?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, publicacion.getAutor());
            stmt.setString(2, publicacion.getContent());
            stmt.setInt(3, publicacion.getImagen());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("No se ha insertado la publicacion, no se ha devuelto una fila nueva");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idcreado = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error: PublicacionDAO: " + e);
        }
        return (idcreado);
    }

    /**
     * @param id
     * @return Publicacion objeto
     */
    public static Publicacion getbyId(int id) {
        Publicacion publicacion = null;
        String sql = "SELECT * FROM PUBLICACION WHERE id=?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Long[] comentarios = null;
                    Long[] likes = null;

                    java.sql.Array sqlComentarios = rs.getArray("comments");
                    java.sql.Array sqlLikes = rs.getArray("likes");

                    if (sqlComentarios != null) {
                        comentarios = (Long[]) sqlComentarios.getArray();
                    }
                    if (sqlLikes != null) {
                        likes = (Long[]) sqlLikes.getArray();
                    }

                    Timestamp timestamp = rs.getTimestamp("f_creacion"); //Pasar f_creacion de timestamp a localdatetime
                    LocalDateTime fechacreacion = null;
                    if (timestamp != null) {
                        fechacreacion = timestamp.toLocalDateTime();
                    }
                    int idnuevo = rs.getInt("id");
                    int autornuevo = rs.getInt("autor");
                    String contentnuevo = rs.getString("content");
                    Integer idimagennuevo = rs.getInt("imagen");
                    publicacion = new Publicacion(
                            idnuevo,
                            autornuevo,
                            contentnuevo,
                            idimagennuevo,
                            fechacreacion,
                            comentarios,
                            likes
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO:" + e);
        }
        return publicacion;
    }

    /**
     * @param id
     * @param CamposActualizar
     * @return True o false dependiendo de si se han realizado los cambios.
     * Se realiza dinamicamente la construcción del update dependiendo de los datos específicos a modificar para evitar updates innecesarios.
     */
    public static boolean updatebyId(int id, Map<String, Object> CamposActualizar) {
        if (CamposActualizar.isEmpty()) {
            return false; // No hay campos para actualizar
        }

        StringBuilder query = new StringBuilder("UPDATE PUBLICACION SET ");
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
            System.out.println("Error PublicacionDAO: " + e);
            return false;
        }
    }

    /**
     * @param id
     * @return
     */
    public static boolean deletebyId(int id) {
        String sql = "DELETE FROM PUBLICACION WHERE id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0; // Devuelve `true` si se eliminó la publicación
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
            return false;
        }
    }

    /**
     *
     * @param idAutor
     * @return publicacionesList
     * Pilla el id de autor y devuelve una lista con el identificador de cada una de las publicaciones de las que es autor.
     */
    public static int[] getbyAutor(int idAutor) {
        List<Integer> publicacionesList = new ArrayList<>();
        String sql = "SELECT id FROM PUBLICACION WHERE autor = ?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idAutor);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    publicacionesList.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
        }

        // Convertir List<Integer> a int[]
        return publicacionesList.stream().mapToInt(i -> i).toArray();
    }
    public static int[] getMostRecentPublicaciones(int cantidad) {
        List<Integer> publicacionesList = new ArrayList<>();
        String sql = "SELECT id FROM PUBLICACION ORDER BY f_creacion DESC LIMIT ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, cantidad);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    publicacionesList.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
        }
        // Convertir List<Integer> a int[]
        return publicacionesList.stream().mapToInt(i -> i).toArray();
    }
}
