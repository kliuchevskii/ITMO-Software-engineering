package lab;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;

public class ControllerServlet extends HttpServlet {
    public void init() {
        getServletContext().setAttribute("history", Collections.synchronizedList(new ArrayList<String[]>()));
    }
    private boolean hasPointParameters(HttpServletRequest req) {
        return req.getParameter("x") != null || req.getParameter("y") != null || req.getParameter("r") != null;
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (hasPointParameters(req)) {
            res.setHeader("Allow", "POST");
            res.sendError(405);
            return;
        }
        showForm(req, res);
    }
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!hasPointParameters(req) && "clear".equals(req.getParameter("action"))) {
            List<?> history = (List<?>) getServletContext().getAttribute("history");
            history.clear();
            res.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }
        if (!hasPointParameters(req)) { showForm(req, res); return; }
        getServletContext().getNamedDispatcher("AreaCheckServlet").forward(req, res);
    }
    @SuppressWarnings("unchecked")
    private void showForm(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        List<String[]> history = (List<String[]>) getServletContext().getAttribute("history");
        synchronized (history) { req.setAttribute("rows", new ArrayList<>(history)); }
        req.getRequestDispatcher("/WEB-INF/form.jsp").forward(req, res);
    }
}