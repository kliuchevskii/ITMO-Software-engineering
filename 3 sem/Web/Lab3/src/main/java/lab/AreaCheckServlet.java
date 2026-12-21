package lab;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

public class AreaCheckServlet extends HttpServlet {
    
    private BigDecimal number(String input) {
        if (input == null || !input.matches("[+-]?(?:[0-9]+(?:[.,][0-9]+)?|[.,][0-9]+)"))
            throw new IllegalArgumentException();
        return new BigDecimal(input.replace(',', '.'));
    }

    private boolean isValidNumber(String s, int min, int max) {
        if (s == null || !s.matches("-?\\d+([.,]\\d+)?")) return false;
        BigDecimal v = new BigDecimal(s.replace(',', '.'));
        return v.compareTo(BigDecimal.valueOf(min)) > 0 && v.compareTo(BigDecimal.valueOf(max)) < 0;
    }

    @SuppressWarnings("unchecked")
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        List<String[]> batch = new ArrayList<>();
        try {
            boolean plot = "plot".equals(req.getParameter("source"));
            String yStr = req.getParameter("y");
            BigDecimal y = number(yStr);
            BigDecimal radius = number(req.getParameter("r"));
            
            if (radius.intValue() < 1 || radius.intValue() > 5 || radius.compareTo(new BigDecimal(radius.intValue())) != 0) 
                throw new IllegalArgumentException();
                
            int r = radius.intValue();
            String[] xs = req.getParameterValues("x");
            if (xs == null || xs.length > (plot ? 1 : 9) || (!plot && !isValidNumber(yStr, -5, 3)))
                throw new IllegalArgumentException();
            
            for (String raw : xs) {
                BigDecimal x = number(raw);
                if (plot ? (x.abs().compareTo(BigDecimal.valueOf(1.5*r)) > 0 || y.abs().compareTo(BigDecimal.valueOf(1.5*r)) > 0)
                         : (x.abs().compareTo(BigDecimal.valueOf(2)) > 0 || x.multiply(BigDecimal.valueOf(2)).remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) != 0)) 
                    throw new IllegalArgumentException();
                    
                batch.add(new String[]{
                    x.stripTrailingZeros().toPlainString(), 
                    y.stripTrailingZeros().toPlainString(), 
                    Integer.toString(r),
                    Area.contains(x, y, r) ? "Попадание" : "Промах"
                });
            }
        } catch (IllegalArgumentException ex) {
            res.sendError(400, "Недопустимые координаты или радиус");
            return;
        }
        List<String[]> history = (List<String[]>)getServletContext().getAttribute("history");
        history.addAll(batch);
        req.setAttribute("rows", batch);
        req.getRequestDispatcher("/WEB-INF/result.jsp").forward(req,res);
    }
}