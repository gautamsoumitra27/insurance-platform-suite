package com.insurance.policycore.controller;
import com.insurance.policycore.dto.*; import com.insurance.policycore.model.*; import com.insurance.policycore.service.PolicyService; import jakarta.validation.Valid; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/policies") public class PolicyController {
 private final PolicyService service; public PolicyController(PolicyService s){service=s;}
 @PostMapping public Policy create(@Valid @RequestBody CreatePolicyRequest r){return service.create(r);}
 @GetMapping public List<Policy> list(@RequestParam(required=false) PolicyStatus status){return service.list(status);}
 @GetMapping("/{id}") public Policy get(@PathVariable Long id){return service.get(id);}
 @PatchMapping("/{id}/status") public Policy status(@PathVariable Long id,@Valid @RequestBody UpdatePolicyStatusRequest r){return service.update(id,r.status());}
}