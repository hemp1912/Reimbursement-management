package org.hem.reimbursementmanagement.Repository;

import org.hem.reimbursementmanagement.Entity.ApprovalFlow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalFlowRepository extends JpaRepository<ApprovalFlow, Long> {

    List<ApprovalFlow> findAllByCompanyIdAndIsActiveTrue(Long companyId);


    Optional<ApprovalFlow> findByCompanyIdAndIsDefaultTrueAndIsActiveTrue(Long companyId);

    boolean existsByCompanyIdAndIsDefaultTrue(Long companyId);
}
