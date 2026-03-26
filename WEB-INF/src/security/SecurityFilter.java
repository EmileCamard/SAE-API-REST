package security;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

@WebFilter("/*")
public class SecurityFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());
        String method = req.getMethod();

        if (method.equalsIgnoreCase("GET") && !path.startsWith("/points/overloaded") && !path.startsWith("/auth/token")) {
            chain.doFilter(request, response);
            return;
        }

        if (path.startsWith("/auth/token")) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = req.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.setContentType("application/json");
            resp.getWriter().println("{\"error\": \"Token required\"}");
            return;
        }

        String token = authHeader.substring(7).trim();
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(token);
            String decoded = new String(decodedBytes, StandardCharsets.UTF_8);
            String[] parts = decoded.split(":");
            
            if (parts.length != 3) {
                throw new Exception("Invalid format: expected 3 parts (id:login:role), got " + parts.length);
            }

            String role = parts[2];
            req.setAttribute("userRole", role);
            req.setAttribute("userId", Integer.parseInt(parts[0]));

            if (method.equalsIgnoreCase("DELETE") || path.startsWith("/points/overloaded")) {
                if (!"ADMIN".equalsIgnoreCase(role)) {
                    resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    resp.setContentType("application/json");
                    resp.getWriter().println("{\"error\": \"Admin role required\"}");
                    return;
                }
            }

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.setContentType("application/json");
            resp.getWriter().println("{\"error\": \"Invalid token\", \"details\": \"" + e.getMessage().replace("\"", "\\\"") + "\"}");
            return;
        }
        
        chain.doFilter(request, response);
    }
}
