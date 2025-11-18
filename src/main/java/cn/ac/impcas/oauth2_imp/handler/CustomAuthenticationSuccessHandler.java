package cn.ac.impcas.oauth2_imp.handler;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import cn.ac.impcas.oauth2_imp.model.UserAccount;
import cn.ac.impcas.oauth2_imp.repository.UserAccountRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@Slf4j
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private UserAccountRepository userAccountRepository;

    private final HttpSessionRequestCache requestCache = new HttpSessionRequestCache();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, 
                                      HttpServletResponse response, 
                                      Authentication authentication) throws IOException, ServletException {
        
        log.info("用户认证成功: {}", authentication.getName());
        
        // 更新用户登录信息
        updateUserLoginInfo(authentication, request);
        
        // 确定重定向URL
        String targetUrl = determineTargetUrl(request, response, authentication);
        
        if (response.isCommitted()) {
            log.warn("响应已提交，无法重定向到: {}", targetUrl);
            return;
        }
        
        log.debug("认证成功，重定向到: {}", targetUrl);
        response.sendRedirect(targetUrl);
    }

    /**
     * 更新用户登录信息
     */
    private void updateUserLoginInfo(Authentication authentication, HttpServletRequest request) {
        if (authentication.getPrincipal() instanceof UserAccount userAccount) {
            try {
                String clientIp = getClientIp(request);
                String userAgent = request.getHeader("User-Agent");
                
                // 更新登录信息
                userAccount.setLastLoginTime(LocalDateTime.now());
                userAccount.setLastLoginIp(clientIp);
                userAccount.setLoginCount(userAccount.getLoginCount() + 1);
                userAccount.setFailedLoginAttempts(0); // 重置失败次数
                userAccount.setLockedUntil(null); // 清除锁定状态
                
                userAccountRepository.save(userAccount);
                
                log.info("用户 {} 登录成功, IP: {}, User-Agent: {}", 
                    userAccount.getUsername(), clientIp, userAgent);
                
            } catch (Exception e) {
                log.error("更新用户登录信息失败: {}", e.getMessage(), e);
            }
        }
    }

    /**
     * 确定重定向URL
     */
    protected String determineTargetUrl(HttpServletRequest request, 
                                      HttpServletResponse response,
                                      Authentication authentication) {
        
        // // 1. 检查是否有保存的原始请求
        // SavedRequest savedRequest = requestCache.getRequest(request, response);
        
        // if (savedRequest != null) {
        //     String redirectUrl = savedRequest.getRedirectUrl();
            
        //     // 验证重定向URL的安全性
        //     if (isSafeRedirectUrl(redirectUrl)) {
        //         log.debug("使用保存的请求URL: {}", redirectUrl);
        //         return redirectUrl;
        //     } else {
        //         log.warn("不安全的重定向URL被拒绝: {}", redirectUrl);
        //     }
        // }
        
        // 2. 检查请求参数中的redirect_url
        String redirectParam = request.getParameter("redirect_url");
        if (redirectParam != null && !redirectParam.trim().isEmpty() && isSafeRedirectUrl(redirectParam)) {
            log.debug("使用参数中的重定向URL: {}", redirectParam);
            return redirectParam;
        }
        
        // 3. 检查session中的重定向URL（用于OAuth2等场景）
        String sessionRedirect = (String) request.getSession().getAttribute("redirect_url");
        if (sessionRedirect != null && isSafeRedirectUrl(sessionRedirect)) {
            request.getSession().removeAttribute("redirect_url");
            log.debug("使用session中的重定向URL: {}", sessionRedirect);
            return sessionRedirect;
        }
        
        // 4. 根据用户角色决定默认页面
        return getDefaultTargetUrl(authentication);
    }

    /**
     * 获取默认的重定向URL
     */
    private String getDefaultTargetUrl(Authentication authentication) {
        // // 可以根据用户角色跳转到不同的默认页面
        // if (authentication.getAuthorities().stream()
        //     .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN") || 
        //                      auth.getAuthority().equals("ROLE_SUPER_ADMIN"))) {
        //     return "/admin/dashboard";
        // }
        
        return "/user/profile";
    }

    /**
     * 验证重定向URL是否安全
     */
    private boolean isSafeRedirectUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        
        try {
            // 构建基础URL用于比较
            String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
            
            // 只允许相对路径或同域名的重定向
            return url.startsWith("/") || 
                   url.startsWith(baseUrl) || 
                   isAllowedExternalDomain(url);
                   
        } catch (Exception e) {
            log.warn("验证重定向URL时出错: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 检查是否允许的外部域名（白名单）
     */
    private boolean isAllowedExternalDomain(String url) {
        // 这里可以配置允许的外部域名白名单
        String[] allowedDomains = {
            "http://localhost:3000",
            "https://yourcompany.com",
            "https://app.yourcompany.com"
            // 添加其他允许的域名
        };
        
        for (String domain : allowedDomains) {
            if (url.startsWith(domain)) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String[] headers = {
            "X-Forwarded-For",
            "X-Real-IP",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA",
            "REMOTE_ADDR"
        };
        
        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // 对于X-Forwarded-For，取第一个IP
                if ("X-Forwarded-For".equals(header)) {
                    int index = ip.indexOf(',');
                    if (index != -1) {
                        ip = ip.substring(0, index);
                    }
                }
                return ip.trim();
            }
        }
        
        return request.getRemoteAddr();
    }
}
