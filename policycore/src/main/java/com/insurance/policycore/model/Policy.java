package com.insurance.policycore.model;
import jakarta.persistence.*; import java.math.BigDecimal; import java.time.*;
@Entity @Table(name="policies")
public class Policy {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true) private String policyNumber;
 @Column(nullable=false) private String holderName,holderEmail;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private PolicyType policyType;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal premiumAmount;
 @Column(nullable=false) private LocalDate effectiveDate,expirationDate;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private PolicyStatus status=PolicyStatus.ACTIVE;
 @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 protected Policy(){}
 public Policy(String n,String h,String e,PolicyType t,BigDecimal p,LocalDate s,LocalDate x){policyNumber=n;holderName=h;holderEmail=e;policyType=t;premiumAmount=p;effectiveDate=s;expirationDate=x;}
 public Long getId(){return id;} public String getPolicyNumber(){return policyNumber;} public String getHolderName(){return holderName;} public String getHolderEmail(){return holderEmail;} public PolicyType getPolicyType(){return policyType;} public BigDecimal getPremiumAmount(){return premiumAmount;} public LocalDate getEffectiveDate(){return effectiveDate;} public LocalDate getExpirationDate(){return expirationDate;} public PolicyStatus getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;} public void setStatus(PolicyStatus s){status=s;}
}