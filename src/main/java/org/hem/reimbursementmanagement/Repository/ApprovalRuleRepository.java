package org.hem.reimbursementmanagement.Repository;

import org.hem.reimbursementmanagement.Entity.ApprovalRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalRuleRepository extends JpaRepository<ApprovalRule, Long> {

    List<ApprovalRule> findAllByFlowIdAndIsActiveTrue(Long flowId);
}