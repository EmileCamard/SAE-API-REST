package controleurs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import dao.UserDAO;
import dto.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/users/*")
public class UserController extends HttpServlet {

    private String serialize(Object obj, HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String accept = req.getHeader("Accept");
        if (accept != null && accept.toLowerCase().contains("xml")) {
            resp.setContentType("application/xml");
            return new XmlMapper().writeValueAsString(obj);
        }
        resp.setContentType("application/json");
        return new ObjectMapper().writeValueAsString(obj);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UserDAO dao = new UserDAO();
        PrintWriter pw = resp.getWriter();
        String path = req.getPathInfo();

        if (path != null && path.equals("/leaderboard")) {
            List<User> topUsers = dao.leaderboard();
            pw.println(serialize(topUsers, req, resp));
        } else {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }
}