package com.asm.maven_cinema.controller.admin;

import com.asm.maven_cinema.entity.Movie;
import com.asm.maven_cinema.entity.Room;
import com.asm.maven_cinema.entity.Showtime;
import com.asm.maven_cinema.repository.MovieRepository;
import com.asm.maven_cinema.repository.RoomRepository;
import com.asm.maven_cinema.repository.ShowtimeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/admin/showtimes")
public class AdminShowtimeController {

    private final ShowtimeRepository showtimeRepo;
    private final MovieRepository movieRepo;
    private final RoomRepository roomRepo;

    public AdminShowtimeController(ShowtimeRepository showtimeRepo, MovieRepository movieRepo, RoomRepository roomRepo) {
        this.showtimeRepo = showtimeRepo;
        this.movieRepo = movieRepo;
        this.roomRepo = roomRepo;
    }

    @GetMapping
    public String list(Model model) {
        List<Showtime> showtimes = showtimeRepo.findAll();
        showtimes.sort(Comparator.comparing((Showtime st) -> st.getStartTime())
                .thenComparing(st -> st.getMovie().getTitle()));

        model.addAttribute("showtimes", showtimes);
        model.addAttribute("movies", movieRepo.findAll());
        model.addAttribute("rooms", roomRepo.findAll());
        return "admin/showtimes";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("showtime", new Showtime());
        model.addAttribute("movies", movieRepo.findAll());
        model.addAttribute("rooms", roomRepo.findAll());
        model.addAttribute("isEdit", false);
        return "admin/showtime-form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Showtime st = showtimeRepo.findById(id).orElse(null);
        if (st == null) return "redirect:/admin/showtimes";
        model.addAttribute("showtime", st);
        model.addAttribute("movies", movieRepo.findAll());
        model.addAttribute("rooms", roomRepo.findAll());
        model.addAttribute("isEdit", true);
        return "admin/showtime-form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Showtime showtime, @RequestParam Long movieId, @RequestParam Long roomId, RedirectAttributes ra) {
        Movie m = movieRepo.findById(movieId).orElse(null);
        Room r = roomRepo.findById(roomId).orElse(null);
        if (m == null || r == null) return "redirect:/admin/showtimes";

        LocalDateTime newStart = showtime.getStartTime();
        LocalDateTime newEnd = newStart.plusMinutes(m.getDuration());
        
        LocalDateTime startOfDay = newStart.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = newStart.toLocalDate().atTime(LocalTime.MAX);
        List<Showtime> existingShows = showtimeRepo.findByRoomIdAndStartTimeBetween(roomId, startOfDay, endOfDay);
        
        for (Showtime s : existingShows) {
            if (showtime.getId() != null && s.getId().equals(showtime.getId())) continue;
            LocalDateTime existStart = s.getStartTime();
            LocalDateTime existEnd = existStart.plusMinutes(s.getMovie().getDuration());
            
            if (newStart.isBefore(existEnd.plusMinutes(15)) && newEnd.plusMinutes(15).isAfter(existStart)) {
                ra.addFlashAttribute("error", "Trùng lịch! " + r.getName() + " đã chiếu phim '" + s.getMovie().getTitle() + "' lúc " + existStart.toLocalTime().toString().substring(0,5));
                return showtime.getId() == null ? "redirect:/admin/showtimes/new" : "redirect:/admin/showtimes/edit/" + showtime.getId();
            }
        }
        showtime.setMovie(m); showtime.setRoom(r); showtimeRepo.save(showtime);
        ra.addFlashAttribute("success", "Đã lưu suất chiếu thành công");
        return "redirect:/admin/showtimes";
    }

