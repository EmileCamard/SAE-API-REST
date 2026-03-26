package controleurs;

import dao.CollectionPointDAO;
import dao.DepositDAO;
import dto.CollectionPoint;
import dto.Deposit;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Date;
import java.util.List;

@WebServlet("/deposits/*")
public class DepositController extends BaseController {

    private final DepositDAO depositDAO = new DepositDAO();
    private final CollectionPointDAO pointDAO = new CollectionPointDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if (path == null || path.equals("/")) {
            List<Deposit> list = depositDAO.findAll();
            sendResponse(req, resp, list, HttpServletResponse.SC_OK);
            return;
        }

        try {
            int id = Integer.parseInt(path.substring(1));
            Deposit d = depositDAO.findById(id);
            if (d == null) {
                sendError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Deposit not found");
                return;
            }
            sendResponse(req, resp, d, HttpServletResponse.SC_OK);
        } catch (NumberFormatException e) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Deposit d = jsonMapper.readValue(req.getReader(), Deposit.class);
            
            if (d.getPoids() <= 0) {
                sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Weight must be positive");
                return;
            }

            CollectionPoint cp = pointDAO.findById(d.getPointId());
            if (cp == null) {
                sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Collection point not found");
                return;
            }

            double currentWeight = depositDAO.getUncollectedWeightForPoint(d.getPointId());
            if (currentWeight + d.getPoids() > cp.getCapaciteMax()) {
                sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Collection point saturated");
                return;
            }

            if (d.getDateDepot() == null) d.setDateDepot(new Date());
            
            Integer authUserId = (Integer) req.getAttribute("userId");
            if (authUserId != null) {
                d.setUserId(authUserId);
            }

            int id = depositDAO.create(d);
            d.setId(id);
            sendResponse(req, resp, d, HttpServletResponse.SC_CREATED);
        } catch (Exception e) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Error creating deposit: " + e.getMessage());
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
            Deposit d = jsonMapper.readValue(req.getReader(), Deposit.class);
            d.setId(id);

            int rows = depositDAO.update(d);
            if (rows == 0) {
                sendError(req, resp, HttpServletResponse.SC_NOT_FOUND, "Deposit not found");
            } else {
                sendResponse(req, resp, d, HttpServletResponse.SC_OK);
            }
        } catch (Exception e) {
            sendError(req, resp, HttpServletResponse.SC_BAD_REQUEST, "Error updating deposit");
        }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        doPut(req, resp);
    }
}
