package com.ticketbooking.e_ticket.service.impl;

import com.ticketbooking.e_ticket.dto.ShowTimeDTO;
import com.ticketbooking.e_ticket.entity.ShowTime;
import com.ticketbooking.e_ticket.entity.Movie;
import com.ticketbooking.e_ticket.entity.Theater;
import com.ticketbooking.e_ticket.exception.ResourceNotFoundException;
import com.ticketbooking.e_ticket.repository.ShowTimeRepository;
import com.ticketbooking.e_ticket.repository.MovieRepository;
import com.ticketbooking.e_ticket.repository.TheaterRepository;
import com.ticketbooking.e_ticket.service.ShowTimeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShowTimeServiceImpl implements ShowTimeService {

    private final ShowTimeRepository showTimeRepository;
    private final MovieRepository movieRepository;
    private final TheaterRepository theaterRepository;

    @Override
    @Cacheable(value = "showtime", key = "#id")
        public ShowTimeDTO getShowTimeById(UUID id) {
        log.debug("Fetching showtime with id: {}", id);
        ShowTime showTime = showTimeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShowTime not found with id: " + id));
        return convertToDTO(showTime);
    }

    @Override
        public List<ShowTimeDTO> getShowTimesByMovie(UUID movieId) {
        log.debug("Fetching showtimes for movie: {}", movieId);
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
        return showTimeRepository.findByMovie(movie)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
        public List<ShowTimeDTO> getShowTimesByTheater(UUID theaterId) {
        log.debug("Fetching showtimes for theater: {}", theaterId);
        Theater theater = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found with id: " + theaterId));
        return showTimeRepository.findByTheater(theater)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
        public List<ShowTimeDTO> getShowTimesByDateRange(UUID movieId, LocalDateTime fromDate, LocalDateTime toDate) {
        log.debug("Fetching showtimes for movie {} between {} and {}", movieId, fromDate, toDate);
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
        return showTimeRepository.findShowTimesByMovieAndDateRange(movie, fromDate, toDate)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
        public List<ShowTimeDTO> getUpcomingShowTimes(UUID theaterId) {
        log.debug("Fetching upcoming showtimes for theater: {}", theaterId);
        Theater theater = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found with id: " + theaterId));
        return showTimeRepository.findUpcomingShowTimes(theater, LocalDateTime.now())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"showtime"}, allEntries = true)
    public ShowTimeDTO createShowTime(ShowTimeDTO showTimeDTO) {
        log.info("Creating new showtime for movie {} at theater {}", 
                 showTimeDTO.getMovie().getId(), showTimeDTO.getTheater().getId());

        Movie movie = movieRepository.findById(showTimeDTO.getMovie().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found"));
        Theater theater = theaterRepository.findById(showTimeDTO.getTheater().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found"));

        ShowTime showTime = ShowTime.builder()
                .movie(movie)
                .theater(theater)
                .screenNumber(showTimeDTO.getScreenNumber())
                .showDateTime(showTimeDTO.getShowDateTime())
                .ticketPrice(showTimeDTO.getTicketPrice())
                .totalSeats(showTimeDTO.getTotalSeats())
                .availableSeats(showTimeDTO.getTotalSeats())
                .isActive(true)
                .build();

        ShowTime savedShowTime = showTimeRepository.save(showTime);
        return convertToDTO(savedShowTime);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"showtime"}, allEntries = true)
        public ShowTimeDTO updateShowTime(UUID id, ShowTimeDTO showTimeDTO) {
        log.info("Updating showtime with id: {}", id);
        ShowTime showTime = showTimeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShowTime not found with id: " + id));

        showTime.setTicketPrice(showTimeDTO.getTicketPrice());
        showTime.setAvailableSeats(showTimeDTO.getAvailableSeats());

        ShowTime updatedShowTime = showTimeRepository.save(showTime);
        return convertToDTO(updatedShowTime);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"showtime"}, allEntries = true)
        public void deleteShowTime(UUID id) {
        log.info("Deleting showtime with id: {}", id);
        ShowTime showTime = showTimeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ShowTime not found with id: " + id));
        showTime.setIsActive(false);
        showTimeRepository.save(showTime);
    }

    private ShowTimeDTO convertToDTO(ShowTime showTime) {
        return ShowTimeDTO.builder()
                .id(showTime.getId())
                .screenNumber(showTime.getScreenNumber())
                .showDateTime(showTime.getShowDateTime())
                .ticketPrice(showTime.getTicketPrice())
                .totalSeats(showTime.getTotalSeats())
                .availableSeats(showTime.getAvailableSeats())
                .isActive(showTime.getIsActive())
                .build();
    }
}
