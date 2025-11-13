package cn.ac.impcas.oauth2_imp.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import cn.ac.impcas.oauth2_imp.repository.UserAccountRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@Slf4j
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    @Autowired
    private UserAccountRepository userAccountRepository;

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_TIME_MINUTES = 30;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, 
                                       HttpServletResponse response, 
                                       AuthenticationException exception) throws IOException, ServletException {
        
        String username = request.getParameter("username");
        String clientIp = getClientIp(request);
        
        log.warn("用户 {} 登录失败, IP: {}, 原因: {}", username, clientIp, exception.getMessage());
        
        // 更新失败登录信息
        if (username != null && !username.trim().isEmpty()) {
            updateFailedLoginAttempt(username, clientIp);
        }
        
        // 构建错误信息和重定向URL
        String errorMessage = getErrorMessage(exception);
        String redirectUrl = buildRedirectUrl(request, errorMessage);
        
        response.sendRedirect(redirectUrl);
    }

    /**
     * 更新失败登录信息
     */
    private void updateFailedLoginAttempt(String username, String clientIp) {
        try {
            userAccountRepository.findByUsername(username).ifPresent(userAccount -> {
                int failedAttempts = userAccount.getFailedLoginAttempts() + 1;
                userAccount.setFailedLoginAttempts(failedAttempts);
                
                // 如果失败次数超过阈值，锁定账户
                if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                    userAccount.setLockedUntil(LocalDateTime.now().plusMinutes(LOCK_TIME_MINUTES));
                    log.warn("用户 {} 因多次登录失败被锁定, IP: {}", username, clientIp);
                }
                
                userAccountRepository.save(userAccount);
                
                log.debug("用户 {} 登录失败次数: {}", username, failedAttempts);
            });
        } catch (Exception e) {
            log.error("更新失败登录信息时出错: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取友好的错误消息
     */
    private String getErrorMessage(AuthenticationException exception) {
        if (exception instanceof BadCredentialsException) {
            return "用户名或密码错误";
        } else if (exception instanceof LockedException) {
            return "账户已被锁定，请稍后重试或联系管理员";
        } else if (exception instanceof DisabledException) {
            return "账户已被禁用，请联系管理员";
        } else if (exception instanceof AccountExpiredException) {
            return "账户已过期，请联系管理员";
        } else if (exception instanceof CredentialsExpiredException) {
            return "密码已过期，请修改密码";
        } else if (exception instanceof AuthenticationServiceException) {
            return "认证服务异常，请稍后重试";
        } else {
            return "登录失败，请检查用户名和密码";
        }
    }

    /**
     * 构建重定向URL
     */
    private String buildRedirectUrl(HttpServletRequest request, String errorMessage) {
        StringBuilder redirectUrl = new StringBuilder("/login?error=true");
        
        // 添加错误消息
        if (errorMessage != null) {
            redirectUrl.append("&message=").append(encodeParameter(errorMessage));
        }
        
        // 保留用户名
        String username = request.getParameter("username");
        if (username != null && !username.trim().isEmpty()) {
            redirectUrl.append("&username=").append(encodeParameter(username));
        }
        
        // 保留原始重定向URL
        String redirectParam = request.getParameter("redirect_url");
        if (redirectParam != null && !redirectParam.trim().isEmpty()) {
            redirectUrl.append("&redirect_url=").append(encodeParameter(redirectParam));
        }
        
        return redirectUrl.toString();
    }

    /**
     * URL参数编码
     */
    private String encodeParameter(String parameter) {
        try {
            return java.net.URLEncoder.encode(parameter, "UTF-8");
        } catch (Exception e) {
            log.warn("URL参数编码失败: {}", e.getMessage());
            return parameter;
        }
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
}
