package cn.ac.impcas.oauth2_imp.service;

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

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("尝试加载用户: {}", username);
        
        UserAccount userAccount = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("用户不存在: {}", username);
                    return new UsernameNotFoundException("用户不存在: " + username);
                });

        // 检查账户状态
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

        log.info("用户加载成功: {}", username);
        return userAccount;
    }

    /**
     * 通过企业微信用户ID加载用户
     */
    public UserDetails loadUserByWeComUserId(String weComUserId) {
        log.info("通过企业微信用户ID加载用户: {}", weComUserId);
        
        UserAccount userAccount = userAccountRepository.findByWeComUserId(weComUserId)
                .orElseThrow(() -> {
                    log.warn("企业微信用户未绑定: {}", weComUserId);
                    return new UsernameNotFoundException("企业微信用户未绑定: " + weComUserId);
                });

        return loadUserByUsername(userAccount.getUsername());
    }
}
