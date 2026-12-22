package com.insurance.claimflow.dto;
import com.insurance.claimflow.model.ClaimStatus;
import jakarta.validation.constraints.NotNull;
public record UpdateClaimStatusRequest(@NotNull ClaimStatus status) {}