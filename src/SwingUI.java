import javax.swing.*;
import java.awt.*;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

// The game runs on its own thread and waits here for button clicks.
// Everything that touches the window runs on Swing's event thread.
public class SwingUI implements GameUI {

    private static final int DEFAULT_PAUSE = 700;

    private static final Color TABLE = new Color(0x0E3B22);
    private static final Color GOLD = new Color(0xF2C14E);

    private final BlockingQueue<String> answers = new LinkedBlockingQueue<>();
    private final int pauseMillis;

    private JLabel statistics;
    private JLabel message;
    private HandPanel dealerHand;
    private HandPanel playerHand;
    private JButton hitButton;
    private JButton stayButton;
    private JButton newRoundButton;

    public SwingUI(){
        this(DEFAULT_PAUSE);
    }

    // pauseMillis is how long each card stays on screen before the next step
    public SwingUI(int pauseMillis){
        this.pauseMillis = pauseMillis;
        runOnEventThread(this::createWindow);
    }

    @Override
    public void start(){
        // The window is already open
    }

    @Override
    public String askName(){
        // The window calls the player "You", so there is nothing to ask
        return "You";
    }

    @Override
    public void greetPlayer(String name){
        // Cards are dealt right away
    }

    @Override
    public void showRound(int count){
        runOnEventThread(() -> {
            dealerHand.clear();
            playerHand.clear();
            setActiveHand(null);
            setMessage("Dealing the cards", Color.WHITE);
        });
        pause();
    }

    @Override
    public void showPlayerCard(Card card, int score){
        runOnEventThread(() -> {
            playerHand.addCard(card, score);
            setMessage("You drew " + CardView.shortName(card), Color.WHITE);
        });
        pause();
    }

    @Override
    public void showDealerFirstCard(Card card, int score){
        runOnEventThread(() -> {
            dealerHand.addCard(card, score);
            dealerHand.addHiddenCard();
            setMessage("Dealer shows " + CardView.shortName(card), Color.WHITE);
        });
        pause();
    }

    @Override
    public void showDealerSecondCard(Card card, int score){
        runOnEventThread(() -> {
            setActiveHand(dealerHand);
            dealerHand.revealCard(card, score);
            setMessage("Dealer reveals " + CardView.shortName(card), Color.WHITE);
        });
        pause();
    }

    @Override
    public void showDealerMustDraw(int score){
        runOnEventThread(() -> setMessage("Dealer has " + score + " and must draw", Color.WHITE));
        pause();
    }

    @Override
    public void showDealerDraws(Card card, int score){
        runOnEventThread(() -> {
            dealerHand.addCard(card, score);
            setMessage("Dealer drew " + CardView.shortName(card), Color.WHITE);
        });
        pause();
    }

    @Override
    public void showScore(int score){
        // Both totals are always visible next to the cards
    }

    @Override
    public String askHitOrStand(){
        runOnEventThread(() -> {
            setActiveHand(playerHand);
            setMessage("Your turn: Hit or Stay?", Color.WHITE);
        });
        return waitForClick(hitButton, stayButton);
    }

    @Override
    public void errorInputAskCard(){
        // Buttons only give valid answers
    }

    @Override
    public void showBlackjackResult(String text){
        showResult(text);
    }

    @Override
    public void showPlayerBust(int score){
        showResult("Bust! You went over 21 with " + score);
    }

    @Override
    public void dealerBust(int score){
        showResult("You won! Dealer went over 21 with " + score);
    }

    @Override
    public void showWinner(String flag, int playerScore, int dealerScore){
        if(flag.equals("Player")){
            showResult("You won! " + playerScore + " against " + dealerScore);
        }else if(flag.equals("Dealer")){
            showResult("You lost! " + playerScore + " against " + dealerScore);
        }else{
            showResult("Draw! You both have " + playerScore);
        }
    }

    @Override
    public void showStatistics(GameStatistics stats){
        runOnEventThread(() -> statistics.setText(
                statisticsText(stats.getWins(), stats.getDraws(), stats.getLosses())));
    }

    @Override
    public String askPlayer(){
        return waitForClick(newRoundButton);
    }

    @Override
    public void errorInputAskGame(){
        // Buttons only give valid answers
    }

    @Override
    public void showGoodbye(String name){
        // Exit Game closes the window directly
    }


    //HELPER METHODS


