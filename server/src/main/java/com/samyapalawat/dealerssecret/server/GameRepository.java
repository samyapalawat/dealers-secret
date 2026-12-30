package com.samyapalawat.dealerssecret.server;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.sql.PreparedStatement;
import java.sql.Statement;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.jdbc.support.GeneratedKeyHolder;

@Repository
public class GameRepository {

    private final JdbcTemplate jdbcTemplate;

    public GameRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long save(GameResult result) {
        String sql = """
            INSERT INTO games (score, rounds_played)
            VALUES (?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                sql,
                Statement.RETURN_GENERATED_KEYS
            );

            statement.setInt(1, result.score());
            statement.setInt(2, result.roundsPlayed());

            return statement;
        }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    public GameResult findById(long id) {
        String sql = """
            SELECT score, rounds_played
            FROM games
            WHERE id = ?
            """;

        return jdbcTemplate.queryForObject(
            sql,
            (rs, rowNum) -> new GameResult(
                rs.getInt("score"),
                rs.getInt("rounds_played")
            ),
            id
        );
    }
}