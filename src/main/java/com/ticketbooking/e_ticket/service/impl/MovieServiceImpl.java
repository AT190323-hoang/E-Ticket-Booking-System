package com.ticketbooking.e_ticket.service.impl;

import com.ticketbooking.e_ticket.dto.MovieDTO;
import com.ticketbooking.e_ticket.entity.Movie;
import com.ticketbooking.e_ticket.exception.ResourceNotFoundException;
import com.ticketbooking.e_ticket.repository.MovieRepository;
import com.ticketbooking.e_ticket.service.MovieService;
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
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;

    @Override
    @Cacheable(value = "movie", key = "#id")
    public MovieDTO getMovieById(UUID id) {
        log.debug("Fetching movie with id: {}", id);
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        return convertToDTO(movie);
    }

    @Override
    @Cacheable(value = "activeMovies")
    public List<MovieDTO> getAllActiveMovies() {
        log.debug("Fetching all active movies");
        return movieRepository.findByIsActiveTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MovieDTO> searchMoviesByTitle(String title) {
        log.debug("Searching movies by title: {}", title);
        return movieRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MovieDTO> searchMoviesByGenre(String genre) {
        log.debug("Searching movies by genre: {}", genre);
        return movieRepository.findByGenreContainingIgnoreCase(genre)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"movie", "activeMovies"}, allEntries = true)
    public MovieDTO createMovie(MovieDTO movieDTO) {
        log.info("Creating new movie: {}", movieDTO.getTitle());
        Movie movie = Movie.builder()
                .title(movieDTO.getTitle())
                .description(movieDTO.getDescription())
                .directorName(movieDTO.getDirectorName())
                .genre(movieDTO.getGenre())
                .durationMinutes(movieDTO.getDurationMinutes())
                .releaseDate(movieDTO.getReleaseDate())
                .posterUrl(movieDTO.getPosterUrl())
                .isActive(true)
                .build();
        Movie savedMovie = movieRepository.save(movie);
        return convertToDTO(savedMovie);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"movie", "activeMovies"}, allEntries = true)
    public MovieDTO updateMovie(UUID id, MovieDTO movieDTO) {
        log.info("Updating movie with id: {}", id);
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));

        movie.setTitle(movieDTO.getTitle());
        movie.setDescription(movieDTO.getDescription());
        movie.setDirectorName(movieDTO.getDirectorName());
        movie.setGenre(movieDTO.getGenre());
        movie.setDurationMinutes(movieDTO.getDurationMinutes());
        movie.setPosterUrl(movieDTO.getPosterUrl());

        Movie updatedMovie = movieRepository.save(movie);
        return convertToDTO(updatedMovie);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"movie", "activeMovies"}, allEntries = true)
    public void deleteMovie(UUID id) {
        log.info("Deleting movie with id: {}", id);
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + id));
        movie.setIsActive(false);
        movieRepository.save(movie);
    }

    @Override
    public List<MovieDTO> getTopRatedMovies(Double minRating) {
        log.debug("Fetching top rated movies with rating >= {}", minRating);
        return movieRepository.findTopRatedMovies(minRating)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Double updateMovieRating(UUID movieId) {
        log.info("Updating rating for movie with id: {}", movieId);
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movieId));
        // Rating update logic will be called from ReviewService
        return movie.getRating();
    }

    private MovieDTO convertToDTO(Movie movie) {
        return MovieDTO.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .description(movie.getDescription())
                .directorName(movie.getDirectorName())
                .genre(movie.getGenre())
                .durationMinutes(movie.getDurationMinutes())
                .releaseDate(movie.getReleaseDate())
                .posterUrl(movie.getPosterUrl())
                .rating(movie.getRating())
                .isActive(movie.getIsActive())
                .build();
    }
}
