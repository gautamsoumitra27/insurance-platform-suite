package com.insurance.policycore.dto;
import com.insurance.policycore.model.PolicyStatus; import jakarta.validation.constraints.NotNull;
public record UpdatePolicyStatusRequest(@NotNull PolicyStatus status) {}