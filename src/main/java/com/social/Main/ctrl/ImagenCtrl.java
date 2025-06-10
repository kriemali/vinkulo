package com.social.Main.ctrl;

import com.social.Main.bo.Imagen;
import com.social.Main.srv.ImagenSrv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ImagenCtrl {

    // Crear una instancia del logger para esta clase
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    ImagenSrv imsrv;

    @GetMapping("/imagen/{id}")
    public ResponseEntity<byte[]> obtenerImagen(@PathVariable("id") Integer id) {
        //logger.info("Solicitando imagen con ID: {}", id);

        try {
            // Recuperar la imagen de la base de datos
            Imagen imagen = new Imagen(id,imsrv.RecuperarPorId(id));

            if (imagen != null && imagen.getContenido() != null) {
                //logger.info("Imagen encontrada, tamaño: {} bytes", imagen.getContenido().length);

                // Determinar el tipo de contenido (puedes mejorarlo detectando el tipo real)
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.IMAGE_JPEG); // Asumimos JPEG por defecto

                // Devolver la imagen como array de bytes
                return new ResponseEntity<>(imagen.getContenido(), headers, HttpStatus.OK);
            } else {
                logger.warn("No se encontró la imagen con ID: {}", id);
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("Error al recuperar la imagen con ID {}: {}", id, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
