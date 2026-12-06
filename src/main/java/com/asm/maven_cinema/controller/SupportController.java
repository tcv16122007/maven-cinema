package com.asm.maven_cinema.controller;

import com.asm.maven_cinema.entity.SupportRequest;
import com.asm.maven_cinema.repository.SupportRequestRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/support")
public class SupportController {

    private final SupportRequestRepository supportRepo;

    public SupportController(SupportRequestRepository supportRepo) {
        this.supportRepo = supportRepo;
    }

    @GetMapping
    public String supportPage(Model model) {
        model.addAttribute("supportRequest", new SupportRequest());
        return "customer/support";
    }

    @PostMapping
    public String submitSupport(@ModelAttribute SupportRequest request, RedirectAttributes ra) {
        supportRepo.save(request);
        ra.addFlashAttribute("success", "Yêu cầu hỗ trợ của bạn đã được gửi! Nhân viên sẽ liên hệ trong thời gian sớm nhất.");
        return "redirect:/support";
    }
}