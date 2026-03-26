package controleurs;

import dao.CollectionPointDAO;
import dao.DepositDAO;
import dto.CollectionPoint;
import dto.PointStatus;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/points/*")
public class CollectionPointController extends BaseController {

    private final CollectionPointDAO dao = new CollectionPointDAO();
    private final DepositDAO depositDAO = new DepositDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();

        if (path != null && path.equals("/overloaded")) {
            List<CollectionPoint> list = dao.findOverloaded();
            sendResponse(req, resp, list, HttpServletResponse.SC_OK);
            return;
        }

        if (path == null || path.equals("/")) {
            List<CollectionPoint> list = dao.findAll();
            sendResponse(req, resp, list, HttpServletResponse.SC_OK);
            return;
        }

        String[] parts = path.split("/");
        try {
            int id = Integer.parseInt(parts[1]);

            if (parts.length == 3 && "status".equals(parts[2])) {
                CollectionPoint cp = dao.findById(id);
                if (cp == null) {
                    sendError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Point not found");
                    return;
                }
                double currentWeight = depositDAO.getUncollectedWeightForPoint(id);
                double fillRatio = (cp.getCapaciteMax() > 0) ? (currentWeight / cp.getCapaciteMax()) * 100 : 0;
                PointStatus status = new PointStatus(cp.getId(), cp.getAdresse(), fillRatio, fillRatio >= 100);
                sendResponse(req, resp, status, HttpServletResponse.SC_OK);
                return;
            }

            CollectionPoint cp = dao.findById(id);
            if (cp == null) {
                sendError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Point not found");
                return;
            }
            sendResponse(req, resp, cp, HttpServletResponse.SC_OK);

        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid path format");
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
            CollectionPoint cp = jsonMapper.readValue(req.getReader(), CollectionPoint.class);
            cp.setId(id);

            int rows = dao.update(cp);
            if (rows == 0) {
                sendError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Point not found");
            } else {
                sendResponse(req, resp, cp, HttpServletResponse.SC_OK);
            }
        } catch (Exception e) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid input");
        }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        doPut(req, resp);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (path == null) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Missing ID");
            return;
        }

        String[] parts = path.split("/");
        if (parts.length == 3 && "clear".equals(parts[2])) {
            try {
                int id = Integer.parseInt(parts[1]);
                dao.clearDeposits(id);
                resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
            } catch (NumberFormatException e) {
                sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID");
            }
            return;
        }

        sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid action");
    }
}
