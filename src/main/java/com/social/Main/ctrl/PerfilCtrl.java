package com.social.Main.ctrl;

import com.social.Main.bo.*;
import com.social.Main.srv.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class PerfilCtrl {
    @Autowired
    ImagenSrv imsrv;
    @RequestMapping("/perfil")
    public String index(HttpSession session, Model model){
        Usuario usuario = (Usuario) session.getAttribute("UsuarioActual");
        model.addAttribute("usuario", usuario);
        return "perfil";
    }
}
