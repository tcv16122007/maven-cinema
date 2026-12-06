package com.asm.maven_cinema.controller;

import com.asm.maven_cinema.dto.SeatDto;
import com.asm.maven_cinema.entity.*;
import com.asm.maven_cinema.enums.TicketStatus;
import com.asm.maven_cinema.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
public class BookingController {

    private final ShowtimeRepository showtimeRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public BookingController(ShowtimeRepository showtimeRepository, TicketRepository ticketRepository, UserRepository userRepository) {
        this.showtimeRepository = showtimeRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/booking/{showtimeId}")
    public String seatSelection(@PathVariable Long showtimeId, Model model) {
        Showtime st = showtimeRepository.findById(showtimeId).orElse(null);
        if (st == null) return "redirect:/movies";

        int capacity = st.getRoom().getCapacity();
        int cols = 8;
        int rows = (int) Math.ceil((double) capacity / cols);
        
        List<SeatDto> seats = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            char rowChar = (char) ('A' + r);
            String type;
            double price;
            
            // Logic: 2 hàng cuối là Couple, 3 hàng kề cuối là VIP, còn lại là Normal
            if (r >= rows - 2) {
                type = "COUPLE";
                price = st.getPrice() * 2 + 40000;
            } else if (r >= rows - 5) {
                type = "VIP";
                price = st.getPrice() + 20000;
            } else {
                type = "NORMAL";
                price = st.getPrice();
            }
            
            if ("COUPLE".equals(type)) {
                for (int c = 1; c <= cols; c += 2) {
                    seats.add(new SeatDto(rowChar + "" + c + "-" + (c+1), type, price));
                }
            } else {
                for (int c = 1; c <= cols; c++) {
                    seats.add(new SeatDto(rowChar + "" + c, type, price));
                }
            }
        }

        List<String> bookedSeats = ticketRepository
                .findByShowtimeIdAndStatusNot(showtimeId, TicketStatus.CANCELLED)
                .stream().map(t -> t.getSeatNumber()).toList();

        model.addAttribute("showtime", st);
        model.addAttribute("seats", seats);
        model.addAttribute("bookedSeats", bookedSeats);
        model.addAttribute("cols", cols);
        return "customer/booking";
    }

    @PostMapping("/booking")
    public String confirmBooking(@RequestParam Long showtimeId, @RequestParam String seats, Authentication auth, RedirectAttributes ra) {
        Showtime st = showtimeRepository.findById(showtimeId).orElse(null);
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        if (st == null || user == null) {
            ra.addFlashAttribute("error", "Không tìm thấy thông tin");
            return "redirect:/movies";
        }

        String[] seatArr = seats.split(",");
        
        for (String seat : seatArr) {
            if (ticketRepository.existsByShowtimeIdAndSeatNumberAndStatusNot(showtimeId, seat.trim(), TicketStatus.CANCELLED)) {
                ra.addFlashAttribute("error", "Ghế " + seat + " đã có người nhanh tay đặt trước!");
                return "redirect:/booking/" + showtimeId;
            }
        }

        String groupId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        for (String seatStr : seatArr) {
            String seatCode = seatStr.trim();
            char rowChar = seatCode.charAt(0);
            double basePrice = st.getPrice();
            double finalPrice = basePrice;
            
            int capacity = st.getRoom().getCapacity();
            int cols = 8;
            int totalRows = (int) Math.ceil((double) capacity / cols);
            int row = rowChar - 'A';

            if (seatCode.contains("-")) {
                finalPrice = basePrice * 2 + 40000;
            } else if (row >= totalRows - 5) {
                finalPrice = basePrice + 20000;
            }

            Ticket t = Ticket.builder()
                    .user(user)
                    .showtime(st)
                    .seatNumber(seatCode)
                    .totalPrice(finalPrice)
                    .status(TicketStatus.PENDING)
                    .bookingGroupId(groupId)
                    .build();
            ticketRepository.save(t);
        }

        return "redirect:/booking/payment/" + groupId;
    }

    @GetMapping("/booking/payment/{groupId}")
    public String paymentPage(@PathVariable String groupId, Model model) {
        List<Ticket> tickets = ticketRepository.findByBookingGroupId(groupId);
        if (tickets.isEmpty()) return "redirect:/movies";
        
        double total = tickets.stream().mapToDouble(t -> t.getTotalPrice()).sum();
        String qrUrl = "https://img.vietqr.io/image/970422-123456789-compact2.png?amount=" + (long)total 
                     + "&addInfo=RAVEN " + groupId + "&accountName=RAVEN%20CINEMA";
                     
        model.addAttribute("tickets", tickets);
        model.addAttribute("total", total);
        model.addAttribute("groupId", groupId);
        model.addAttribute("qrUrl", qrUrl);
        return "customer/payment";
    }

    @PostMapping("/booking/payment/confirm/{groupId}")
    public String confirmPayment(@PathVariable String groupId, RedirectAttributes ra) {
        List<Ticket> tickets = ticketRepository.findByBookingGroupId(groupId);
        for (Ticket t : tickets) {
            if (t.getStatus() == TicketStatus.PENDING) {
                t.setStatus(TicketStatus.PAID);
                ticketRepository.save(t);
            }
        }
        ra.addFlashAttribute("success", "Thanh toán thành công! Mã đơn: " + groupId);
        return "redirect:/bookings";
    }

    @GetMapping("/bookings")
    public String history(Authentication auth, Model model) {
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        if (user != null) {
            model.addAttribute("tickets", ticketRepository.findByUserIdOrderByBookingDateDesc(user.getId()));
        }
        return "customer/history";
    }

    @PostMapping("/bookings/cancel/{id}")
    public String cancel(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        Ticket t = ticketRepository.findById(id).orElse(null);
        User user = userRepository.findByUsername(auth.getName()).orElse(null);
        
        if (t != null && user != null && t.getUser().getId().equals(user.getId())) {
            if (t.getStatus() == TicketStatus.PAID) {
                if (t.getShowtime().getStartTime().isBefore(java.time.LocalDateTime.now())) {
                    ra.addFlashAttribute("error", "Suất chiếu đã bắt đầu, không thể hủy vé!");
                } else {
                    t.setStatus(TicketStatus.CANCELLED);
                    ticketRepository.save(t);
                    ra.addFlashAttribute("success", "Đã gửi yêu cầu hủy vé. Vui lòng đến quầy để nhận hoàn tiền!");
                }
            } else if (t.getStatus() == TicketStatus.CHECKED_IN) {
                ra.addFlashAttribute("error", "Vé đã được check-in vào rạp, không thể hủy!");
            } else {
                ra.addFlashAttribute("error", "Không thể hủy vé này!");
            }
        }
        return "redirect:/bookings";
    }
}