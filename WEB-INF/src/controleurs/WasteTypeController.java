package controleurs;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import dao.WasteTypeDAO;
import dto.WasteType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/waste-types/*")
public class WasteTypeController extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        PrintWriter pw = resp.getWriter();
        WasteTypeDAO dao = new WasteTypeDAO();
        
        String path = req.getPathInfo();
        String res;
        if(path == null) {
            res = getAllTypes(req, resp, dao);
        } else {
            res = getById(req, resp, dao, path);
        }

        if(res == null) resp.sendError(404, "Element non trouvé");
        pw.println(res);
    }

    private String getById(HttpServletRequest req, HttpServletResponse resp, WasteTypeDAO dao, String path) throws JsonProcessingException {
        String res = "";
        String arg = path.split("/")[1];
        int id = Integer.parseInt(arg);
        WasteType wasteType = dao.findById(id);
        if(wasteType == null) return null;
        if(req.getHeader("Accept").toLowerCase().contains("xml")) {
            resp.setContentType("application/xml");
            XmlMapper mapper = new XmlMapper();
            res = mapper.writeValueAsString(wasteType);
        } else {
            resp.setContentType("application/json");
            ObjectMapper mapper = new ObjectMapper();
            res = mapper.writeValueAsString(wasteType);
        }
        return res;
    }

    private String getAllTypes(HttpServletRequest req, HttpServletResponse resp, WasteTypeDAO dao) throws JsonProcessingException {
        ArrayList<WasteType> wasteTypes = dao.findAll();
        String res = "";
        if(req.getHeader("Accept").toLowerCase().contains("xml")) {
            resp.setContentType("application/xml");
            XmlMapper mapper = new XmlMapper();
            res = mapper.writeValueAsString(wasteTypes);
        } else {
            resp.setContentType("application/json");
            ObjectMapper mapper = new ObjectMapper();
            res = mapper.writeValueAsString(wasteTypes);
        }
        return res;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        WasteTypeDAO dao = new WasteTypeDAO();
        
        ObjectMapper mapper = new ObjectMapper();
        try {
            WasteType wt = mapper.readValue(req.getReader(), WasteType.class);
            dao.create(wt);
        } catch (Exception e) {
            resp.sendError(404, "Mauvais paramètres, 'nom' et 'pointsPerKilo'.");
            e.printStackTrace();
            return;
        }
        resp.setStatus(200);
    }
}
