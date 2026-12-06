package com.asm.maven_cinema.controller.admin;

import com.asm.maven_cinema.repository.TicketRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/tickets")
public class AdminTicketController {

    private final TicketRepository ticketRepository;

    public AdminTicketController(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @GetMapping
    public String listTickets(@RequestParam(required = false) String keyword, Model model) {
        if (keyword != null && !keyword.isBlank()) {
            model.addAttribute("tickets", ticketRepository.searchTickets(keyword));
            model.addAttribute("keyword", keyword);
        } else {
            model.addAttribute("tickets", ticketRepository.findAllByOrderByBookingDateDesc());
        }
        return "admin/tickets";
    }
}