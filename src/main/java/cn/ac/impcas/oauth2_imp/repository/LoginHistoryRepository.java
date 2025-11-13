package cn.ac.impcas.oauth2_imp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import cn.ac.impcas.oauth2_imp.model.LoginHistory;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoginHistoryRepository extends JpaRepository<LoginHistory, Long> {

    List<LoginHistory> findByUserAccountIdOrderByLoginTimeDesc(Long userAccountId);
    
    List<LoginHistory> findByLoginTimeBetween(LocalDateTime start, LocalDateTime end);
    
    List<LoginHistory> findBySuccessOrderByLoginTimeDesc(Boolean success);
    
    List<LoginHistory> findByLoginMethodOrderByLoginTimeDesc(LoginHistory.LoginMethod loginMethod);
    
    @Query("SELECT lh FROM LoginHistory lh WHERE lh.userAccount.username = :username ORDER BY lh.loginTime DESC")
    List<LoginHistory> findByUsernameOrderByLoginTimeDesc(@Param("username") String username);
    
    @Query("SELECT COUNT(lh) FROM LoginHistory lh WHERE lh.loginTime >= :startDate AND lh.success = true")
    long countSuccessfulLoginsSince(@Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT lh.loginMethod, COUNT(lh) FROM LoginHistory lh WHERE lh.loginTime >= :startDate GROUP BY lh.loginMethod")
    List<Object[]> countLoginsByMethodSince(@Param("startDate") LocalDateTime startDate);
}
