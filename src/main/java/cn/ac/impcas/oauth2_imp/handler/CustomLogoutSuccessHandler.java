package cn.ac.impcas.oauth2_imp.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@Component
@Slf4j
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {

    @Override
    public void onLogoutSuccess(HttpServletRequest request, 
                               HttpServletResponse response, 
                               Authentication authentication) throws IOException, ServletException {
        
        if (authentication != null) {
            String username = authentication.getName();
            String clientIp = getClientIp(request);
            
            log.info("用户 {} 退出登录, IP: {}", username, clientIp);
            
            // 记录登出审计日志
            recordLogoutAudit(username, clientIp, request);
        }
        
        // 清除session
        request.getSession().invalidate();
        
        // 重定向到登录页
        String redirectUrl = buildLogoutRedirectUrl(request);
        response.sendRedirect(redirectUrl);
    }

    /**
     * 记录登出审计日志
     */
    private void recordLogoutAudit(String username, String clientIp, HttpServletRequest request) {
        // 这里可以记录到数据库或日志系统
        // 例如：loginHistoryRepository.save(logoutRecord);
        
        String userAgent = request.getHeader("User-Agent");
        log.debug("登出审计 - 用户: {}, IP: {}, User-Agent: {}", username, clientIp, userAgent);
    }

    /**
     * 构建登出重定向URL
     */
    private String buildLogoutRedirectUrl(HttpServletRequest request) {
        StringBuilder redirectUrl = new StringBuilder("/login?logout=true");
        
        // 添加登出消息
        redirectUrl.append("&message=").append(encodeParameter("您已成功退出登录"));
        
        // 保留原始重定向URL（如果有）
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
