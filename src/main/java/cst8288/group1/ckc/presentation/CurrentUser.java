package cst8288.group1.ckc.presentation;

import cst8288.group1.ckc.transferobjects.user.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * The one place that reads and writes the logged-in user in the HTTP session.
 *
 * @author Dmytro Dehtiarov
 */
public class CurrentUser {
    public static final String SESSION_KEY = "user";

    private CurrentUser() {}

    /**
     * Returns the logged-in user.
     *
     * @param request the HTTP request
     * @return the user, or {@code null} when nobody is logged in
     */
    public static User get(HttpServletRequest request) {
        // Passing false to prevent random visitor of creating empty session
        HttpSession session = request.getSession(false);
        return session == null ? null : (User) session.getAttribute(SESSION_KEY);
    }

    /**
     * Stores the user after a successful login.
     *
     * @param request the HTTP request
     * @param user    the user who logged in
     */
    public static void login(HttpServletRequest request, User user) {
        request.getSession(true);
        // changes session id after login so unfilled session won't be
        // filled and reused as valid one (session fixation)
        request.changeSessionId();
        request.getSession().setAttribute(SESSION_KEY, user);
    }

    /**
     * Ends the session.
     *
     * @param request the HTTP request
     */
    public static void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public static int id(HttpServletRequest request) {
        User user = get(request);
        if (user == null) {
            throw new IllegalStateException("No logged-in user on a protected route");
        }
        return user.getUserId();
    }
}
