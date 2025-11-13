package cn.ac.impcas.oauth2_imp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import cn.ac.impcas.oauth2_imp.model.WeComBinding;

import java.util.List;
import java.util.Optional;

@Repository
public interface WeComBindingRepository extends JpaRepository<WeComBinding, Long> {
    
    Optional<WeComBinding> findByWeComUserId(String weComUserId);
    
    Optional<WeComBinding> findByUserAccountId(Long userAccountId);
    
    Optional<WeComBinding> findByWeComMobile(String mobile);
    
    Optional<WeComBinding> findByWeComEmail(String email);
    
    List<WeComBinding> findByIsActive(Boolean isActive);
    
    boolean existsByWeComUserId(String weComUserId);
    
    boolean existsByUserAccountId(Long userAccountId);
}
