package com.insurance.claimflow.controller;
import com.insurance.claimflow.dto.*;
import com.insurance.claimflow.model.*;
import com.insurance.claimflow.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/claims")
public class ClaimController {
 private final ClaimService service;
 public ClaimController(ClaimService service){this.service=service;}
 @PostMapping public Claim create(@Valid @RequestBody CreateClaimRequest r){return service.create(r);}
 @GetMapping public List<Claim> list(@RequestParam(required=false) ClaimStatus status){return service.findAll(status);}
 @GetMapping("/{id}") public Claim get(@PathVariable Long id){return service.find(id);}
 @PatchMapping("/{id}/status") public Claim status(@PathVariable Long id,@Valid @RequestBody UpdateClaimStatusRequest r){return service.updateStatus(id,r.status());}
}