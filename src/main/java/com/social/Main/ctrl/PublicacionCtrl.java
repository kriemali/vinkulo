package com.social.Main.ctrl;

import com.social.Main.bo.*;
import com.social.Main.srv.*;
import com.social.Main.dao.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class PublicacionCtrl {

    @Autowired
    UsuarioSrv ususrv;

    @Autowired
    PublicacionSrv publisrv;

    @Autowired
    ImagenSrv imsrv;

    @Autowired
    ComentarioSrv comsrv;

    @PostMapping("/publicacion")
    public void index(int id, HttpSession session, Model model, int estado, int autor, String content, String Imagen){
        boolean creada = false;
        int idpublicacion = 0;
        Publicacion publicacion;
        if (estado == 1){ //Creacion
            //Creamos la publicacion
            publicacion = new Publicacion(0,autor,content,null,null,null,null);
            idpublicacion = publisrv.crearPublicacion(publicacion);
            // Procesamos la imagen
            Imagen imagen = imsrv.procesarImagen(Imagen);
            boolean imagenAlmacenada = publisrv.ponerImagen(idpublicacion,imagen);
            if (!imagenAlmacenada){
                publisrv.borrarPublicacion(idpublicacion);
            }
            creada = true;
            estado = 2;
        }

        if (estado == 2){ //Visualizacion
            if (creada) {
                int idrecuperar = idpublicacion; //Id de la publicacion recien creada
                publicacion = publisrv.recuperarPorId(idrecuperar);
            }
            else{
                int idrecuperar = id; //Id de la publicacion buscada, dado en parametros
                publicacion = publisrv.recuperarPorId(idrecuperar);
            }
            List<Comentario> comentarios = comsrv.recuperarPorAutor(publicacion.getAutor());
            model.addAttribute(publicacion); //Mandamos al html la publicacion buscada
            model.addAttribute(comentarios); //Mandamos tambien su lista de comentarios

        }

        if (estado == 3){ //Modificado
            Map<String, Object> CamposActualizar = new HashMap<>();

            if (!content.isEmpty()){
                CamposActualizar.put("content", content);
            }
            if (!Imagen.isEmpty()){
                // Procesamos la imagen n
                Imagen imagen = imsrv.procesarImagen(Imagen);
                boolean imagenAlmacenada = publisrv.ponerImagen(idpublicacion,imagen);
            }
            boolean modificar = PublicacionDAO.updatebyId(id,CamposActualizar);
            if (modificar){
                System.out.println("Nuevo contenido agregado correctamente: " + content);
            }
        }
    }


}
