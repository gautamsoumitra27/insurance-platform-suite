package com.insurance.claimflow.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity @Table(name="claims", uniqueConstraints=@UniqueConstraint(columnNames="claim_number"))
public class Claim {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="claim_number",nullable=false,unique=true) private String claimNumber;
 @Column(nullable=false) private String policyNumber;
 @Column(nullable=false) private String claimantName;
 @Column(nullable=false) private LocalDate incidentDate;
 @Column(nullable=false,length=2000) private String incidentDescription;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal claimAmount;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private ClaimStatus status=ClaimStatus.SUBMITTED;
 @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 protected Claim() {}
 public Claim(String claimNumber,String policyNumber,String claimantName,LocalDate incidentDate,String incidentDescription,BigDecimal claimAmount) {
  this.claimNumber=claimNumber; this.policyNumber=policyNumber; this.claimantName=claimantName; this.incidentDate=incidentDate; this.incidentDescription=incidentDescription; this.claimAmount=claimAmount;
 }
 public Long getId(){return id;} public String getClaimNumber(){return claimNumber;} public String getPolicyNumber(){return policyNumber;}
 public String getClaimantName(){return claimantName;} public LocalDate getIncidentDate(){return incidentDate;}
 public String getIncidentDescription(){return incidentDescription;} public BigDecimal getClaimAmount(){return claimAmount;}
 public ClaimStatus getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;}
 public void setStatus(ClaimStatus status){this.status=status;}
}