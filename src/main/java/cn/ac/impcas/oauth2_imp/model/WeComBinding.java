package cn.ac.impcas.oauth2_imp.model;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "wecom_binding")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeComBinding {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // 只存储用户ID，而不是对象引用
    @Column(name = "user_account_id", unique = true)
    private Long userAccountId;  // 改为存储ID而不是对象
    
    @Column(name = "wecom_user_id", nullable = false, unique = true)
    private String weComUserId;
    
    @Column(name = "wecom_open_id")
    private String weComOpenId;
    
    @Column(name = "wecom_name")
    private String weComName;
    
    @Column(name = "wecom_mobile")
    private String weComMobile;
    
    @Column(name = "wecom_email")
    private String weComEmail;
    
    @Column(name = "wecom_avatar")
    private String weComAvatar;
    
    @Column(name = "wecom_department")
    private String weComDepartment;
    
    @Column(name = "binding_time")
    private LocalDateTime bindingTime;
    
    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;
    
    @Builder.Default
    @Column(name = "login_count")
    private Integer loginCount = 0;
    
    @Builder.Default
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    // 便捷方法：更新登录信息
    public void recordLogin() {
        this.lastLoginTime = LocalDateTime.now();
        this.loginCount++;
    }
}