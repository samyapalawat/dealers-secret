package com.samyapalawat.dealerssecret.server;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestController
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/api/games")
    public ResponseEntity<SavedGame> createGame(@RequestBody GameResult result) {
        SavedGame savedGame = gameService.saveGame(result);
        return new ResponseEntity<>(savedGame, HttpStatus.CREATED);
    }

    @GetMapping("/api/games/{id}")
    public ResponseEntity<GameResult> getGame(@PathVariable long id) {
        GameResult game = gameService.getGame(id);
        return new ResponseEntity<>(game, HttpStatus.OK);
    }
}