package com.social.Main.dao;

import com.social.Main.bo.*;
import com.social.Main.srv.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ComentarioDAO {
    /**
     * @param comentario
     * @return idcreado
     * Recibe como parametro un comentario, lo almacena en la base de datos y devuelve el id del comentario creado. Posteriormente
     * es el servicio que se encarga de añadir el id comentario en la lista de comentarios de la publicacion
     */
    public static int insertComentario(Comentario comentario) {
        String sql = "INSERT INTO COMENTARIO(autor,publicacion,content) VALUES (?,?,?)";
        int idcreado = 0;
        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, comentario.getAutor());
            stmt.setInt(2, comentario.getPublicacion());
            stmt.setString(3, comentario.getContenido());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("No se ha insertado el comentario, no se ha devuelto una fila nueva");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idcreado = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error: ComentarioDAO: " + e);
        }
        return (idcreado);
    }

    public static Comentario getbyId(int id) {
        Comentario comentario = null;
        String sql = "SELECT * FROM COMENTARIO WHERE id=?";
        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Long[] respuestas = null;
                    Long[] likes = null;

                    java.sql.Array sqlrespuestas = rs.getArray("respuestas");
                    java.sql.Array sqlLikes = rs.getArray("likes");

                    if (sqlrespuestas != null) {
                        respuestas = (Long[]) sqlrespuestas.getArray();
                    }
                    if (sqlLikes != null) {
                        likes = (Long[]) sqlLikes.getArray();
                    }

                    Timestamp timestamp = rs.getTimestamp("f_creacion"); //Pasar f_creacion de timestamp a localdatetime
                    LocalDateTime fechacreacion = null;
                    if (timestamp != null) {
                        fechacreacion = timestamp.toLocalDateTime();
                    }

                    comentario = new Comentario(rs.getInt("id"), rs.getInt("autor"), rs.getInt("publicacion"), fechacreacion, rs.getString("content"), respuestas, likes);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO:" + e);
        }
        return comentario;
    }

    /**
     * @param id
     * @return true o false dependiendo de si se ha borrado el comentario o no.
     */
    public static boolean deletebyId(int id) {
        String sql = "DELETE FROM COMENTARIO WHERE id = ?";
        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0; // Devuelve `true` si se eliminó el comentario
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO: " + e);
            return false;
        }
    }

    /**
     * @param id
     * @param CamposActualizar
     * @return true o false dependiendo de si la modificación se ha realizado o no
     * Recibe el Comentario a modificar y un model map que incluye campos a modificar, monta una query sql dinamicamente para modificar lo que haga falta.
     */
    public static boolean updatebyId(int id, Map<String, Object> CamposActualizar) {
        if (CamposActualizar.isEmpty()) {
            return false; // No hay campos para actualizar
        }

        StringBuilder query = new StringBuilder("UPDATE COMENTARIO SET ");
        List<Object> values = new ArrayList<>();

        for (Map.Entry<String, Object> entry : CamposActualizar.entrySet()) {
            query.append(entry.getKey()).append(" = ?, ");
            values.add(entry.getValue());
        }

        // Eliminar la última coma y agregar la condición WHERE
        query.setLength(query.length() - 2);
        query.append(" WHERE id = ?");
        values.add(id);

        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(query.toString())) {

            // Asignar valores dinámicos al `PreparedStatement`
            for (int i = 0; i < values.size(); i++) {
                stmt.setObject(i + 1, values.get(i));
            }

            return stmt.executeUpdate() > 0; // Retorna `true` si la actualización fue exitosa
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO: " + e);
            return false;
        }
    }

    /**
     * @param idAutor
     * @return comentariosList
     * Devuelve una lista con el identificador de cada comentario del que un usuario sea autor.
     */
    public static int[] getbyAutor(int idAutor) {
        List<Integer> comentariosList = new ArrayList<>();
        String sql = "SELECT id FROM COMENTARIO WHERE autor = ?";

        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idAutor);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    comentariosList.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO: " + e);
        }

        // Convertir List<Integer> a int[]
        return comentariosList.stream().mapToInt(i -> i).toArray();
    }

    /**
     * @param idpublicacion
     * @return listaIdPublicaciones
     * Devuelve una lista de identificadores de comentarios que pertenecen a una publicacion
     */
    public static int[] getbyPubl(int idpublicacion) {
        List<Integer> comentariosList = new ArrayList<>();
        String sql = "SELECT id FROM COMENTARIO WHERE publicacion = ? ORDER BY f_creacion DESC";

        try (Connection conn = Connect.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idpublicacion);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    comentariosList.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
        }

        // Convertir List<Integer> a int[]
        return comentariosList.stream().mapToInt(i -> i).toArray();
    }
}
