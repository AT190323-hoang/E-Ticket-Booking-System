package com.ticketbooking.e_ticket.service;

import com.ticketbooking.e_ticket.dto.MovieDTO;
import java.util.List;
import java.util.UUID;

public interface MovieService {
    MovieDTO getMovieById(UUID id);
    List<MovieDTO> getAllActiveMovies();
    List<MovieDTO> searchMoviesByTitle(String title);
    List<MovieDTO> searchMoviesByGenre(String genre);
    MovieDTO createMovie(MovieDTO movieDTO);
    MovieDTO updateMovie(UUID id, MovieDTO movieDTO);
    void deleteMovie(UUID id);
    List<MovieDTO> getTopRatedMovies(Double minRating);
    Double updateMovieRating(UUID movieId);
}
