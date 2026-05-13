package com.ticketbooking.e_ticket.repository;

import com.ticketbooking.e_ticket.entity.ShowTime;
import com.ticketbooking.e_ticket.entity.Movie;
import com.ticketbooking.e_ticket.entity.Theater;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface ShowTimeRepository extends JpaRepository<ShowTime, UUID> {
    List<ShowTime> findByMovie(Movie movie);
    List<ShowTime> findByTheater(Theater theater);
    List<ShowTime> findByIsActiveTrue();
    
    @Query("SELECT st FROM ShowTime st WHERE st.movie = :movie AND st.showDateTime >= :fromDateTime AND st.showDateTime <= :toDateTime")
    List<ShowTime> findShowTimesByMovieAndDateRange(Movie movie, LocalDateTime fromDateTime, LocalDateTime toDateTime);
    
    @Query("SELECT st FROM ShowTime st WHERE st.theater = :theater AND st.showDateTime >= :fromDateTime")
    List<ShowTime> findUpcomingShowTimes(Theater theater, LocalDateTime fromDateTime);
}
