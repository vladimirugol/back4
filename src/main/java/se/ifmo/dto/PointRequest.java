package se.ifmo.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class PointRequest {
    @NotNull
    @DecimalMin("-2")@DecimalMax("2")
    private BigDecimal x;

    @NotNull
    @DecimalMin("-3")@DecimalMax("5")
    private BigDecimal y;

    @NotNull @Positive
    private BigDecimal r;
}
