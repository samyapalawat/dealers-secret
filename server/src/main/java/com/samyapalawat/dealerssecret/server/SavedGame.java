package com.samyapalawat.dealerssecret.server;

public record SavedGame(
    long id,
    int score,
    int roundsPlayed
) {}