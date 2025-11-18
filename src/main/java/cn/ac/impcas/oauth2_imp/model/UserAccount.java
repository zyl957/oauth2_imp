package cn.ac.impcas.oauth2_imp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_account")
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAccount implements UserDetails {
    
    // ==================== 基础标识字段 ====================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", unique = true, nullable = false)
    private String userId; // 全局唯一用户ID
    
    // ==================== 登录认证字段 ====================
    @Column(name = "username", unique = true, nullable = false)
    private String username; // 统一账户名，与企业邮箱前缀一致或微调
    
    @Column(name = "password")
    private String password; // 加密密码
    
    // ==================== 登录认证字段 ====================
    @Builder.Default
    @Column(name = "account_non_expired", columnDefinition = "TINYINT(1) DEFAULT 1 NOT NULL")
    private boolean accountNonExpired = true;

    @Builder.Default
    @Column(name = "account_non_locked", columnDefinition = "TINYINT(1) DEFAULT 1 NOT NULL")
    private boolean accountNonLocked = true;

    @Builder.Default
    @Column(name = "credentials_non_expired", columnDefinition = "TINYINT(1) DEFAULT 1 NOT NULL")
    private boolean credentialsNonExpired = true;

    @Builder.Default
    @Column(name = "enabled", columnDefinition = "TINYINT(1) DEFAULT 1 NOT NULL")
    private boolean enabled = true;


    
    // ==================== 个人信息字段 ====================
    
    @Column(name = "name")
    private String name; // 姓名

    @Column(name = "department")
    private String department; // 部门/科室
    
    @Column(name = "corporate_email", unique = true)
    private String corporateEmail; // 企业邮箱（公司域名）
    
    @Column(name = "personal_email")
    private String personalEmail; // 个人邮箱
    
    @Column(name = "tel", unique = true)
    private String tel; // 主要手机号
    
    // ==================== 企业微信相关字段 ====================
    @Builder.Default
    @Column(name = "has_wecom_account", columnDefinition = "TINYINT(1) DEFAULT 0 NOT NULL")
    private boolean hasWeComAccount = false;
    
    @Column(name = "wecom_user_id")
    private String weComUserId; // 企业微信用户ID（冗余字段，便于查询）
    
    @Builder.Default
    @Column(name = "wecom_status")
    @Enumerated(EnumType.STRING)
    private WeComStatus weComStatus = WeComStatus.NOT_BOUND; // 企业微信绑定状态
    
    @Column(name = "wecom_bind_time")
    private LocalDateTime weComBindTime; // 企业微信绑定时间
    
    // ==================== 账户设置字段 ====================
    @Builder.Default
    @Column(name = "password_change_required", columnDefinition = "TINYINT(1) DEFAULT 0 NOT NULL")
    private boolean passwordChangeRequired = false;
    
    @Column(name = "last_password_change")
    private LocalDateTime lastPasswordChange; // 最后密码修改时间
    
    // ==================== 系统字段 ====================
    @Column(name = "created_time")
    private LocalDateTime createdTime;
    
    @Column(name = "updated_time")
    private LocalDateTime updatedTime;
    
    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;
    
    @Column(name = "last_login_ip")
    private String lastLoginIp;
    
    @Builder.Default
    @Column(name = "login_count")
    private Integer loginCount = 0;
    
    @Builder.Default
    @Column(name = "failed_login_attempts")
    private Integer failedLoginAttempts = 0;
    
    @Column(name = "locked_until")
    private LocalDateTime lockedUntil; // 锁定直到何时
    
    @Column(name = "created_by")
    private String createdBy; // 创建人
    
    @Column(name = "source_system")
    private String sourceSystem; // 来源系统（如：HR系统导入、手动创建等）
    
    // ==================== 关联关系 ====================
    @ManyToMany(fetch = FetchType.LAZY)  // 改为 LAZY 加载
    @JoinTable(
        name = "user_account_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    @ToString.Exclude  // 添加这个避免 toString 循环
    @EqualsAndHashCode.Exclude  // 添加这个避免 equals/hashCode 循环
    private Set<Role> roles = new HashSet<>();
    
    // // 一对一关系 - 使用 @JsonIgnore 避免序列化循环
    // @OneToOne(mappedBy = "userAccount", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    // @JsonIgnore
    // private WeComBinding weComBinding;
    
    @Builder.Default
    @OneToMany(mappedBy = "userAccount", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<LoginHistory> loginHistories = new ArrayList<>();
    
    // ==================== UserDetails 接口实现 ====================
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toList());
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return accountNonExpired;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked && (lockedUntil == null || lockedUntil.isBefore(LocalDateTime.now()));
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return credentialsNonExpired;
    }
    
    @Override
    public boolean isEnabled() {
        return enabled;
    }
    
    // ==================== 业务方法 ====================
    
    /**
     * 获取主邮箱（优先企业邮箱，其次个人邮箱）
     */
    public String getPrimaryEmail() {
        if (corporateEmail != null && !corporateEmail.trim().isEmpty()) {
            return corporateEmail;
        }
        return personalEmail != null ? personalEmail : null;
    }
    
    /**
     * 获取邮箱类型
     */
    public EmailType getEmailType() {
        if (corporateEmail != null && !corporateEmail.trim().isEmpty()) {
            return EmailType.CORPORATE;
        } else if (personalEmail != null && !personalEmail.trim().isEmpty()) {
            return EmailType.PERSONAL;
        }
        return EmailType.NONE;
    }
    
    /**
     * 检查是否绑定企业微信
     */
    public boolean isWeComBound() {
        return WeComStatus.BOUND.equals(weComStatus) && 
               weComUserId != null && 
               !weComUserId.trim().isEmpty();
    }
    
    /**
     * 增加登录失败次数
     */
    public void incrementFailedLoginAttempts() {
        this.failedLoginAttempts++;
        if (this.failedLoginAttempts >= 5) { // 5次失败后锁定
            this.lockedUntil = LocalDateTime.now().plusMinutes(5); // 锁定5分钟
        }
    }
    
    /**
     * 重置登录失败次数
     */
    public void resetFailedLoginAttempts() {
        this.failedLoginAttempts = 0;
        this.lockedUntil = null;
    }
    
    /**
     * 记录登录成功
     */
    public void recordSuccessfulLogin(String ipAddress) {
        this.lastLoginTime = LocalDateTime.now();
        this.lastLoginIp = ipAddress;
        this.loginCount++;
        resetFailedLoginAttempts();
    }
    
    // ==================== 枚举类型 ====================
    public enum WeComStatus {
        NOT_BOUND,      // 未绑定
        BOUND,          // 已绑定
        PENDING,        // 绑定待确认
        DISABLED        // 绑定已禁用
    }
    
    public enum EmailType {
        CORPORATE,      // 企业邮箱
        PERSONAL,       // 个人邮箱
        NONE            // 无邮箱
    }
    
    // ==================== 生命周期方法 ====================
    @PrePersist
    protected void onCreate() {
        createdTime = LocalDateTime.now();
        updatedTime = LocalDateTime.now();
        
        // 自动生成用户ID（如果未设置）
        if (userId == null) {
            userId = "U" + System.currentTimeMillis();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedTime = LocalDateTime.now();
    }
}