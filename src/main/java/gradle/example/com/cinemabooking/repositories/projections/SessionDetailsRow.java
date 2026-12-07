package gradle.example.com.cinemabooking.repositories.projections;

import gradle.example.com.cinemabooking.models.Hall;
import gradle.example.com.cinemabooking.models.Movie;
import gradle.example.com.cinemabooking.models.MovieSession;

public record SessionDetailsRow(MovieSession session, Movie movie, Hall hall) {}
