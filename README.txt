THE DEALER'S SECRET

    How to Run:

        Compile using: javac *.java

        Run using: java GameController

        The game will open in a separate Java Swing window.

    How to Play:

        Click two cards to swap their positions.

        Click Submit Hand to see the dealer's sorted order and your score.

        Use Next Round to continue or History to review previous rounds.

        Guess the dealer's suit order and parity rule using Guess Rule.

        The game has 10 rounds. A final guess is required after round 10.

    Card Values and Sorting Rules:

        A = 1, J = 11, Q = 12, K = 13.

        The dealer has a hidden suit order and parity rule that stay the same throughout the game.

        Cards are sorted by suit priority first, then parity within each suit, then rank.

        Even First: Even-ranked cards (2, 4, 6, 8, 10, 12) come before odd-ranked cards (A, 3, 5, 7, 9, J, K).

        Odd First: Odd-ranked cards come before even-ranked cards.

        None: Parity is ignored, and cards are sorted by rank.

        Ranks are always arranged in ascending order within their parity group. (A -> K)

Data Structure and Sorting:
The game uses a custom binary min-heap priority queue in Sorter.java to perform heap-based priority-queue sorting.



SOURCES:

Source 1: https://docs.oracle.com/javase/tutorial/collections/interfaces/list.html?
Source 2: https://stackoverflow.com/questions/17997270/how-can-i-randomise-a-certain-number-of-enum-values-without-receiving-duplicates?
Source 3: https://stackoverflow.com/questions/1972392/pick-a-random-value-from-an-enum/34368790?
Source 4: https://docs.oracle.com/javase/8/docs/api/java/lang/Boolean.html
Source 5: https://stackoverflow.com/questions/39557701/shuffle-a-deck-of-cards-in-java 