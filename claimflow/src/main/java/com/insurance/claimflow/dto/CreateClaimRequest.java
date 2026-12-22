package com.insurance.claimflow.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
public record CreateClaimRequest(@NotBlank String policyNumber,@NotBlank String claimantName,@NotNull @PastOrPresent LocalDate incidentDate,@NotBlank @Size(max=2000) String incidentDescription,@NotNull @DecimalMin("0.01") BigDecimal claimAmount) {}