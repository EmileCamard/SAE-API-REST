package controleurs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import dao.WasteTypeDAO;
import dto.WasteType;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

@WebServlet("/waste-types/*")
public class WasteTypeController extends HttpServlet {

    private String serialize(Object obj, HttpServletRequest req, HttpServletResponse resp) throws IOException {

        String accept = req.getHeader("Accept");

        if (accept != null && accept.toLowerCase().contains("xml")) {
            resp.setContentType("application/xml");
            XmlMapper mapper = new XmlMapper();
            return mapper.writeValueAsString(obj);
        }

        resp.setContentType("application/json");
        ObjectMapper mapper = new ObjectMapper();
        return mapper.writeValueAsString(obj);
    }


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        WasteTypeDAO dao = new WasteTypeDAO();
        PrintWriter pw = resp.getWriter();

        String path = req.getPathInfo();

        if (path == null || path.equals("/")) {

            ArrayList<WasteType> list = dao.findAll();
            pw.println(serialize(list, req, resp));
            return;
        }

        try {

            int id = Integer.parseInt(path.split("/")[1]);
            WasteType wt = dao.findById(id);

            if (wt == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            pw.println(serialize(wt, req, resp));

        } catch (Exception e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        WasteTypeDAO dao = new WasteTypeDAO();
        ObjectMapper mapper = new ObjectMapper();

        try {

            WasteType wt = mapper.readValue(req.getReader(), WasteType.class);
            if(wt.getNom().equals("")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            dao.create(wt);

            resp.setStatus(HttpServletResponse.SC_CREATED);

        } catch (Exception e) {

            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Paramètres invalides : nom, pointsPerKilo");

        }
    }


    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        WasteTypeDAO dao = new WasteTypeDAO();
        ObjectMapper mapper = new ObjectMapper();

        String path = req.getPathInfo();

        if (path == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {

            int id = Integer.parseInt(path.split("/")[1]);

            WasteType wt = mapper.readValue(req.getReader(), WasteType.class);
            wt.setId(id);

            int rows = dao.update(wt);

            if (rows == 0) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            resp.setStatus(HttpServletResponse.SC_OK);

        } catch (Exception e) {

            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }


    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        WasteTypeDAO dao = new WasteTypeDAO();

        String path = req.getPathInfo();

        if (path == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {

            int id = Integer.parseInt(path.split("/")[1]);

            int rows = dao.delete(id);

            if (rows == 0) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            resp.setStatus(HttpServletResponse.SC_OK);

        } catch (Exception e) {

            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

}