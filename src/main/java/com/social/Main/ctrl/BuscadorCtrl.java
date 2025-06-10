package com.social.Main.ctrl;

import com.social.Main.bo.Usuario;
import com.social.Main.srv.UsuarioSrv;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
public class BuscadorCtrl {

    @Autowired
    UsuarioSrv ususrv;

    @RequestMapping("/buscador")
    public String index(String cadena, HttpSession session, Model model){
        List<Usuario> usuarios = ususrv.Buscador(cadena);
        model.addAttribute("usuarios",usuarios);
        return "buscadorusuarios";
    }

    @RequestMapping("/abrirbuscador")
    public String showErrorPage() {
        return "buscadorusuarios";
    }
}
