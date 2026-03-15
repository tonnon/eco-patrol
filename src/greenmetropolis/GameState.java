package greenmetropolis;

/**
 * GameState – Enum representing the possible states of the game.
 */
public enum GameState {
    PLAYING,    // game is running normally
    GAME_OVER,  // pollution reached 100 %
    WIN         // player reached score target
}
