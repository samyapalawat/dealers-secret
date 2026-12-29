
# The Dealer's Secret

A Java desktop card game where players use logical deduction to uncover a hidden sorting rule.

## Overview

The dealer follows a secret rule based on three properties:

- **Suit priority:** The order in which suits are ranked.
- **Parity:** Whether even or odd card ranks come first, or neither.
- **Rank:** The numerical value of each card.

Players rearrange five-card hands, compare their arrangements with the dealer's, and use feedback to infer the rule.

## Gameplay

The game consists of 10 rounds.

1. Receive a hand of five cards.
2. Rearrange the cards by swapping positions.
3. Submit the arrangement to see how it compares with the dealer's.
4. Use the feedback and previous rounds to deduce the hidden rule.
5. Submit a final rule guess to end the game.

The first six rounds award up to 10 ordering points each. Correct rule guesses award a bonus that decreases as the game progresses.

## Technical Highlights

- **Java 21** with a Swing desktop interface
- Custom **array-backed min-heap** for sorting cards
- Comparator-based ordering using suit, parity, and rank
- Pairwise comparison scoring
- Session state management and round history
- JUnit 5 automated tests
- Maven build system

## Project Structure

```text
dealers-secret/
├── game/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/samyapalawat/dealerssecret/
│       │   ├── domain/
│       │   └── desktop/
│       └── test/java/com/samyapalawat/dealerssecret/domain/
└── README.md
```

## Build and Test

Requirements: Java 21 and Maven.

From the `game` directory:

```bash
mvn clean verify
```

This compiles the application and runs its automated tests.

## Design

The application separates game rules from presentation.

The `domain` package handles cards, decks, sorting, scoring, and game progression. The `desktop` package implements the Swing interface.

The custom min-heap demonstrates how a priority queue can be implemented using an array-backed structure rather than relying on Java's built-in `PriorityQueue`.

## Future Improvements

Potential extensions include animations, additional visual feedback, and expanded gameplay customization.
