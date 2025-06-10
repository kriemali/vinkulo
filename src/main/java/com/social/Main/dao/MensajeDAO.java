package com.social.Main.dao;

import com.social.Main.bo.*;
import com.social.Main.srv.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MensajeDAO {
    /**
     *
     * @param mensaje
     * @return idcreado
     * Recibe los parametros para crear un mensaje y devuelve el identificador del nuevo mensaje creado.
     */
    public static int insertMensaje(Mensaje mensaje){
        int idcreado=0;
        String sql = "INSERT INTO MENSAJE(Emisor,Receptor,content) VALUES (?,?,?)";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, mensaje.getEmisor());
            stmt.setInt(2, mensaje.getReceptor());
            stmt.setString(3,mensaje.getContenido());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("No se ha insertado el mensaje, no se ha añadido ninguna fila");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    idcreado = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error MensajeDAO: " + e);
        }
        return idcreado;
    }

    /**
     *
     * @param id
     * @return Obtiene el contenido de un mensaje usando su Id único.
     */
    public static Mensaje getbyId(int id){
        Mensaje mensaje = null;
        String sql = "SELECT * FROM MENSAJE WHERE id=?";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1,id);
            try (ResultSet rs = stmt.executeQuery()){
                if (rs.next()){
                    Timestamp timestamp = rs.getTimestamp("f_enviado");
                    LocalDateTime f_enviado = null;

                    if (timestamp != null){
                        f_enviado = timestamp.toLocalDateTime();
                    }
                    mensaje = new Mensaje(
                            rs.getInt("id"),
                            rs.getInt("Emisor"),
                            rs.getInt("Receptor"),
                            rs.getString("Content"),
                            f_enviado
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error MensajeDAO: " + e);
            mensaje = new Mensaje (0,0,0,null,null);
        }
        return mensaje;
    }

    /**
     *
     * @param emisor
     * @param receptor
     * @return Lista de mensajes ordenadas en los mas recientes
     * Obtiene todos los mensajes entre dos usuarios (emisor/receptor y viceversa) y los ordena por fecha de envio descendente
     * asi el primer mensaje es el mas reciente.
     */
    public static List<Mensaje> getConversacion(int emisor, int receptor) {
        List<Mensaje> mensajes = new ArrayList<>();
        String sql = "SELECT * FROM MENSAJE WHERE (Emisor = ? AND Receptor = ?) OR (Emisor = ? AND Receptor = ?) ORDER BY f_enviado DESC";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, emisor);
            stmt.setInt(2, receptor);
            stmt.setInt(3, receptor);
            stmt.setInt(4, emisor);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LocalDateTime fechaEnviado = rs.getTimestamp("f_enviado").toLocalDateTime();

                    Mensaje mensaje = new Mensaje(
                            rs.getInt("id"),
                            rs.getInt("Emisor"),
                            rs.getInt("Receptor"),
                            rs.getString("content"),
                            fechaEnviado
                    );
                    mensajes.add(mensaje);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error MensajeDAO: " + e);
        }
        return mensajes;
    }

    /**
     *
     * @param idUsuario
     * @return true/false
     * Borra todos los mensajes para un usuario, tanto los mandados como recibidos.
     */
    public static boolean deleteAll(int idUsuario){
        String sql = "DELETE FROM MENSAJE WHERE Emisor = ? OR Receptor = ?;";
        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUsuario);
            stmt.setInt(2, idUsuario);
            return stmt.executeUpdate() > 0; // Devuelve `true` si se eliminó al menos una fila.
        } catch (SQLException e) {
            System.out.println("Error MensajeDAO: " + e);
            return false;
        }
    }

    /**
     * Obtiene todos los IDs de mensajes en los que un usuario participa (como emisor o receptor)
     * @param idusuario ID del usuario para buscar sus mensajes
     * @return Lista de IDs de mensajes ordenados por fecha (más recientes primero)
     */
    public static List<Integer> Mensajeria(int idusuario) {
        List<Integer> mensajes = new ArrayList<>();
        String sql = "SELECT id FROM MENSAJE WHERE Emisor = ? OR Receptor = ? ORDER BY f_enviado DESC";

        try (Connection conn = Connect.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idusuario);
            stmt.setInt(2, idusuario);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    mensajes.add(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error MensajeDAO: " + e);
        }

        return mensajes;
    }
}
