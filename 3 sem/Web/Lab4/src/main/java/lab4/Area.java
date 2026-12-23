package lab4;

import java.math.BigDecimal;

public final class Area {
    private Area() {}

    public static boolean contains(BigDecimal x, BigDecimal y, int radius) {
        BigDecimal r = BigDecimal.valueOf(radius);
        BigDecimal half = r.divide(BigDecimal.valueOf(2));
        boolean square = x.signum() <= 0 && x.compareTo(r.negate()) >= 0
                && y.signum() >= 0 && y.compareTo(r) <= 0;
        boolean sector = x.signum() >= 0 && y.signum() >= 0
                && x.multiply(x).add(y.multiply(y)).compareTo(r.multiply(r)) <= 0;
        boolean triangle = x.signum() >= 0 && y.signum() <= 0
                && y.compareTo(x.subtract(half)) >= 0;
        return square || sector || triangle;
    }
}
