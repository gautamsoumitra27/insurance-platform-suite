package com.insurance.policycore.repository;
import com.insurance.policycore.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface PolicyRepository extends JpaRepository<Policy,Long>{List<Policy> findByStatus(PolicyStatus status); boolean existsByPolicyNumber(String policyNumber);}