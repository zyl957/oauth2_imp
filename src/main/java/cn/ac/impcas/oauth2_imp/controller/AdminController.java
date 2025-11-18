package cn.ac.impcas.oauth2_imp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import cn.ac.impcas.oauth2_imp.model.UserAccount;
import cn.ac.impcas.oauth2_imp.repository.UserAccountRepository;
import cn.ac.impcas.oauth2_imp.repository.RoleRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ==================== 后台总览 ====================
    
    @GetMapping("/dashboard")
    public String adminDashboard(Authentication authentication, Model model) {
        UserAccount user = (UserAccount) authentication.getPrincipal();
        model.addAttribute("user", user);
        
        // 添加管理员特定的数据 - 这些查询是必要的
        long totalUsers = userAccountRepository.count();
        long activeUsers = userAccountRepository.countActiveUsers();
        long lockedUsers = userAccountRepository.findLockedUsers(LocalDateTime.now()).size();
        long wecomBoundUsers = userAccountRepository.countWeComBoundUsers();
        
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("lockedUsers", lockedUsers);
        model.addAttribute("wecomBoundUsers", wecomBoundUsers);
        
        return "admin/dashboard";
    }



    // ==================== 用户管理 ====================

    @GetMapping("/users")
    public String userManagement(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String search,
            Authentication authentication,
            Model model) {
        
        // 验证管理员权限
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdTime").descending());
        Page<UserAccount> userPage;

        if (search != null && !search.trim().isEmpty()) {
            // 搜索功能
            List<UserAccount> searchResults = userAccountRepository.searchByKeyword(search);
            // 这里简化处理，实际应该使用分页搜索
            userPage = userAccountRepository.findAll(pageable);
            model.addAttribute("searchKeyword", search);
        } else {
            userPage = userAccountRepository.findAll(pageable);
        }

        model.addAttribute("users", userPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", userPage.getTotalPages());
        model.addAttribute("totalUsers", userPage.getTotalElements());
        
        // 统计信息
        long activeUsers = userAccountRepository.countActiveUsers();
        long lockedUsers = userAccountRepository.findLockedUsers(LocalDateTime.now()).size();
        long wecomBoundUsers = userAccountRepository.countWeComBoundUsers();
        
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("lockedUsers", lockedUsers);
        model.addAttribute("wecomBoundUsers", wecomBoundUsers);

        return "admin/users";
    }

    @GetMapping("/users/create")
    public String showCreateUserForm(Authentication authentication, Model model) {
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        model.addAttribute("user", new UserAccount());
        model.addAttribute("roles", roleRepository.findAll());
        return "admin/user-form";
    }

    @PostMapping("/users/create")
    public String createUser(
            @ModelAttribute UserAccount userAccount,
            @RequestParam String initialPassword,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        try {
            // 检查用户名是否已存在
            if (userAccountRepository.existsByUsername(userAccount.getUsername())) {
                redirectAttributes.addFlashAttribute("error", "用户名已存在");
                return "redirect:/admin/users/create";
            }

            // 设置初始密码
            userAccount.setPassword(passwordEncoder.encode(initialPassword));
            userAccount.setLastPasswordChange(LocalDateTime.now());
            userAccount.setCreatedTime(LocalDateTime.now());
            userAccount.setUpdatedTime(LocalDateTime.now());
            
            // 生成用户ID
            if (userAccount.getUserId() == null) {
                userAccount.setUserId("U" + System.currentTimeMillis());
            }

            userAccountRepository.save(userAccount);
            
            redirectAttributes.addFlashAttribute("success", "用户创建成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "创建用户失败: " + e.getMessage());
        }

        return "redirect:/admin/users";
    }

    @GetMapping("/users/edit/{id}")
    public String showEditUserForm(@PathVariable Long id, Authentication authentication, Model model) {
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        Optional<UserAccount> userOptional = userAccountRepository.findById(id);
        if (userOptional.isEmpty()) {
            return "redirect:/admin/users";
        }

        model.addAttribute("user", userOptional.get());
        model.addAttribute("roles", roleRepository.findAll());
        return "admin/user-form";
    }

    @PostMapping("/users/edit/{id}")
    public String updateUser(
            @PathVariable Long id,
            @ModelAttribute UserAccount userData,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        try {
            UserAccount user = userAccountRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 更新基本信息
            user.setName(userData.getName());
            user.setDepartment(userData.getDepartment());
            user.setCorporateEmail(userData.getCorporateEmail());
            user.setPersonalEmail(userData.getPersonalEmail());
            user.setTel(userData.getTel());
            user.setEnabled(userData.isEnabled());
            user.setUpdatedTime(LocalDateTime.now());

            userAccountRepository.save(user);
            
            redirectAttributes.addFlashAttribute("success", "用户信息更新成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "更新用户信息失败: " + e.getMessage());
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/users/lock/{id}")
    public String lockUser(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        try {
            UserAccount user = userAccountRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            user.setAccountNonLocked(false);
            user.setLockedUntil(LocalDateTime.now().plusDays(30)); // 锁定30天
            user.setUpdatedTime(LocalDateTime.now());

            userAccountRepository.save(user);
            
            redirectAttributes.addFlashAttribute("success", "用户已锁定");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "锁定用户失败: " + e.getMessage());
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/users/unlock/{id}")
    public String unlockUser(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        try {
            UserAccount user = userAccountRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            user.setAccountNonLocked(true);
            user.setLockedUntil(null);
            user.setFailedLoginAttempts(0);
            user.setUpdatedTime(LocalDateTime.now());

            userAccountRepository.save(user);
            
            redirectAttributes.addFlashAttribute("success", "用户已解锁");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "解锁用户失败: " + e.getMessage());
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/users/reset-password/{id}")
    public String resetPassword(
            @PathVariable Long id,
            @RequestParam String newPassword,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        try {
            UserAccount user = userAccountRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            user.setPassword(passwordEncoder.encode(newPassword));
            user.setLastPasswordChange(LocalDateTime.now());
            user.setUpdatedTime(LocalDateTime.now());
            user.setPasswordChangeRequired(true); // 要求用户下次登录时修改密码

            userAccountRepository.save(user);
            
            redirectAttributes.addFlashAttribute("success", "密码重置成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "密码重置失败: " + e.getMessage());
        }

        return "redirect:/admin/users";
    }

    // ==================== 系统监控 ====================

    @GetMapping("/monitoring")
    public String systemMonitoring(Authentication authentication, Model model) {
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        // 基础统计信息
        long totalUsers = userAccountRepository.count();
        long activeUsers = userAccountRepository.countActiveUsers();
        long lockedUsers = userAccountRepository.findLockedUsers(LocalDateTime.now()).size();
        long wecomBoundUsers = userAccountRepository.countWeComBoundUsers();
        
        // 今日登录用户数（简化版本）
        long todayLogins = userAccountRepository.countByLastLoginTimeAfter(
            LocalDateTime.now().minusDays(1)
        );

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("lockedUsers", lockedUsers);
        model.addAttribute("wecomBoundUsers", wecomBoundUsers);
        model.addAttribute("todayLogins", todayLogins);

        return "admin/monitoring";
    }

    // ==================== 应用管理框架 ====================

    @GetMapping("/applications")
    public String applicationManagement(Authentication authentication, Model model) {
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        model.addAttribute("message", "应用管理功能开发中...");
        return "admin/applications";
    }

    @GetMapping("/oauth2-clients")
    public String oauth2ClientManagement(Authentication authentication, Model model) {
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        model.addAttribute("message", "OAuth2 客户端管理功能开发中...");
        return "admin/oauth2-clients";
    }

    @GetMapping("/saml-providers")
    public String samlProviderManagement(Authentication authentication, Model model) {
        if (!hasAdminRole(authentication)) {
            return "redirect:/access-denied";
        }

        model.addAttribute("message", "SAML2.0 服务提供者配置功能开发中...");
        return "admin/saml-providers";
    }

    // ==================== 辅助方法 ====================

    private boolean hasAdminRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN") || 
                                 auth.getAuthority().equals("ROLE_SUPER_ADMIN"));
    }
}
