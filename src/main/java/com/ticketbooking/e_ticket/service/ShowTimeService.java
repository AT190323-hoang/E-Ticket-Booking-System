package com.ticketbooking.e_ticket.service;

import com.ticketbooking.e_ticket.dto.ShowTimeDTO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ShowTimeService {
    ShowTimeDTO getShowTimeById(UUID id);
    List<ShowTimeDTO> getShowTimesByMovie(UUID movieId);
    List<ShowTimeDTO> getShowTimesByTheater(UUID theaterId);
    List<ShowTimeDTO> getShowTimesByDateRange(UUID movieId, LocalDateTime fromDate, LocalDateTime toDate);
    List<ShowTimeDTO> getUpcomingShowTimes(UUID theaterId);
    ShowTimeDTO createShowTime(ShowTimeDTO showTimeDTO);
    ShowTimeDTO updateShowTime(UUID id, ShowTimeDTO showTimeDTO);
    void deleteShowTime(UUID id);
}
