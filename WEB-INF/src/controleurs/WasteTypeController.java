package controleurs;

import dao.WasteTypeDAO;
import dto.WasteType;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/waste-types/*")
public class WasteTypeController extends BaseController {

    private final WasteTypeDAO dao = new WasteTypeDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {
            List<WasteType> list = dao.findAll();
            sendResponse(req, resp, list, HttpServletResponse.SC_OK);
            return;
        }

        try {
            int id = Integer.parseInt(path.substring(1));
            WasteType wt = dao.findById(id);
            if (wt == null) {
                sendError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Waste type not found");
                return;
            }
            sendResponse(req, resp, wt, HttpServletResponse.SC_OK);
        } catch (NumberFormatException e) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            WasteType wt = jsonMapper.readValue(req.getReader(), WasteType.class);
            int id = dao.create(wt);
            wt.setId(id);
            resp.setHeader("Location", req.getRequestURL().append("/").append(id).toString());
            sendResponse(req, resp, wt, HttpServletResponse.SC_CREATED);
        } catch (Exception e) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid input");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path = req.getPathInfo();
            if (path == null || path.substring(1).isEmpty()) {
                sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Missing ID");
                return;
            }
            int id = Integer.parseInt(path.substring(1));
            WasteType wt = jsonMapper.readValue(req.getReader(), WasteType.class);
            wt.setId(id);

            int rows = dao.update(wt);
            if (rows == 0) {
                sendError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Waste type not found");
            } else {
                sendResponse(req, resp, wt, HttpServletResponse.SC_OK);
            }
        } catch (Exception e) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid input");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path = req.getPathInfo();
            if (path == null || path.substring(1).isEmpty()) {
                sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Missing ID");
                return;
            }
            int id = Integer.parseInt(path.substring(1));
            dao.delete(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                sendError(req, resp, HttpServletResponse.SC_CONFLICT, "Waste type is in use by a deposit.");
            } else {
                sendError(req, resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
            }
        } catch (Exception e) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }
}
