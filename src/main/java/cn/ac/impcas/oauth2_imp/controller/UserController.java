package cn.ac.impcas.oauth2_imp.controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import cn.ac.impcas.oauth2_imp.model.UserAccount;
import cn.ac.impcas.oauth2_imp.repository.UserAccountRepository;

@Controller
public class UserController {

    @Autowired
    UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/user/profile")
    public String userProfile(Authentication authentication, Model model) {
        UserAccount user = (UserAccount) authentication.getPrincipal();
        
        // 重新从数据库加载完整用户信息（避免懒加载问题）
        UserAccount fullUser = userAccountRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        model.addAttribute("user", fullUser);
        return "profile";
    }

    @PostMapping("/user/profile/update")
    public String updateProfile(@RequestParam String name,
                            @RequestParam String department,
                            @RequestParam String personalEmail,
                            @RequestParam String tel,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        UserAccount user = (UserAccount) authentication.getPrincipal();
        
        try {
            UserAccount userAccount = userAccountRepository.findById(user.getId())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            userAccount.setName(name);
            userAccount.setDepartment(department);
            userAccount.setPersonalEmail(personalEmail);
            userAccount.setTel(tel);
            userAccount.setUpdatedTime(LocalDateTime.now());
            
            userAccountRepository.save(userAccount);
            
            redirectAttributes.addFlashAttribute("success", "个人资料更新成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "更新失败: " + e.getMessage());
        }
        
        return "redirect:/user/profile";
    }

    @PostMapping("/user/password/change")
    public String changePassword(@RequestParam String currentPassword,
                            @RequestParam String newPassword,
                            @RequestParam String confirmPassword,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        UserAccount user = (UserAccount) authentication.getPrincipal();
        
        try {
            // 验证当前密码
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                redirectAttributes.addFlashAttribute("error", "当前密码错误");
                return "redirect:/user/profile";
            }
            
            // 验证新密码确认
            if (!newPassword.equals(confirmPassword)) {
                redirectAttributes.addFlashAttribute("error", "新密码确认不匹配");
                return "redirect:/user/profile";
            }
            
            // 更新密码
            UserAccount userAccount = userAccountRepository.findById(user.getId())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            userAccount.setPassword(passwordEncoder.encode(newPassword));
            userAccount.setLastPasswordChange(LocalDateTime.now());
            userAccount.setUpdatedTime(LocalDateTime.now());
            
            userAccountRepository.save(userAccount);
            
            redirectAttributes.addFlashAttribute("success", "密码修改成功");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "密码修改失败: " + e.getMessage());
        }
        
        return "redirect:/user/profile";
    }
}
