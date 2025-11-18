package cn.ac.impcas.oauth2_imp.repository;

import cn.ac.impcas.oauth2_imp.model.UserAccount;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    // 基础查询方法
    Optional<UserAccount> findByUsername(String username);

        // 使用 EntityGraph 避免 N+1 查询问题
    @EntityGraph(attributePaths = {"roles"})
    @Query("SELECT u FROM UserAccount u WHERE u.username = :username")
    Optional<UserAccount> findByUsernameWithRoles(@Param("username") String username);
    
    Optional<UserAccount> findByUserId(String userId);
    
    Optional<UserAccount> findByCorporateEmail(String corporateEmail);

    Optional<UserAccount> findByPersonalEmail(String personalEmail);
    
    Optional<UserAccount> findByTel(String tel);

    // 企业微信相关查询
    Optional<UserAccount> findByWeComUserId(String weComUserId);
        
    @EntityGraph(attributePaths = {"roles"})
    @Query("SELECT u FROM UserAccount u WHERE u.weComUserId = :weComUserId")
    Optional<UserAccount> findByWeComUserIdWithRoles(@Param("weComUserId") String weComUserId);
    
    List<UserAccount> findByWeComStatus(UserAccount.WeComStatus status);
    
    List<UserAccount> findByHasWeComAccount(Boolean hasWeComAccount);

    // 部门和组织相关查询
    List<UserAccount> findByDepartment(String department);
    
    List<UserAccount> findByDepartmentIn(List<String> departments);

    // 状态相关查询
    List<UserAccount> findByEnabled(Boolean enabled);
    
    List<UserAccount> findByAccountNonLocked(Boolean accountNonLocked);
    
    @Query("SELECT u FROM UserAccount u WHERE u.lockedUntil IS NOT NULL AND u.lockedUntil > :now")
    List<UserAccount> findLockedUsers(@Param("now") LocalDateTime now);

    // 时间范围查询
    List<UserAccount> findByCreatedTimeAfter(LocalDateTime dateTime);
    
    List<UserAccount> findByLastLoginTimeBefore(LocalDateTime dateTime);
    
    List<UserAccount> findByLastLoginTimeIsNull();

    long countByLastLoginTimeAfter(LocalDateTime dateTime);

    // 复杂查询
    @Query("SELECT u FROM UserAccount u WHERE " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.department) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.corporateEmail) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<UserAccount> searchByKeyword(@Param("keyword") String keyword);

    // 统计查询
    @Query("SELECT COUNT(u) FROM UserAccount u WHERE u.enabled = true")
    long countActiveUsers();
    
    @Query("SELECT COUNT(u) FROM UserAccount u WHERE u.weComStatus = 'BOUND'")
    long countWeComBoundUsers();
    
    @Query("SELECT u.department, COUNT(u) FROM UserAccount u GROUP BY u.department")
    List<Object[]> countUsersByDepartment();

    // 邮箱类型查询
    @Query("SELECT u FROM UserAccount u WHERE u.corporateEmail IS NOT NULL AND u.corporateEmail != ''")
    List<UserAccount> findUsersWithCorporateEmail();
    
    @Query("SELECT u FROM UserAccount u WHERE u.personalEmail IS NOT NULL AND u.personalEmail != ''")
    List<UserAccount> findUsersWithPersonalEmail();

    // 登录相关查询
    @Query("SELECT u FROM UserAccount u WHERE u.lastLoginTime IS NULL OR u.lastLoginTime < :cutoffDate")
    List<UserAccount> findInactiveUsers(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    @Query("SELECT u FROM UserAccount u ORDER BY u.loginCount DESC LIMIT :limit")
    List<UserAccount> findTopUsersByLoginCount(@Param("limit") int limit);


    @Query("SELECT COUNT(u) FROM UserAccount u WHERE u.lastLoginTime >= :dateTime")
    long countRecentLogins(@Param("dateTime") LocalDateTime dateTime);

    // 检查存在性
    boolean existsByUsername(String username);
    
    boolean existsByCorporateEmail(String corporateEmail);
    
    boolean existsByTel(String tel);
    
    boolean existsByWeComUserId(String weComUserId);
}
