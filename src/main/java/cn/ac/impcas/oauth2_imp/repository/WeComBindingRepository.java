package cn.ac.impcas.oauth2_imp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import cn.ac.impcas.oauth2_imp.model.WeComBinding;

import java.util.List;
import java.util.Optional;

@Repository
public interface WeComBindingRepository extends JpaRepository<WeComBinding, Long> {

    Optional<WeComBinding> findByWeComUserId(String weComUserId);
    
    Optional<WeComBinding> findByWeComMobile(String mobile);
    
    Optional<WeComBinding> findByWeComEmail(String email);
    
    List<WeComBinding> findByIsActive(Boolean isActive);
    
    Optional<WeComBinding> findByUserAccountId(Long userAccountId);
    
    @Query("SELECT w FROM WeComBinding w WHERE w.weComDepartment LIKE %:department%")
    List<WeComBinding> findByWeComDepartmentContaining(@Param("department") String department);
    
    @Query("SELECT COUNT(w) FROM WeComBinding w WHERE w.isActive = true")
    long countActiveBindings();
    
    boolean existsByWeComUserId(String weComUserId);
    
    boolean existsByWeComUserIdAndIsActive(String weComUserId, Boolean isActive);
}
