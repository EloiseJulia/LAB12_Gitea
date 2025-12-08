package com.movies.controller;

import com.movies.dto.MovieDTO;
import com.movies.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
@Tag(name = "Movies", description = "Movie management endpoints")
public class MovieController {
    
    private final MovieService movieService;
    
    @GetMapping
    @Operation(summary = "Get all movies", description = "Retrieve a list of all movies")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved movies")
    public ResponseEntity<List<MovieDTO>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get movie by ID", description = "Retrieve a specific movie by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movie found"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<MovieDTO> getMovieById(
            @Parameter(description = "Movie ID") @PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovieById(id));
    }
    
    @PostMapping
    @Operation(summary = "Create a new movie", description = "Create a new movie (requires authentication)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Movie created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "409", description = "Movie already exists")
    })
    public ResponseEntity<MovieDTO> createMovie(@Valid @RequestBody MovieDTO movieDTO) {
        MovieDTO created = movieService.createMovie(movieDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update a movie", description = "Update an existing movie (requires authentication)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Movie updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<MovieDTO> updateMovie(
            @Parameter(description = "Movie ID") @PathVariable Long id,
            @Valid @RequestBody MovieDTO movieDTO) {
        return ResponseEntity.ok(movieService.updateMovie(id, movieDTO));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a movie", description = "Delete an existing movie (requires authentication)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Movie deleted"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<Void> deleteMovie(
            @Parameter(description = "Movie ID") @PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/search")
    @Operation(summary = "Search movies by title", description = "Search for movies by title (partial match)")
    public ResponseEntity<List<MovieDTO>> searchMovies(
            @Parameter(description = "Search query") @RequestParam String title) {
        return ResponseEntity.ok(movieService.searchMoviesByTitle(title));
    }
    
    @GetMapping("/director/{director}")
    @Operation(summary = "Get movies by director", description = "Retrieve movies by a specific director")
    public ResponseEntity<List<MovieDTO>> getMoviesByDirector(
            @Parameter(description = "Director name") @PathVariable String director) {
        return ResponseEntity.ok(movieService.getMoviesByDirector(director));
    }
    
    @GetMapping("/genre/{genre}")
    @Operation(summary = "Get movies by genre", description = "Retrieve movies by genre")
    public ResponseEntity<List<MovieDTO>> getMoviesByGenre(
            @Parameter(description = "Genre") @PathVariable String genre) {
        return ResponseEntity.ok(movieService.getMoviesByGenre(genre));
    }
}

