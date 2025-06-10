package com.social.Main.ctrl;

import com.social.Main.bo.*;
import com.social.Main.srv.*;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
public class PerfilCtrl {


    @Autowired
    ImagenSrv imsrv;
    @Autowired
    PublicacionSrv publisrv;

    private static final Logger logger = LoggerFactory.getLogger(PublicacionCtrl.class);

    @RequestMapping("/perfil")
    public String index(HttpSession session, Model model){
        Usuario usuario = (Usuario) session.getAttribute("UsuarioActual");
        model.addAttribute("usuario", usuario);
        // Recuperar las publicaciones del usuario utilizando RecuperarPorAutor
        List<Publicacion> publicacionesUsuario = publisrv.RecuperarPorAutor(usuario.getId());

        // Ordenar las publicaciones por fecha de creación (más recientes primero)
        if (publicacionesUsuario != null && !publicacionesUsuario.isEmpty()) {
            publicacionesUsuario.sort((p1, p2) -> {
                if (p1.getF_creacion() == null) return 1;
                if (p2.getF_creacion() == null) return -1;
                return p2.getF_creacion().compareTo(p1.getF_creacion());
            });

            logger.info("Se encontraron {} publicaciones para el usuario ID: {}",
                    publicacionesUsuario.size(), usuario.getId());
        } else {
            logger.info("No se encontraron publicaciones para el usuario ID: {}",
                    usuario.getId());
        }

        model.addAttribute("publicaciones", publicacionesUsuario);

        /*// Recuperar los seguidores del usuario
        List<Usuario> seguidores = ususrv.obtenerSeguidores(usuario.getId());
        model.addAttribute("seguidores", seguidores);*/

        return "perfil";
    }


}
