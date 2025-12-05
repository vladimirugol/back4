package se.ifmo.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PointResponse {
    private long pid;
    private BigDecimal x;
    private BigDecimal y;
    private BigDecimal r;
    private boolean isHit;
    private LocalDateTime currentTime;
    private long executionTime;
}
