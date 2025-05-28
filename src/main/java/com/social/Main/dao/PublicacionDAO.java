package com.social.Main.dao;

import com.social.Main.bo.*;
import com.social.Main.srv.*;

import java.sql.*;
import java.time.LocalDateTime;

public class PublicacionDAO {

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

    public static Publicacion getbyId(int id) {
        Publicacion publicacion = null;
        String sql = "SELECT * FROM PUBLICACION WHERE ID=?";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Long[] comentarios = null;
                    Long[] likes = null;

                    java.sql.Array sqlComentarios = rs.getArray("coments");
                    java.sql.Array sqlLikes = rs.getArray("likes");

                    if (sqlComentarios != null){
                        comentarios = (Long[]) sqlComentarios.getArray();
                    }
                    if (sqlLikes!= null){
                        likes = (Long[]) sqlLikes.getArray();
                    }

                    Timestamp timestamp = rs.getTimestamp("f_creacion"); //Pasar f_creacion de timestamp a localdatetime
                    LocalDateTime fechacreacion= null;
                    if (timestamp != null){
                        fechacreacion = timestamp.toLocalDateTime();
                    }

                    publicacion = new Publicacion(
                            rs.getInt("id"),
                            rs.getInt("autor"),
                            rs.getString("content"),
                            rs.getInt("imagen"),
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
}
