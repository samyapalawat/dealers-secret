package com.samyapalawat.dealerssecret.server;

import org.springframework.stereotype.Service;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GameService {

    private final GameRepository gameRepository;

    public GameService(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
    }

    public SavedGame saveGame(GameResult result) {
        if (result.roundsPlayed() != 10) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A completed game must have exactly 10 rounds"
            );
        }

        long id = gameRepository.save(result);

        return new SavedGame(id, result.score(), result.roundsPlayed());
    }


    public GameResult getGame(long id) {
        try {
            return gameRepository.findById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Game not found"
            );
        }
    }
}