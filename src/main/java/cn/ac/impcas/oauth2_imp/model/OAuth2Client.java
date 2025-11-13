package cn.ac.impcas.oauth2_imp.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class OAuth2Client {
    @Id
    private String clientId;
    private String clientSecret;
    private String clientName;    // 应用名称
    private String redirectUris;  // 回调地址
    private String scope;         // 权限范围
    private boolean enabled;
}
