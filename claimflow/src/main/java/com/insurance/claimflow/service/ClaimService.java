package com.insurance.claimflow.service;
import com.insurance.claimflow.dto.*;
import com.insurance.claimflow.model.*;
import com.insurance.claimflow.repository.ClaimRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@Service
public class ClaimService {
 private final ClaimRepository repository;
 public ClaimService(ClaimRepository repository){this.repository=repository;}
 public Claim create(CreateClaimRequest r){
  String number="CLM-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
  return repository.save(new Claim(number,r.policyNumber(),r.claimantName(),r.incidentDate(),r.incidentDescription(),r.claimAmount()));
 }
 public List<Claim> findAll(ClaimStatus status){return status==null?repository.findAll():repository.findByStatus(status);}
 public Claim find(Long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Claim not found: "+id));}
 public Claim updateStatus(Long id,ClaimStatus next){
  Claim c=find(id); ClaimStatus current=c.getStatus();
  boolean valid=switch(current){case SUBMITTED->next==ClaimStatus.UNDER_REVIEW||next==ClaimStatus.REJECTED;case UNDER_REVIEW->next==ClaimStatus.APPROVED||next==ClaimStatus.REJECTED;case APPROVED->next==ClaimStatus.PAID;default->false;};
  if(!valid) throw new ResponseStatusException(HttpStatus.CONFLICT,"Invalid claim status transition: "+current+" -> "+next);
  c.setStatus(next); return repository.save(c);
 }
}