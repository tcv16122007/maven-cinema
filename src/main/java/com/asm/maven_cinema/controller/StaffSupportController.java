package com.asm.maven_cinema.controller;

import com.asm.maven_cinema.entity.SupportRequest;
import com.asm.maven_cinema.repository.SupportRequestRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/staff/support")
public class StaffSupportController {

    private final SupportRequestRepository supportRepo;

    public StaffSupportController(SupportRequestRepository supportRepo) {
        this.supportRepo = supportRepo;
    }

    // Hiển thị danh sách yêu cầu hỗ trợ
    @GetMapping
    public String listRequests(Model model) {
        // Lấy tất cả yêu cầu, sắp xếp mới nhất lên đầu
        List<SupportRequest> requests = supportRepo.findAll();
        requests.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        model.addAttribute("requests", requests);
        return "staff/support";
    }

    // Đánh dấu đã xử lý
    @PostMapping("/resolve/{id}")
    public String resolveRequest(@PathVariable Long id, RedirectAttributes ra) {
        SupportRequest req = supportRepo.findById(id).orElse(null);
        if (req != null) {
            req.setStatus("RESOLVED");
            supportRepo.save(req);
            ra.addFlashAttribute("success", "Đã đánh dấu xử lý xong yêu cầu của khách!");
        }
        return "redirect:/staff/support";
    }
}