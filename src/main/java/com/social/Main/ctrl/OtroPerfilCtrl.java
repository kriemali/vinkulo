package com.social.Main.ctrl;

import com.social.Main.bo.Usuario;
import com.social.Main.srv.ImagenSrv;
import com.social.Main.srv.UsuarioSrv;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class OtroPerfilCtrl {
    @Autowired
    ImagenSrv imsrv;

    @Autowired
    UsuarioSrv ususrv;
    @RequestMapping("/otroperfil")
    public String index(int id,HttpSession session, Model model){
        Usuario usuario = ususrv.RecuperarUsuarioPorId(id);
        model.addAttribute("usuario", usuario);
        return "otroperfil";
    }
}
