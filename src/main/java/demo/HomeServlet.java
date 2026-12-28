package demo;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns="/home", loadOnStartup=1)
public class HomeServlet extends HttpServlet {
    @Override public void init() throws ServletException {
        try {
            Database.init();
        } catch (Exception e) {
            throw new ServletException("Check database settings and schema.", e);
        }
    }

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.setHeader("Cache-Control", "no-store");
        var session = req.getSession();
        if (session.getAttribute("csrf") == null) RequestGuard.rotate(session);
        req.setAttribute("localDemo", Database.LOCAL);
        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, res);
    }
}
