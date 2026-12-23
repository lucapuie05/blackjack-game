public interface GameUI {

    // In the card methods, score is the total of the visible cards in that hand

    void start();

    String askName();

    void greetPlayer(String name);

    void showRound(int count);

    void showPlayerCard(Card card, int score);

    void showDealerFirstCard(Card card, int score);

    void showDealerSecondCard(Card card, int score);

    // Only the window shows this step
    default void showDealerMustDraw(int score){
    }

    void showDealerDraws(Card card, int score);

    void showScore(int score);

    // Returns "hit" or "stand"
    String askHitOrStand();

    void errorInputAskCard();

    void showBlackjackResult(String message);

    void showPlayerBust(int score);

    void dealerBust(int score);

    // flag is "Player", "Dealer" or "Draw"
    void showWinner(String flag, int playerScore, int dealerScore);

    void showStatistics(GameStatistics stats);

    // Returns "yes" or "no"
    String askPlayer();

    void errorInputAskGame();

    void showGoodbye(String name);
}
