package com.insurance.policycore.dto;
import com.insurance.policycore.model.PolicyType; import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate;
public record CreatePolicyRequest(@NotBlank String policyNumber,@NotBlank String holderName,@NotBlank @Email String holderEmail,@NotNull PolicyType policyType,@NotNull @DecimalMin("0.01") BigDecimal premiumAmount,@NotNull @FutureOrPresent LocalDate effectiveDate,@NotNull LocalDate expirationDate) {
 @AssertTrue(message="Expiration date must be after effective date") public boolean isDateRangeValid(){return effectiveDate==null||expirationDate==null||expirationDate.isAfter(effectiveDate);}
}