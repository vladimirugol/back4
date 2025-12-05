package se.ifmo.validation;

import se.ifmo.dto.PointRequest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PointValidation {
    private static final BigDecimal Y_MIN = new BigDecimal("-3");
    private static final BigDecimal Y_MAX = new BigDecimal("5");
    private static final BigDecimal X_MIN = new BigDecimal("-2");
    private static final BigDecimal X_MAX = new BigDecimal("2");
    private static final List<BigDecimal> VALID_VALUES = Arrays.asList(
            new BigDecimal("-2"),new BigDecimal("-1.5"), new BigDecimal("-1"), new BigDecimal("-0.5"), new BigDecimal("0"), new BigDecimal("0.5"),
            new BigDecimal("1"), new BigDecimal("1.5"), new BigDecimal("2")
    );

    public static List<String> validate(PointRequest point) {
        List<String> errors = new ArrayList<>();
        BigDecimal x = point.getX();
        BigDecimal y = point.getY();
        BigDecimal r = point.getR();
        if (y.compareTo(Y_MIN) <= 0 || y.compareTo(Y_MAX) >= 0) {
            errors.add("Error: Y must be from -3 to 5 (exclusive).");
        }
        if (x.compareTo(X_MIN) <= 0 || x.compareTo(X_MAX) >= 0) {
            errors.add("Error: X must be from -2 to 2 (exclusive).");
        }
        if (!VALID_VALUES.contains(r)) {
            errors.add("Error: R-value is not valid. Please select one of the radioboxes.");
        }
        return errors;
    }
}
