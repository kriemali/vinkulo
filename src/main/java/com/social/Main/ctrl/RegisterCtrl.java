package com.social.Main.ctrl;

import com.social.Main.bo.*;
import com.social.Main.srv.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.ArrayList;

@Controller
public class RegisterCtrl {

    @Autowired
    private UsuarioSrv usurv;

    //todo crear la logica para tambien poner una foto de perfil al crear el usuario, crear respuestas correctas y labels de errores por si los hay.
    @PostMapping("/register")
    public String RegistrarUsuario(String username, String password, String fullname, String email, byte[] PP, HttpSession session, Model model){
        Long[] friendlistVacia = new Long[0];
        Usuario usuario = new Usuario(0,username,password,fullname,email,friendlistVacia,null,false);
        int nuevoUsuarioId = usurv.crearUsuario(usuario);
        if (nuevoUsuarioId != 0){
            usuario = usurv.RecuperarUsuarioPorId(nuevoUsuarioId);
            session.setAttribute("UsuarioActual", usuario);
            return "Usuario " + usuario.getUsername() + " creado, con Id: " + usuario.getId();
        }
        else{
            return "Usuario no pudo ser creado";
        }
    }

}
