package com.ticketbooking.e_ticket.service.impl;

import com.ticketbooking.e_ticket.dto.TheaterDTO;
import com.ticketbooking.e_ticket.entity.Theater;
import com.ticketbooking.e_ticket.exception.ResourceNotFoundException;
import com.ticketbooking.e_ticket.repository.TheaterRepository;
import com.ticketbooking.e_ticket.service.TheaterService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TheaterServiceImpl implements TheaterService {

    private final TheaterRepository theaterRepository;

    @Override
    @Cacheable(value = "theater", key = "#id")
    public TheaterDTO getTheaterById(UUID id) {
        log.debug("Fetching theater with id: {}", id);
        Theater theater = theaterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found with id: " + id));
        return convertToDTO(theater);
    }

    @Override
    @Cacheable(value = "activeTheaters")
    public List<TheaterDTO> getAllActiveTheaters() {
        log.debug("Fetching all active theaters");
        return theaterRepository.findByIsActiveTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TheaterDTO> getTheatersByCity(String city) {
        log.debug("Fetching theaters in city: {}", city);
        return theaterRepository.findByCity(city)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TheaterDTO> searchTheatersByName(String name) {
        log.debug("Searching theaters by name: {}", name);
        return theaterRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"theater", "activeTheaters"}, allEntries = true)
    public TheaterDTO createTheater(TheaterDTO theaterDTO) {
        log.info("Creating new theater: {}", theaterDTO.getName());
        Theater theater = Theater.builder()
                .name(theaterDTO.getName())
                .location(theaterDTO.getLocation())
                .city(theaterDTO.getCity())
                .totalScreens(theaterDTO.getTotalScreens())
                .phoneNumber(theaterDTO.getPhoneNumber())
                .address(theaterDTO.getAddress())
                .isActive(true)
                .build();
        Theater savedTheater = theaterRepository.save(theater);
        return convertToDTO(savedTheater);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"theater", "activeTheaters"}, allEntries = true)
    public TheaterDTO updateTheater(UUID id, TheaterDTO theaterDTO) {
        log.info("Updating theater with id: {}", id);
        Theater theater = theaterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found with id: " + id));

        theater.setName(theaterDTO.getName());
        theater.setLocation(theaterDTO.getLocation());
        theater.setTotalScreens(theaterDTO.getTotalScreens());
        theater.setPhoneNumber(theaterDTO.getPhoneNumber());
        theater.setAddress(theaterDTO.getAddress());

        Theater updatedTheater = theaterRepository.save(theater);
        return convertToDTO(updatedTheater);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"theater", "activeTheaters"}, allEntries = true)
    public void deleteTheater(UUID id) {
        log.info("Deleting theater with id: {}", id);
        Theater theater = theaterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found with id: " + id));
        theater.setIsActive(false);
        theaterRepository.save(theater);
    }

    private TheaterDTO convertToDTO(Theater theater) {
        return TheaterDTO.builder()
                .id(theater.getId())
                .name(theater.getName())
                .location(theater.getLocation())
                .city(theater.getCity())
                .totalScreens(theater.getTotalScreens())
                .phoneNumber(theater.getPhoneNumber())
                .address(theater.getAddress())
                .isActive(theater.getIsActive())
                .build();
    }
}
