package com.insurance.policycore.service;
import com.insurance.policycore.dto.*; import com.insurance.policycore.model.*; import com.insurance.policycore.repository.PolicyRepository; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.web.server.ResponseStatusException; import java.util.*;
@Service public class PolicyService {
 private final PolicyRepository repo; public PolicyService(PolicyRepository r){repo=r;}
 public Policy create(CreatePolicyRequest r){if(repo.existsByPolicyNumber(r.policyNumber()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Policy number already exists");return repo.save(new Policy(r.policyNumber(),r.holderName(),r.holderEmail(),r.policyType(),r.premiumAmount(),r.effectiveDate(),r.expirationDate()));}
 public List<Policy> list(PolicyStatus s){return s==null?repo.findAll():repo.findByStatus(s);}
 public Policy get(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Policy not found"));}
 public Policy update(Long id,PolicyStatus next){Policy p=get(id);boolean ok=switch(p.getStatus()){case PENDING->next==PolicyStatus.ACTIVE||next==PolicyStatus.CANCELLED;case ACTIVE->next==PolicyStatus.EXPIRED||next==PolicyStatus.CANCELLED;default->false;};if(!ok)throw new ResponseStatusException(HttpStatus.CONFLICT,"Invalid policy status transition");p.setStatus(next);return repo.save(p);}
}