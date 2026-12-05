package cst8288.group1.ckc.presentation;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

/**
 * Restricts application routes to authenticated users, allowing public login and registration pages.
 *
 * @author Dmytro Dehtiarov
 */
public class LoginFilter extends HttpFilter {
    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/",
            "/login",
            "/register",
            "/dev-login"
    );

    /**
     * Continues the request for public paths or authenticated users; otherwise redirects to login.
     *
     * @param request the incoming HTTP request
     * @param response the HTTP response
     * @param chain the remaining filters and request handler
     * @throws IOException if redirecting or writing the response fails
     * @throws ServletException if processing the filter chain fails
     */
    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String path = request.getPathInfo() == null ? "/" : request.getPathInfo();
        if (PUBLIC_PATHS.contains(path) || CurrentUser.get(request) != null) {
            chain.doFilter(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/app/login");
    }
}
