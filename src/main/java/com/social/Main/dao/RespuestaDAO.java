package com.social.Main.dao;

import com.social.Main.bo.*;
import com.social.Main.srv.Connect;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RespuestaDAO {
    /**
     *
     * @param respuesta
     * @return respuesta
     * Inserta en la base de datos una fila respuesta y devuelve el id de la respuesta generada
     */
    public static int insertRespuesta(Respuesta respuesta){
        String sql = "INSERT INTO RESPUESTA(autor,comentario,content) VALUES (?,?,?)";
        int idcreado = 0;
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, respuesta.getAutor());
            stmt.setInt(2, respuesta.getComentario());
            stmt.setString(3, respuesta.getContent());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("No se ha insertado la respuesta, no se ha devuelto una fila nueva");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idcreado = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error: RespuestaDAO: " + e);
        }
        return (idcreado);
    }

    public static Respuesta getbyId(int id) {
        Respuesta respuesta = null;
        String sql = "SELECT * FROM RESPUESTA WHERE id=?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Timestamp timestamp = rs.getTimestamp("f_creacion"); //Pasar f_creacion de timestamp a localdatetime
                    LocalDateTime fechacreacion = null;
                    if (timestamp != null) {
                        fechacreacion = timestamp.toLocalDateTime();
                    }

                    respuesta = new Respuesta(
                            rs.getInt("id"),
                            rs.getInt("autor"),
                            rs.getInt("comentario"),
                            rs.getString("content"),
                            fechacreacion
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO:" + e);
        }
        return respuesta;
    }

    /**
     *
     * @param id
     * @return true o false dependiendo de si se ha borrado una respuesta o no.
     */
    public static boolean deletebyId(int id) {
        String sql = "DELETE FROM COMENTARIO WHERE id = ?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0; // Devuelve `true` si se eliminó el comentario
        } catch (SQLException e) {
            System.out.println("Error ComentarioDAO: " + e);
            return false;
        }
    }

    /**
     *
     * @param idAutor
     * @return RespuestasList[]
     * Devuelve todas las respuestas que haya escrito
     */
    public static int[] getbyAutor(int idAutor) {
        List<Integer> RespuestasList = new ArrayList<>();
        String sql = "SELECT id FROM RESPUESTA WHERE autor = ?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idAutor);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    RespuestasList.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error PublicacionDAO: " + e);
        }

        // Convertir List<Integer> a int[]
        return RespuestasList.stream().mapToInt(i -> i).toArray();
    }
}
