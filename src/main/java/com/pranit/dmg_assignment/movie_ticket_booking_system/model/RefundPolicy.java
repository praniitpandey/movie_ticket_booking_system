package com.pranit.dmg_assignment.movie_ticket_booking_system.model;

import com.pranit.dmg_assignment.movie_ticket_booking_system.model.enums.RefundPolicyType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundPolicy {

    private Long id;
    private String name;
    private RefundPolicyType policyType;
    private Integer minMinutesBeforeShow;
    private Integer maxMinutesBeforeShow;
    private BigDecimal refundPercentage;
    private BigDecimal flatCancellationFee;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
