package org.hem.reimbursementmanagement.Repository;

import org.hem.reimbursementmanagement.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailAndCompanyId(String email, Long companyId);


  Optional<User> findByEmail(String email);

    List<User> findAllByCompanyId(Long companyId);

    List<User> findAllByCompanyIdAndRole(Long companyId, User.Role role);

    // All employees reporting to a specific manager
    List<User> findAllByManagerId(Long managerId);

    // Check if email already used in this company
    boolean existsByEmailAndCompanyId(String email, Long companyId);
}
