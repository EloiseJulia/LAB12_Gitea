package com.movies.controller;

import com.movies.model.Movie;
import com.movies.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
@Tag(name = "Movies", description = "Movie management endpoints")
public class MovieController {
    
    @Autowired
    private MovieService movieService;

    @GetMapping
    @Operation(summary = "Get all movies", description = "Returns a list of all movies")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list of movies")
    public ResponseEntity<List<Movie>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get movie by ID", description = "Returns a single movie by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved movie"),
        @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<Movie> getMovieById(
            @Parameter(description = "ID of the movie to be obtained") @PathVariable Long id) {
        return movieService.getMovieById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create a new movie", description = "Creates a new movie and returns it")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Movie successfully created"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<Movie> createMovie(@Valid @RequestBody Movie movie) {
        Movie createdMovie = movieService.createMovie(movie);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMovie);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a movie", description = "Updates an existing movie")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Movie successfully updated"),
        @ApiResponse(responseCode = "404", description = "Movie not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<Movie> updateMovie(
            @Parameter(description = "ID of the movie to be updated") @PathVariable Long id,
            @Valid @RequestBody Movie movie) {
        try {
            Movie updatedMovie = movieService.updateMovie(id, movie);
            return ResponseEntity.ok(updatedMovie);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a movie", description = "Deletes a movie by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Movie successfully deleted"),
        @ApiResponse(responseCode = "404", description = "Movie not found")
    })
    public ResponseEntity<Void> deleteMovie(
            @Parameter(description = "ID of the movie to be deleted") @PathVariable Long id) {
        try {
            movieService.deleteMovie(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/search/title")
    @Operation(summary = "Search movies by title", description = "Returns movies containing the specified title")
    public ResponseEntity<List<Movie>> searchByTitle(
            @Parameter(description = "Title to search for") @RequestParam String title) {
        return ResponseEntity.ok(movieService.searchMoviesByTitle(title));
    }

    @GetMapping("/search/director")
    @Operation(summary = "Search movies by director", description = "Returns movies by the specified director")
    public ResponseEntity<List<Movie>> searchByDirector(
            @Parameter(description = "Director name to search for") @RequestParam String director) {
        return ResponseEntity.ok(movieService.searchMoviesByDirector(director));
    }

    @GetMapping("/search/keyword")
    @Operation(summary = "Search movies by keyword", description = "Returns movies matching the keyword in title or director")
    public ResponseEntity<List<Movie>> searchByKeyword(
            @Parameter(description = "Keyword to search for") @RequestParam String keyword) {
        return ResponseEntity.ok(movieService.searchMoviesByKeyword(keyword));
    }

    @GetMapping("/year-range")
    @Operation(summary = "Get movies by year range", description = "Returns movies released between the specified years")
    public ResponseEntity<List<Movie>> getMoviesByYearRange(
            @Parameter(description = "Start year (inclusive)") @RequestParam Integer startYear,
            @Parameter(description = "End year (inclusive)") @RequestParam Integer endYear) {
        try {
            return ResponseEntity.ok(movieService.getMoviesByYearRange(startYear, endYear));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}
