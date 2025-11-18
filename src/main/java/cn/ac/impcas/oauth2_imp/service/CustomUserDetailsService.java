package cn.ac.impcas.oauth2_imp.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cn.ac.impcas.oauth2_imp.model.UserAccount;
import cn.ac.impcas.oauth2_imp.repository.UserAccountRepository;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserAccountRepository userAccountRepository;

    // 添加缓存来避免重复加载
    private final Map<String, UserAccount> userCache = new ConcurrentHashMap<>();

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("尝试加载用户: {}", username);
        
        // 检查缓存
        if (userCache.containsKey(username)) {
            UserAccount cachedUser = userCache.get(username);
            log.debug("从缓存加载用户: {}", username);
            return cachedUser;
        }
        
        // 使用带有 roles 的查询方法
        UserAccount userAccount = userAccountRepository.findByUsernameWithRoles(username)
                .orElseThrow(() -> {
                    log.warn("用户不存在: {}", username);
                    return new UsernameNotFoundException("用户不存在: " + username);
                });

        // 检查账户状态
        validateAccountStatus(userAccount, username);

        // 放入缓存（可选，根据需求决定是否启用）
        // userCache.put(username, userAccount);
        
        log.info("用户加载成功: {}", username);
        return userAccount;
    }

    private void validateAccountStatus(UserAccount userAccount, String username) {
        if (!userAccount.isEnabled()) {
            log.warn("账户已被禁用: {}", username);
            throw new DisabledException("账户已被禁用");
        }
        if (!userAccount.isAccountNonLocked()) {
            log.warn("账户已被锁定: {}", username);
            throw new LockedException("账户已被锁定");
        }
        if (!userAccount.isAccountNonExpired()) {
            log.warn("账户已过期: {}", username);
            throw new AccountExpiredException("账户已过期");
        }
        if (!userAccount.isCredentialsNonExpired()) {
            log.warn("凭证已过期: {}", username);
            throw new CredentialsExpiredException("凭证已过期");
        }
    }

    /**
     * 通过企业微信用户ID加载用户
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserByWeComUserId(String weComUserId) {
        log.info("通过企业微信用户ID加载用户: {}", weComUserId);
        
        UserAccount userAccount = userAccountRepository.findByWeComUserIdWithRoles(weComUserId)
                .orElseThrow(() -> {
                    log.warn("企业微信用户未绑定: {}", weComUserId);
                    return new UsernameNotFoundException("企业微信用户未绑定: " + weComUserId);
                });

        validateAccountStatus(userAccount, userAccount.getUsername());
        return userAccount;
    }

    /**
     * 清除用户缓存（在用户信息更新时调用）
     */
    public void clearUserCache(String username) {
        userCache.remove(username);
    }
}