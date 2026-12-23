import javax.swing.*;
import java.awt.*;

// Draws one card tile, or its blue back when the card is hidden
public class CardView extends JComponent {

    private static final Color RED = new Color(0xC62828);
    private static final Color BLACK = new Color(0x1D1D1D);
    private static final Color BACK = new Color(0x27496D);

    private final Card card;

    // Pass null for a hidden card
    public CardView(Card card){
        this.card = card;
    }

    // Short text for a card, such as "K" followed by a spade symbol
    public static String shortName(Card card){
        return rankText(card.getRank()) + suitSymbol(card.getSuit());
    }

    private static String rankText(Rank rank){
        return switch(rank){
            case Jack, Queen, King, Ace -> rank.name().substring(0, 1);
            default -> String.valueOf(rank.getValue());
        };
    }

    private static String suitSymbol(Suit suit){
        return switch(suit){
            case Hearts -> "\u2665";
            case Diamonds -> "\u2666";
            case Clubs -> "\u2663";
            case Spades -> "\u2660";
        };
    }

    @Override
    protected void paintComponent(Graphics graphics){
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        g.setColor(card == null ? BACK : Color.WHITE);
        g.fillRoundRect(0, 0, width, height, 12, 12);

        // Text sizes follow the tile, because long hands use smaller tiles
        if(card == null){
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2));
            g.drawRoundRect(1, 1, width - 3, height - 3, 12, 12);
            g.setFont(new Font("Segoe UI", Font.BOLD, width * 18 / 100));
            drawCentered(g, "Hidden", height * 54 / 100);
        }else{
            boolean red = card.getSuit() == Suit.Hearts || card.getSuit() == Suit.Diamonds;
            g.setColor(red ? RED : BLACK);
            g.setFont(new Font("Segoe UI", Font.BOLD, width * 39 / 100));
            drawCentered(g, rankText(card.getRank()), height * 41 / 100);
            g.setFont(new Font("Segoe UI Symbol", Font.PLAIN, width * 44 / 100));
            drawCentered(g, suitSymbol(card.getSuit()), height * 81 / 100);
        }
        g.dispose();
    }

    private void drawCentered(Graphics2D g, String text, int baseline){
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (getWidth() - textWidth) / 2, baseline);
    }
}
