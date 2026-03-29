package org.hem.reimbursementmanagement.Repository;

import org.hem.reimbursementmanagement.Entity.ApprovalFlowStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalFlowStepRepository extends JpaRepository<ApprovalFlowStep, Long> {

    // All steps of a flow ordered by sequence
    List<ApprovalFlowStep> findAllByFlowIdOrderBySequenceOrderAsc(Long flowId);

    // Get a specific step by flow + sequence
    Optional<ApprovalFlowStep> findByFlowIdAndSequenceOrder(Long flowId, int sequenceOrder);

    // Get next step after current
    @Query("""
        SELECT s FROM ApprovalFlowStep s
        WHERE s.flow.id = :flowId
          AND s.sequenceOrder > :currentSeq
        ORDER BY s.sequenceOrder ASC
        LIMIT 1
    """)
    Optional<ApprovalFlowStep> findNextStep(@Param("flowId") Long flowId,
                                            @Param("currentSeq") int currentSeq);

    // Count total steps in a flow (needed for % rule evaluation)
    long countByFlowId(Long flowId);
}