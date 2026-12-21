package lab;

import java.math.BigDecimal;

public final class Area {
    private Area() {}

    public static boolean contains(double x, double y, int r) {
        return Double.isFinite(x) && Double.isFinite(y)
                && contains(BigDecimal.valueOf(x), BigDecimal.valueOf(y), r);
    }

    public static boolean contains(BigDecimal x, BigDecimal y, int r) {
        BigDecimal half = BigDecimal.valueOf(r / 2.0);
        BigDecimal rDec = BigDecimal.valueOf(r);

        boolean rectangle = x.compareTo(half.negate()) >= 0 && x.compareTo(BigDecimal.ZERO) <= 0
                && y.compareTo(rDec.negate()) >= 0 && y.compareTo(BigDecimal.ZERO) <= 0;
                
        boolean triangle = x.compareTo(half.negate()) >= 0 && x.compareTo(BigDecimal.ZERO) <= 0
                && y.compareTo(BigDecimal.ZERO) >= 0 && y.compareTo(x.add(half)) <= 0;
                
        boolean sector = x.compareTo(BigDecimal.ZERO) >= 0 && y.compareTo(BigDecimal.ZERO) >= 0
                && x.multiply(x).add(y.multiply(y)).compareTo(half.multiply(half)) <= 0;
                
        return rectangle || triangle || sector;
    }
}
