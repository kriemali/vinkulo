package com.social.Main.ctrl;

import com.social.Main.bo.*;
import com.social.Main.srv.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;


@Controller
public class MainCtrl {

    @Autowired
    private PublicacionSrv publicacionSrv;

    /**
     * Method que muestra la página principal con las publicaciones más recientes
     * @param model el modelo para pasar datos a la vista
     * @return la vista principal con las publicaciones
     */
    @RequestMapping("/main")
    public String mostrarPublicaciones(Model model) {
        // Obtener las publicaciones más recientes (máximo 5)
        List<Publicacion> publicaciones = publicacionSrv.recuperarPublicaciones();
        model.addAttribute("publicaciones", publicaciones);
        return "main";
    }
}


