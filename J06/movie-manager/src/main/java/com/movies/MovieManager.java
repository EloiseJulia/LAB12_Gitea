package com.movies;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MovieManager {
    public static void main(String[] args) {
        List<Movie> movies = Arrays.asList(
                new Movie("Amélie", "Jean-Pierre Jeunet", 2001, 8.3),
                new Movie("La Haine", "Mathieu Kassovitz", 1995, 8.1),
                new Movie("Intouchables", "Olivier Nakache", 2011, 8.5),
                new Movie("Le Prénom", "Alexandre de La Patellière", 2012, 7.3),
                new Movie("Les Choristes", "Christophe Barratier", 2004, 7.9),
                new Movie("Le Dîner de Cons", "Francis Veber", 1998, 7.7),
                new Movie("La Vie en Rose", "Olivier Dahan", 2007, 7.6),
                new Movie("Les Misérables", "Ladj Ly", 2019, 7.5));

        System.out.println("=== ALL MOVIES ===");
        movies.forEach(movie -> System.out.println(movie.toString()));
        System.out.println();

        System.out.println("=== HIGH-RATED MOVIES (Rating >= 8.0) ===");
        movies.stream()
                .filter(movie -> movie.getRating() >= 8.0)
                .forEach(movie -> System.out.println(movie.toString()));
        System.out.println();

        System.out.println("=== MOVIES FROM 2000 ONWARDS ===");
        movies.stream()
                .filter(movie -> movie.getYear() >= 2000)
                .map(Movie::getTitle)
                .forEach(movie -> System.out.println(movie.toString()));
        System.out.println();

        System.out.println("=== MOVIES SORTED BY RATING (HIGHEST FIRST) ===");
        movies.stream()
                .sorted((m1, m2) -> Double.compare(m2.getRating(), m1.getRating()))
                .forEach(movie -> System.out.println(movie.toString()));
        System.out.println();

        System.out.println("=== RECENT HIGH-RATED MOVIES (After 2010, Rating >= 8.0) ===");
        List<Movie> recentHighRated = movies.stream()
                .filter(movie -> movie.getYear() > 2010 && movie.getRating() >= 8.0)
                .collect(Collectors.toList());
        System.out.println("Found " + recentHighRated.size() + " recent high-rated movie(s):");
        recentHighRated.forEach(movie -> System.out.println(movie));
        System.out.println();

        System.out.println("=== MOVIES BY JEAN-PIERRE JEUNET ===");
        long count = movies.stream()
                .filter(movie -> movie.getDirector().equals("Jean-Pierre Jeunet"))
                .count();
        System.out.println("Number of movies: " + count);
        movies.stream()
                .filter(movie -> movie.getDirector().equals("Jean-Pierre Jeunet"))
                .map(Movie::getTitle)
                .forEach(title -> System.out.println(title));
        System.out.println();

        System.out.println("=== AVERAGE RATING ===");
        double averageRating = movies.stream()
                .mapToDouble(Movie::getRating)
                .average()
                .orElse(0.0);
        System.out.println("Average rating: " + String.format("%.2f", averageRating));
    }
}
