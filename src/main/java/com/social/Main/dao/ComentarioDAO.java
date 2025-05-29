package com.social.Main.dao;

import com.social.Main.bo.*;
import com.social.Main.srv.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ComentarioDAO {
    /**
     *
     * @param comentario
     * @return idcreado
     * Recibe como parametro un comentario, lo almacena en la base de datos y devuelve el id del comentario creado. Posteriormente
     * es el servicio que se encarga de añadir el id comentario en la lista de comentarios de la publicacion
     */
    public static int insertComentario(Comentario comentario){
        String sql = "INSERT INTO COMENTARIO(autor,publicacion,content) VALUES (?,?,?)";
        int idcreado = 0;
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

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
}
