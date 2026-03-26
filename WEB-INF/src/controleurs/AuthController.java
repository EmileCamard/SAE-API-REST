package controleurs;

import dao.UserDAO;
import dto.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/auth/token")
public class AuthController extends BaseController {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String login = req.getParameter("login");
        String pass = req.getParameter("password");

        if (login == null || pass == null) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Missing login or password parameters");
            return;
        }

        User user = userDAO.findByCredentials(login, pass);
        if (user == null) {
            sendError(req, resp, HttpServletResponse.SC_UNAUTHORIZED, "Invalid credentials");
            return;
        }

        String rawToken = user.getId() + ":" + user.getLogin() + ":" + user.getRole();
        String token = Base64.getEncoder().encodeToString(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        Map<String, String> result = new HashMap<>();
        result.put("token", token);
        result.put("role", user.getRole());

        sendResponse(req, resp, result, HttpServletResponse.SC_OK);
    }
}
