import javax.swing.JPanel;
import java.awt.*;
import java.util.List;

public class MapPanel extends JPanel {
    private List<Station> map;
    private MrX mrX;
    private Detective detective;
    private boolean gameOver = false;
    private TurnState currentTurn;

    public MapPanel(List<Station> map, MrX mrX, Detective detective) {
        this.map = map;
        this.mrX = mrX;
        this.detective = detective;
        setBackground(new Color(240, 240, 240));
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public void setCurrentTurn(TurnState turn) {
        this.currentTurn = turn;
    }

    public void pulse() {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Рисуем линии
        for (Station s : map) {
            for (Connection c : s.connections) {
                if (s.id < c.station.id) {
                    g2.setColor(c.type.color);
                    g2.setStroke(new BasicStroke(4));
                    if(c.type == Transport.TAXI) g2.setColor(new Color(220, 200, 0));
                    g2.drawLine(s.x, s.y, c.station.x, c.station.y);
                }
            }
        }

        // 2. Рисуем станции
        for (Station s : map) {
            g2.setColor(Color.WHITE);
            g2.fillOval(s.x - 15, s.y - 15, 30, 30);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(s.x - 15, s.y - 15, 30, 30);

            String idStr = String.valueOf(s.id);
            FontMetrics fm = g2.getFontMetrics();
            int textW = fm.stringWidth(idStr);
            g2.drawString(idStr, s.x - textW/2, s.y + 5);
        }

        // 3. Рисуем Мистера Икс
        // Если он видим, ИЛИ игра окончена, ИЛИ за него играет человек (прозрачная подсказка)
        if (mrX.isVisible || gameOver) {
            drawPlayer(g2, mrX.location.x, mrX.location.y, Color.BLACK, "Mr.X");
        } else if (mrX.type == PlayerType.HUMAN && currentTurn == TurnState.TURN_MRX) {
            drawPlayer(g2, mrX.location.x, mrX.location.y, new Color(0,0,0, 100), "You");
        }

        // 4. Рисуем Детектива
        drawPlayer(g2, detective.location.x, detective.location.y, Color.BLUE, "Det");
    }

    private void drawPlayer(Graphics2D g2, int x, int y, Color color, String label) {
        int offset = (label.equals("Mr.X") || label.equals("You")) ? -12 : 12;

        g2.setColor(color);
        g2.fillOval(x + offset - 10, y - 25, 20, 20);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1));
        g2.drawOval(x + offset - 10, y - 25, 20, 20);

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 10));
        g2.drawString(label, x + offset - 10, y - 30);
    }
}