package cn.ac.impcas.oauth2_imp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import cn.ac.impcas.oauth2_imp.model.UserAccount;
import cn.ac.impcas.oauth2_imp.repository.UserAccountRepository;

@Controller
public class MainController {

    @Autowired
    UserAccountRepository userAccountRepository;

    @GetMapping({"/login", "/"})
    public String login(@RequestParam(value = "error", required = false) String error,
                       @RequestParam(value = "logout", required = false) String logout,
                       @RequestParam(value = "expired", required = false) String expired,
                       @RequestParam(value = "message", required = false) String message,
                       @RequestParam(value = "username", required = false) String username,
                       @RequestParam(value = "redirect_url", required = false) String redirectUrl,
                       Model model) {
        
        // 简化参数处理
        if (error != null) model.addAttribute("error", true);
        if (logout != null) model.addAttribute("logout", true);
        if (expired != null) model.addAttribute("expired", true);
        if (message != null) model.addAttribute("message", message);
        if (username != null) model.addAttribute("username", username);
        if (redirectUrl != null) model.addAttribute("redirectUrl", redirectUrl);
        
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

}