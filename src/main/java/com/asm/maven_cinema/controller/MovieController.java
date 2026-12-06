package com.asm.maven_cinema.controller;

import com.asm.maven_cinema.entity.Movie;
import com.asm.maven_cinema.entity.Room;
import com.asm.maven_cinema.entity.Showtime;
import com.asm.maven_cinema.repository.MovieRepository;
import com.asm.maven_cinema.repository.ShowtimeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/movies")
public class MovieController {

    private final MovieRepository movieRepository;
    private final ShowtimeRepository showtimeRepository;

    public MovieController(MovieRepository movieRepository, ShowtimeRepository showtimeRepository) {
        this.movieRepository = movieRepository;
        this.showtimeRepository = showtimeRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        List<Movie> movies;
        if (keyword != null && !keyword.isBlank()) {
            movies = movieRepository.findByTitleContainingIgnoreCase(keyword);
        } else {
            movies = movieRepository.findAll();
        }
        model.addAttribute("movies", movies);
        model.addAttribute("keyword", keyword);
        return "customer/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Movie movie = movieRepository.findById(id).orElse(null);
        if (movie == null) return "redirect:/movies";
        
        List<Showtime> showtimes = showtimeRepository.findByMovieIdAndStartTimeAfterOrderByStartTimeAsc(id, LocalDateTime.now());
        
        // Cấu trúc: Map<Ngày, Map<Phòng, List<Giờ chiếu>>>
        Map<LocalDate, Map<Room, List<Showtime>>> schedule = new LinkedHashMap<>();
        for (Showtime st : showtimes) {
            LocalDate date = st.getStartTime().toLocalDate();
            Room room = st.getRoom();
            schedule.putIfAbsent(date, new LinkedHashMap<>());
            schedule.get(date).putIfAbsent(room, new ArrayList<>());
            schedule.get(date).get(room).add(st);
        }

        model.addAttribute("movie", movie);
        model.addAttribute("schedule", schedule);
        // Lấy ngày gần nhất để mặc định hiển thị
        model.addAttribute("firstDate", schedule.isEmpty() ? null : schedule.keySet().iterator().next());
        return "customer/detail";
    }
}