    @PostMapping("/auto-generate")
    public String autoGenerate(@RequestParam Long movieId,
                               @RequestParam(required = false) Long roomId,
                               @RequestParam String startDateStr,
                               @RequestParam String endDateStr,
                               @RequestParam String startTimeStr,
                               @RequestParam String endTimeStr,
                               @RequestParam Double price,
                               @RequestParam(defaultValue = "0") Integer maxShowsPerDay, // THÊM THAM SỐ NÀY
                               RedirectAttributes ra) {
        try {
            Movie movie = movieRepo.findById(movieId).orElse(null);
            if (movie == null) return "redirect:/admin/showtimes";

            LocalDate startDate = LocalDate.parse(startDateStr);
            LocalDate endDate = LocalDate.parse(endDateStr);
            LocalTime startTime = LocalTime.parse(startTimeStr);
            LocalTime endTime = LocalTime.parse(endTimeStr);

            if (endDate.isBefore(startDate)) {
                ra.addFlashAttribute("error", "Ngày kết thúc phải sau ngày bắt đầu!");
                return "redirect:/admin/showtimes";
            }
            
            if (startTime.isAfter(endTime) || startTime.equals(endTime)) {
                 ra.addFlashAttribute("error", "Giờ mở cửa phải nhỏ hơn giờ đóng cửa!");
                 return "redirect:/admin/showtimes";
            }

            List<Room> roomsToProcess = new ArrayList<>();
            if (roomId != null) {
                Room r = roomRepo.findById(roomId).orElse(null);
                if (r != null) roomsToProcess.add(r);
            } else {
                roomsToProcess = roomRepo.findAll();
            }

            if (roomsToProcess.isEmpty()) {
                ra.addFlashAttribute("error", "Không có phòng chiếu nào hợp lệ.");
                return "redirect:/admin/showtimes";
            }

            int duration = movie.getDuration();
            int cleanupTime = 15;
            int generatedCount = 0;
            LocalDate currentDate = startDate;

            while (!currentDate.isAfter(endDate)) {
                for (Room room : roomsToProcess) {
                    LocalDateTime currentSlot = LocalDateTime.of(currentDate, startTime);
                    LocalDateTime limitTime = LocalDateTime.of(currentDate, endTime);
                    LocalDateTime startOfDay = LocalDateTime.of(currentDate, LocalTime.MIN);
                    LocalDateTime endOfDay = LocalDateTime.of(currentDate, LocalTime.MAX);
                    List<Showtime> dailyShows = showtimeRepo.findByRoomIdAndStartTimeBetween(room.getId(), startOfDay, endOfDay);
                    
                    int showsTodayForThisRoom = 0; // ĐẾM SỐ SUẤT ĐÃ TẠO TRONG NGÀY

                    while (true) {
                        // NẾU ĐÃ ĐẠT GIỚI HẠN MAX SHOWS -> DỪNG LẤP LỊCH PHÒNG NÀY HÔM NAY
                        if (maxShowsPerDay > 0 && showsTodayForThisRoom >= maxShowsPerDay) {
                            System.out.println("- Đã đạt giới hạn " + maxShowsPerDay + " suất/ngày tại phòng " + room.getName() + ". Nghỉ.");
                            break;
                        }

                        LocalDateTime movieEndTime = currentSlot.plusMinutes(duration);
                        
                        if (movieEndTime.isAfter(limitTime)) {
                            break; 
                        }

                        boolean isOverlap = false;
                        LocalDateTime nextAvailableSlot = currentSlot;

                        for (Showtime c : dailyShows) {
                            LocalDateTime cStart = c.getStartTime();
                            LocalDateTime cEnd = cStart.plusMinutes(c.getMovie().getDuration()).plusMinutes(cleanupTime);
                            
                            if (currentSlot.isBefore(cEnd) && movieEndTime.plusMinutes(cleanupTime).isAfter(cStart)) {
                                isOverlap = true;
                                if (cEnd.isAfter(nextAvailableSlot)) {
                                    nextAvailableSlot = cEnd;
                                }
                            }
                        }

                        if (!isOverlap) {
                            Showtime newSt = Showtime.builder()
                                    .movie(movie).room(room).startTime(currentSlot).price(price).build();
                            showtimeRepo.save(newSt);
                            generatedCount++;
                            showsTodayForThisRoom++;
                            dailyShows.add(newSt);
                            currentSlot = movieEndTime.plusMinutes(cleanupTime);
                        } else {
                            currentSlot = nextAvailableSlot;
                        }
                    }
                }
                currentDate = currentDate.plusDays(1);
            }
            
            if (generatedCount == 0) {
                ra.addFlashAttribute("error", "Không thể xếp suất nào! Lịch đã kín hoặc phim quá dài.");
            } else {
                ra.addFlashAttribute("success", "Đã tự động xếp thành công " + generatedCount + " suất chiếu.");
            }
            
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/showtimes";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try { showtimeRepo.deleteById(id); ra.addFlashAttribute("success", "Đã xóa suất chiếu"); }
        catch (Exception e) { ra.addFlashAttribute("error", "Không thể xóa vì đã có khách đặt vé!"); }
        return "redirect:/admin/showtimes";
    }
}