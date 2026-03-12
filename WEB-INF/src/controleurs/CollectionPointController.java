package controleurs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import dao.CollectionPointDAO;
import dto.CollectionPoint;
import dto.WasteType;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/points/*")
public class CollectionPointController extends HttpServlet {

    private String serialize(HttpServletRequest req, HttpServletResponse resp, Object... objects) throws IOException {

        String accept = req.getHeader("Accept");

        if (accept != null && accept.toLowerCase().contains("xml")) {
            resp.setContentType("application/xml");
            XmlMapper mapper = new XmlMapper();
            return mapper.writeValueAsString(objects);
        }

        resp.setContentType("application/json");
        ObjectMapper mapper = new ObjectMapper();
        return mapper.writeValueAsString(objects);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        CollectionPointDAO dao = new CollectionPointDAO();
        PrintWriter pw = resp.getWriter();

        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {

            ArrayList<CollectionPoint> list = dao.findAll();
            pw.println(serialize(req, resp, list));
            return;
        }

        try {

            int id = Integer.parseInt(path.split("/")[1]);

            HashMap<CollectionPoint, ArrayList<WasteType>> result = dao.findById(id);
            Map.Entry<CollectionPoint, ArrayList<WasteType>> entry = result.entrySet().iterator().next();

            CollectionPoint cp = entry.getKey();
            ArrayList<WasteType> wasteTypes = entry.getValue();

            if (cp == null) {
                resp.sendError(404);
                return;
            }

            pw.println(serialize(req, resp, cp, wasteTypes));

        } catch (Exception e) {
            resp.sendError(400);
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        CollectionPointDAO dao = new CollectionPointDAO();

        try {
            ObjectMapper mapper = new ObjectMapper();
            CollectionPoint cp = mapper.readValue(req.getReader(), CollectionPoint.class);
            if (cp == null || cp.getId() == 0) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            int rows = dao.update(cp);
            if (rows == 0) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            resp.setStatus(HttpServletResponse.SC_CREATED);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        doPut(req, resp);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        CollectionPointDAO dao = new CollectionPointDAO();

        String path = req.getPathInfo();

        if (path != null && path.contains("clear")) {

            int id = Integer.parseInt(path.split("/")[1]);

            dao.clearDeposits(id);

            resp.setStatus(HttpServletResponse.SC_CREATED);

        } else {

            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);

        }
    }
}