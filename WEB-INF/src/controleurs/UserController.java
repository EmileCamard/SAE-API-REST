package controleurs;

import dao.UserDAO;
import dto.User;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/users/*")
public class UserController extends BaseController {

    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();

        if (path != null && path.equals("/leaderboard")) {
            List<User> topUsers = dao.leaderboard();
            sendResponse(req, resp, topUsers, HttpServletResponse.SC_OK);
            return;
        }

        sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid users path");
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            User u = jsonMapper.readValue(req.getReader(), User.class);
            sendResponse(req, resp, u, HttpServletResponse.SC_OK);
        } catch (Exception e) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid user data");
        }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        doPut(req, resp);
    }
}
