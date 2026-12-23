import javax.swing.*;
import java.awt.*;

// Shows one hand: the owner's name, the total and the cards
public class HandPanel extends JPanel {

    private static final Color BACKGROUND = new Color(0x14532F);
    private static final Color BORDER = new Color(0x2C7048);
    private static final Color HIGHLIGHT = new Color(0xF2C14E);

    private static final int MARGIN = 18;
    private static final int HEADER = 48;
    private static final int GAP = 10;
    private static final int CARD_WIDTH = 82;
    private static final int CARD_HEIGHT = 116;

    private final String owner;
    private String total = "";
    private boolean active;

    public HandPanel(String owner){
        super(null);
        this.owner = owner;
        setOpaque(false);
        setPreferredSize(new Dimension(480, 185));
    }

    public void addCard(Card card, int score){
        add(new CardView(card));
        total = String.valueOf(score);
        refresh();
    }

    public void addHiddenCard(){
        add(new CardView(null));
        refresh();
    }

    // Replaces the last card, which is the hidden one
    public void revealCard(Card card, int score){
        remove(getComponentCount() - 1);
        addCard(card, score);
    }

    public void clear(){
        removeAll();
        total = "";
        refresh();
    }

    public void setActive(boolean active){
        this.active = active;
        repaint();
    }

    private void refresh(){
        revalidate();
        repaint();
    }

    // Cards sit side by side and get smaller when the hand is too wide
    @Override
    public void doLayout(){
        int count = getComponentCount();
        if(count == 0){
            return;
        }

        int available = getWidth() - 2 * MARGIN;
        int width = Math.min(CARD_WIDTH, (available - (count - 1) * GAP) / count);
        int height = width * CARD_HEIGHT / CARD_WIDTH;

        for(int i = 0; i < count; i++){
            getComponent(i).setBounds(MARGIN + i * (width + GAP), HEADER, width, height);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics){
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(BACKGROUND);
        g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
        g.setColor(active ? HIGHLIGHT : BORDER);
        g.setStroke(new BasicStroke(active ? 3 : 1));
        g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);

        g.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g.setColor(Color.WHITE);
        g.drawString(owner, MARGIN, 31);
        g.setColor(active ? HIGHLIGHT : Color.WHITE);
        g.drawString(total, getWidth() - MARGIN - g.getFontMetrics().stringWidth(total), 31);
        g.dispose();
    }
}
