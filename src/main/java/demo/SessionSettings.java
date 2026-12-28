package demo;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class SessionSettings implements ServletContextListener {
    @Override public void contextInitialized(ServletContextEvent event) {
        // Set this on HTTPS hosts that terminate TLS before forwarding to Tomcat.
        if (Boolean.parseBoolean(System.getenv("PUBLIC_HTTPS"))) {
            event.getServletContext().getSessionCookieConfig().setSecure(true);
        }
    }
}
