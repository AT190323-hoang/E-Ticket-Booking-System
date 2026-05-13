package com.ticketbooking.e_ticket.service;

import com.ticketbooking.e_ticket.dto.TheaterDTO;
import java.util.List;
import java.util.UUID;

public interface TheaterService {
    TheaterDTO getTheaterById(UUID id);
    List<TheaterDTO> getAllActiveTheaters();
    List<TheaterDTO> getTheatersByCity(String city);
    List<TheaterDTO> searchTheatersByName(String name);
    TheaterDTO createTheater(TheaterDTO theaterDTO);
    TheaterDTO updateTheater(UUID id, TheaterDTO theaterDTO);
    void deleteTheater(UUID id);
}
