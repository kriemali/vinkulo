package com.social.Main.ctrl;

import Code.objs.Usuario;
import DAOs.UsuarioDAO;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 *
 * @author msanc
 * Está copiado el código, el único cambio hecho es el cambio del nombre de la clase
 */
@WebServlet(name = "loginCtrl", urlPatterns = {"/LoginCtrl"})
public class LoginCtrl extends HttpServlet {
    private final UsuarioSrv usuarioSrv = new UsuarioSrv;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //Vamos a tener dos formas de coger atributos, a traves de los atributos nombre y passsword, o del objeto creado
        String nombre = request.getParameter("username");
        String password = request.getParameter("password");
        Usuario usuario = new Usuario(request.getParameter("username"),request.getParameter("password"));

        try
        //--------Esto es lo que hay que cambiar si queremos que guarde mas o menos cosas en el session--------
        if (usuarioSrv.validarUsuario(nombre, password)){
            boolean admin;
            HttpSession session = request.getSession();
            session.setAttribute("alias", usuario.getsAlias() );
            admin = usuarioDAO.validarAdmin(usuario.getsAlias());
            session.setAttribute("bAdmin", admin);
            session.setAttribute("id", usuario.getiID());
            System.out.println(usuario.toString());
            request.getRequestDispatcher("/GenerarEvento").forward(request, response);

        } else {
            response.getWriter().println("Usuario o contraseña incorrectos.");
            request.getRequestDispatcher("INICIO_SESION.jsp").forward(request, response);
        }
    } catch (Exception e) {
        e.printStackTrace();
        response.getWriter().println("Error de base de datos: " + e.getMessage());
    }
}
@Override
protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    HttpSession session = request.getSession(false);
    if (session != null) {
        session.invalidate(); // Invalida la sesión
    }
    response.sendRedirect("index.jsp"); // Redirige al login
}
}

