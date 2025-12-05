package se.ifmo.validation;

import se.ifmo.dto.PointRequest;

import java.math.BigDecimal;

public class HitChecker {
    public static boolean checkHit(PointRequest pointData) {
        if (pointData == null) {
            return false;
        }
        return checkHit(pointData.getX(), pointData.getY(), pointData.getR());
    }

    public static boolean checkHit(BigDecimal x, BigDecimal y, BigDecimal r) {
        if (r.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        return hitCircle(x, y, r) || hitRectangle(x, y, r) || hitTriangle(x, y, r);
    }

    private static boolean hitCircle(BigDecimal x, BigDecimal y, BigDecimal r) {
        return x.compareTo(BigDecimal.ZERO) >= 0 && y.compareTo(BigDecimal.ZERO) >= 0 &&
                x.pow(2).add(y.pow(2)).compareTo(r.pow(2)) <= 0;
    }

    private static boolean hitRectangle(BigDecimal x, BigDecimal y, BigDecimal r) {
        return x.compareTo(BigDecimal.ZERO) <= 0 && y.compareTo(BigDecimal.ZERO) <= 0 &&
                x.compareTo(r.negate()) >= 0 && y.compareTo(r.negate()) >= 0;
    }

    private static boolean hitTriangle(BigDecimal x, BigDecimal y, BigDecimal r) {
        if (x.compareTo(BigDecimal.ZERO) < 0 || y.compareTo(BigDecimal.ZERO) > 0) {
            return false;
        }
        BigDecimal twoXMinusR = x.multiply(new BigDecimal("2")).subtract(r);
        return y.compareTo(twoXMinusR) >= 0;
    }
}
