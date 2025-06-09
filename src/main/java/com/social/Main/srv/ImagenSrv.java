package com.social.Main.srv;

import com.social.Main.dao.ImagenDAO;
import com.social.Main.bo.*;
import org.springframework.stereotype.Service;

@Service
public class ImagenSrv {
    public static int InsertarImagen(byte[] imagen){ //Para añadir imagen a la base de datos
        int id = ImagenDAO.insertarImagen(imagen);
        return id;
    }

    public byte[] RecuperarImagenPorId(int id){
        byte[] imagen = ImagenDAO.getbyId(id);
        return imagen;
    }

    /**
     * Procesa una imagen en formato Base64 y la convierte en un objeto Imagen
     * @param base64Image La imagen codificada en Base64
     * @return Un objeto Imagen con los bytes de la imagen, o null si hubo un error
     */
    public static Imagen procesarImagen(String base64Image) {
        if (base64Image == null || base64Image.isEmpty()) {
            return null;
        }

        try {
            // Decodificamos la cadena Base64 a bytes
            byte[] imageBytes = java.util.Base64.getDecoder().decode(base64Image);

            // Creamos y devolvemos el objeto Imagen
            return new Imagen(0, imageBytes);
        } catch (Exception e) {
            System.err.println("Error al procesar la imagen: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
