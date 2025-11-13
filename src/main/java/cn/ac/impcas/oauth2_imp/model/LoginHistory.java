package cn.ac.impcas.oauth2_imp.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "login_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_account_id", nullable = false)
    private UserAccount userAccount;
    
    @Column(name = "login_time", nullable = false)
    private LocalDateTime loginTime;
    
    @Column(name = "login_ip")
    private String loginIp;
    
    @Column(name = "user_agent")
    private String userAgent;
    
    @Column(name = "login_method")
    @Enumerated(EnumType.STRING)
    private LoginMethod loginMethod;
    
    @Column(name = "success")
    private Boolean success;
    
    @Column(name = "failure_reason")
    private String failureReason;
    
    public enum LoginMethod {
        PASSWORD,           // 密码登录
        WECOM_QR,           // 企业微信扫码
        WECOM_AUTO,         // 企业微信自动登录
        EMAIL_VERIFICATION, // 邮箱验证码
        SMS_VERIFICATION,   // 短信验证码
        MFA                 // 双因子认证
    }
}
