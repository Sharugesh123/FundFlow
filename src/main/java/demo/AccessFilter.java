package demo;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

@WebFilter("/api")
public class AccessFilter implements Filter {
    private final AttemptLimit attempts = new AttemptLimit();

    private void reject(HttpServletResponse res, int status, String message) throws IOException {
        res.setStatus(status);
        res.getWriter().print("{\"error\":\"" + message + "\"}");
    }

    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var req = (HttpServletRequest) request;
        var res = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        res.setContentType("application/json;charset=UTF-8");
        if (!"POST".equals(req.getMethod()) || req.getQueryString() != null
                || req.getContentLengthLong() > 8192
                || !Objects.toString(req.getContentType(),"").split(";")[0]
                    .equalsIgnoreCase("application/x-www-form-urlencoded")) {
            reject(res, 400, "Invalid request.");
            return;
        }
        var session = req.getSession(false);
        if (session == null) {
            reject(res, 401, "Session expired. Reload and sign in.");
            return;
        }
        // Keep authorization and the operation on the same session identity.
        synchronized (session) {
            Object expected = session.getAttribute("csrf");
            if (expected == null || !expected.equals(req.getHeader("X-CSRF-Token"))
                    || "cross-site".equals(req.getHeader("Sec-Fetch-Site"))) {
                reject(res, 403, "Session changed. Please reload.");
                return;
            }
            String action = Objects.toString(req.getParameter("action"), "");
            if (Set.of("login", "register").contains(action)) {
                String name = Objects.toString(req.getParameter("username"),"").strip().toLowerCase(Locale.ROOT);
                long now = System.currentTimeMillis();
                if (!attempts.allow("ip/"+req.getRemoteAddr(), 20, now) || name.length()>24 ||
                        !attempts.allow(action+"/"+name, 6, now)) {
                    res.setHeader("Retry-After", "60");
                    reject(res, 429, "Too many attempts. Try again in one minute.");
                    return;
                }
            } else if (!Set.of("session","logout","visitor").contains(action)) {
                if (session.getAttribute("user") == null) {
                    reject(res, 401, "Sign in first.");
                    return;
                }
                if (!allowed((String)session.getAttribute("role"),action)) {
                    reject(res, 403, "You do not have permission for this action.");
                    return;
                }
            }
            chain.doFilter(req, res);
        }
    }

    static boolean allowed(String role, String action) {
        return "Customer".equals(role) && "transfer".equals(action);
    }
}
