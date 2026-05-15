package com.hospital.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for payment information.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDTO {

    private Long id;
    private Long appointmentId;
    private String doctorName;
    private String patientName;
    private Double amount;
    private String paymentMethod;
    private String status;
    private String transactionId;
    private String transactionDate;
}