    private void createWindow(){
        statistics = createLabel(statisticsText(0, 0, 0), Font.PLAIN, 16);
        message = createLabel(" ", Font.BOLD, 23);
        message.setPreferredSize(new Dimension(480, 80));

        dealerHand = new HandPanel("Dealer");
        playerHand = new HandPanel("You");

        JPanel table = new JPanel(new BorderLayout());
        table.setOpaque(false);
        table.add(dealerHand, BorderLayout.NORTH);
        table.add(message, BorderLayout.CENTER);
        table.add(playerHand, BorderLayout.SOUTH);

        hitButton = createAnswerButton("Hit", "hit");
        stayButton = createAnswerButton("Stay", "stand");
        newRoundButton = createAnswerButton("New Round", "yes");
        JButton exitButton = new TableButton("Exit Game");
        exitButton.addActionListener(e -> System.exit(0));
        // Otherwise pressing Space while cards are dealt could close the game
        exitButton.setFocusable(false);

        JPanel buttons = new JPanel(new GridLayout(1, 4, 11, 0));
        buttons.setOpaque(false);
        buttons.add(hitButton);
        buttons.add(stayButton);
        buttons.add(newRoundButton);
        buttons.add(exitButton);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(TABLE);
        content.setBorder(BorderFactory.createEmptyBorder(14, 20, 20, 20));
        content.add(statistics, BorderLayout.NORTH);
        content.add(table, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);

        JFrame frame = new JFrame("Blackjack");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(content);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JLabel createLabel(String text, int style, int size){
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", style, size));
        label.setForeground(Color.WHITE);
        return label;
    }

    private JButton createAnswerButton(String text, String answer){
        JButton button = new TableButton(text);
        button.setEnabled(false);
        button.addActionListener(e -> {
            // Disabled right away so a double click counts only once
            hitButton.setEnabled(false);
            stayButton.setEnabled(false);
            newRoundButton.setEnabled(false);
            answers.add(answer);
        });
        return button;
    }

    private String statisticsText(int wins, int draws, int losses){
        return "Wins " + wins + "     Draws " + draws + "     Losses " + losses;
    }

    private void setMessage(String text, Color color){
        message.setText(text);
        message.setForeground(color);
    }

    // Pass null when it is nobody's turn
    private void setActiveHand(HandPanel hand){
        dealerHand.setActive(hand == dealerHand);
        playerHand.setActive(hand == playerHand);
    }

    private void showResult(String text){
        runOnEventThread(() -> {
            setActiveHand(null);
            setMessage(text, GOLD);
        });
    }

    private String waitForClick(JButton... choices){
        runOnEventThread(() -> {
            for(JButton button : choices){
                button.setEnabled(true);
            }
            choices[0].requestFocusInWindow();
        });

        try{
            return answers.take();
        }catch(InterruptedException e){
            throw new IllegalStateException("Interrupted while waiting for a click", e);
        }
    }

    private void pause(){
        try{
            Thread.sleep(pauseMillis);
        }catch(InterruptedException e){
            throw new IllegalStateException("Interrupted during a pause", e);
        }
    }

    private void runOnEventThread(Runnable action){
        try{
            SwingUtilities.invokeAndWait(action);
        }catch(InterruptedException | InvocationTargetException e){
            throw new IllegalStateException("The window could not be updated", e);
        }
    }


    // Flat rounded button that is dimmed while it cannot be used
    private static class TableButton extends JButton {

        TableButton(String text){
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 16));
            setPreferredSize(new Dimension(112, 46));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
        }

        @Override
        protected void paintComponent(Graphics graphics){
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color fill = new Color(0xF4F1E4);
            if(!isEnabled()){
                fill = new Color(0x24523A);
            }else if(getModel().isPressed() || getModel().isRollover()){
                fill = new Color(0xDDD8C4);
            }
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

            if(isFocusOwner() && isEnabled()){
                g.setColor(GOLD);
                g.setStroke(new BasicStroke(2));
                g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
            }

            g.setColor(isEnabled() ? new Color(0x1D1D1D) : new Color(0x7FA08C));
            g.setFont(getFont());
            FontMetrics metrics = g.getFontMetrics();
            int x = (getWidth() - metrics.stringWidth(getText())) / 2;
            int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            g.drawString(getText(), x, y);
            g.dispose();
        }
    }
}
