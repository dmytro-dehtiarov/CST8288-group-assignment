package cst8288.group1.ckc.presentation.user;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.presentation.AppServices;
import cst8288.group1.ckc.presentation.CurrentUser;
import cst8288.group1.ckc.presentation.FormParams;
import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.user.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Optional;

/**
 * Handles login, logout, and registration requests.
 *
 * @author Dmytro Dehtiarov
 */
public final class UserActions {

    private UserActions() { }

    /**
     * Displays the login page.
     *
     * @param request  the incoming HTTP request
     * @param response the HTTP response
     * @return the login page view
     */
    public static String loginPage(HttpServletRequest request, HttpServletResponse response) {
        request.setAttribute("title", "Log in");
        return "user/login";
    }

    /**
     * Logs in a development user selected by the {@code user} request parameter.
     *
     * @param request  the request containing the user ID
     * @param response the HTTP response
     * @return a redirect to the application root, or the login page if the user ID is invalid
     * @throws DaoException if looking up the user fails
     */
    public static String devLogin(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        try {
            int userId = FormParams.requireInt(request.getParameter("user"), "User");
            User user = AppServices.USERS.findById(userId)
                    .orElseThrow(() -> new ValidationException("No user with id " + userId));
            CurrentUser.login(request, user);
            return "redirect:/app/";

        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return loginPage(request, response);
        }
    }

    /**
     * Logs out the current user and redirects to the login page.
     *
     * @param request  the incoming HTTP request
     * @param response the HTTP response
     * @return a redirect to the login page
     */
    public static String logout(HttpServletRequest request, HttpServletResponse response) {
        CurrentUser.logout(request);
        return "redirect:/app/login";
    }

    /**
     * Shows the registration form
     *
     * @param request  the incoming HTTP request
     * @param response the HTTP response
     * @return the registration form view
     */
    public static String registerPage(HttpServletRequest request, HttpServletResponse response) {
        request.setAttribute("title", "Register");
        return "user/register";
    }

    /**
     * Log in with email and password
     *
     * @param request  the incoming HTTP request
     * @param response the HTTP response
     * @return a redirect home, or the login page with an error
     * @throws DaoException if looking up the user fails
     */
    public static String login(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        Optional<User> user = AppServices.USERS.authenticate(
                request.getParameter("email"),
                request.getParameter("password")
        );
        if (user.isEmpty()) {
            request.setAttribute("error", "Invalid email or password");
            return loginPage(request, response);
        }
        CurrentUser.login(request, user.get());
        return "redirect:/app/";
    }

    /**
     * Creates a member account and logs it in
     *
     * @param request  the incoming HTTP request
     * @param response the HTTP response
     * @return a redirect home, or the registration form with an error
     * @throws DaoException if registering the user fails
     */
    public static String register(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        try {
            Role role = FormParams.requireEnum(request.getParameter("role"), Role.class, "Role");
            User user = AppServices.USERS.register(
                    request.getParameter("name"),
                    request.getParameter("email"),
                    request.getParameter("password"),
                    role
            );
            CurrentUser.login(request, user);
            return "redirect:/app/";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return registerPage(request, response);
        }
    }
}
