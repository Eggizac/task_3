import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MrX extends Player {
    // Ходы, на которых он показывается
    public Set<Integer> revealTurns = new HashSet<>(Arrays.asList(3, 8, 13, 18, 24));
    public int turnCount = 0;
    public boolean isVisible = false;

    public MrX(PlayerType type) {
        super("Mr. X", type);
        addTicket(Transport.TAXI, 100);
        addTicket(Transport.BUS, 100);
        addTicket(Transport.UNDERGROUND, 100);
        addTicket(Transport.BLACK, 5);
    }

    @Override
    protected boolean isValidMoveForAI(Connection conn) {
        // Может использовать обычный билет ИЛИ черный билет
        return hasTicket(conn.type) || hasTicket(Transport.BLACK);
    }
}