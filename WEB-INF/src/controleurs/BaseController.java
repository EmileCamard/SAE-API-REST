package controleurs;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import java.text.SimpleDateFormat;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public abstract class BaseController extends HttpServlet {

    protected final ObjectMapper jsonMapper = new ObjectMapper()
            .setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss"))
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    protected final XmlMapper xmlMapper = (XmlMapper) new XmlMapper()
            .setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss"))
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    protected void sendResponse(HttpServletRequest req, HttpServletResponse resp, Object data, int status) throws IOException {
        resp.setStatus(status);
        String accept = req.getHeader("Accept");
        String content;

        if (accept != null && accept.toLowerCase().contains("xml")) {
            resp.setContentType("application/xml");
            content = xmlMapper.writeValueAsString(data);
        } else {
            resp.setContentType("application/json");
            content = jsonMapper.writeValueAsString(data);
        }
        resp.getWriter().println(content);
    }

    protected void sendError(HttpServletRequest req, HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        ErrorResponse error = new ErrorResponse(status, message);
        String accept = req.getHeader("Accept");
        String content;

        if (accept != null && accept.toLowerCase().contains("xml")) {
            resp.setContentType("application/xml");
            content = xmlMapper.writeValueAsString(error);
        } else {
            resp.setContentType("application/json");
            content = jsonMapper.writeValueAsString(error);
        }
        resp.getWriter().println(content);
    }

    public static class ErrorResponse {
        public int status;
        public String message;
        public long timestamp;

        public ErrorResponse(int status, String message) {
            this.status = status;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }
    }
}
