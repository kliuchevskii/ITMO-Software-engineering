package lab4;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PointController {
    private final PointHistory history;
    public PointController(PointHistory history) { this.history = history; }

    @GetMapping("/")
    public String statistics(Model model) {
        var stats = history.stats();
        model.addAttribute("stats", stats);
        model.addAttribute("cleared", stats.cleared() == null ? "Ещё не проводилась" :
                stats.cleared().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss 'МСК'")));
        return "stats";
    }

    @PostMapping("/clear")
    public String clear() {
        history.clear();
        return "redirect:/";
    }

    @GetMapping("/points")
    public String points(Model model) {
        model.addAttribute("xs", java.util.List.of("-2","-1.5","-1","-0.5","0","0.5","1","1.5","2"));
        model.addAttribute("radii", java.util.List.of(1,2,3,4,5));
        model.addAttribute("ticks", java.util.List.of(-2,-1,1,2));
        model.addAttribute("rows", history.rows());
        return "points";
    }

    private BigDecimal decimal(String raw) {
        if (!raw.matches("[+-]?(?:[0-9]+(?:[.,][0-9]+)?|[.,][0-9]+)")) throw invalid();
        return new BigDecimal(raw.replace(',', '.'));
    }

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Недопустимые параметры точки");
    }

    @PostMapping("/points")
    public String check(@RequestParam("x") String rawX, @RequestParam("y") String rawY,
                        @RequestParam("r") int radius,
                        @RequestParam(value="source", defaultValue="form") String source) {
        if (radius < 1 || radius > 5) throw invalid();
        var x = decimal(rawX);
        var y = decimal(rawY);
        if ("plot".equals(source)) {
            var limit = BigDecimal.valueOf(radius).multiply(new BigDecimal("1.5"));
            if (x.abs().compareTo(limit) > 0 || y.abs().compareTo(limit) > 0) throw invalid();
        } else if (!"form".equals(source) || x.abs().compareTo(BigDecimal.valueOf(2)) > 0
                || x.multiply(BigDecimal.valueOf(2)).stripTrailingZeros().scale() > 0
                || y.abs().compareTo(BigDecimal.valueOf(5)) >= 0) throw invalid();
        history.add(new PointHistory.Point(x.toPlainString(), y.toPlainString(), radius, Area.contains(x,y,radius)));
        return "redirect:/points";
    }
}
