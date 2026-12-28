package demo;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

@WebServlet("/api")
public class ApiServlet extends HttpServlet {
    private final Gson json = new Gson();

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String action = Objects.toString(req.getParameter("action"), "");
        var session = req.getSession();
        if ("visitor".equals(action)) {
            req.changeSessionId();
            res.setHeader("X-CSRF-Token", RequestGuard.rotate(session));
            session.setAttribute("role", "Visitor");
            session.setAttribute("user", "visitor");
        }
        if (("session".equals(action) || "visitor".equals(action))
                && "Visitor".equals(session.getAttribute("role"))) {
            res.getWriter().print(Visitor.records());
            return;
        }
        if ("logout".equals(action)) {
            session.invalidate();
            res.setHeader("X-CSRF-Token", RequestGuard.rotate(req.getSession(true)));
            res.getWriter().print("{\"signedIn\":false}");
            return;
        }
        try (Connection c = Database.open()) {
            var service = new BankService(c);
            String user = (String) session.getAttribute("user");
            if ("login".equals(action) || "register".equals(action)) {
                String username = Objects.toString(req.getParameter("username"), "").strip().toLowerCase(Locale.ROOT);
                String password = req.getParameter("password");
                if ("register".equals(action)) service.register(username, password, req.getParameter("name"));
                String role = service.authenticate(username, password);
                req.changeSessionId();
                res.setHeader("X-CSRF-Token", RequestGuard.rotate(session));
                session.setAttribute("user", username);
                session.setAttribute("role", role);
                user = username;
            } else if (!"session".equals(action)) {
                service.execute(action, user, req::getParameter);
            }
            Object data = user == null ? Map.of("signedIn", false)
                : service.snapshot(user, (String)session.getAttribute("role"));
            res.getWriter().print(json.toJson(data));
        } catch (IllegalArgumentException e) {
            fail(res, 400, e.getMessage());
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23"))
                fail(res, 409, "Duplicate or missing record. Refresh and check your details.");
            else {
                log("Database operation failed", e);
                fail(res, 500, "Database error. Refresh to check the result before retrying.");
            }
        }
    }

    private void fail(HttpServletResponse res, int status, String error) throws IOException {
        res.setStatus(status);
        res.getWriter().print(json.toJson(Map.of("error", error)));
    }
}
