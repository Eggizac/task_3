import java.util.*;

public abstract class Player {
    public String name;
    public Station location;
    public PlayerType type;
    public Map<Transport, Integer> tickets = new HashMap<>();

    public Player(String name, PlayerType type) {
        this.name = name;
        this.type = type;
        for (Transport t : Transport.values()) {
            tickets.put(t, 0);
        }
    }

    public void addTicket(Transport type, int count) {
        tickets.put(type, tickets.get(type) + count);
    }

    public boolean hasTicket(Transport type) {
        return tickets.get(type) > 0;
    }

    public void useTicket(Transport type) {
        if (hasTicket(type)) {
            tickets.put(type, tickets.get(type) - 1);
        }
    }

    // Общая логика выбора хода для ИИ
    public Connection getAiMove(List<Player> opponents) {
        List<Connection> validMoves = new ArrayList<>();

        for (Connection conn : location.connections) {
            boolean occupied = false;
            for (Player p : opponents) {
                if (p.location.id == conn.station.id) occupied = true;
            }

            if (isValidMoveForAI(conn)) {
                // Детектив может пойти на занятую клетку (для победы), Мистер Икс - нет
                if (!occupied || this instanceof Detective) {
                    validMoves.add(conn);
                }
            }
        }

        if (validMoves.isEmpty()) return null;
        return validMoves.get(new Random().nextInt(validMoves.size()));
    }

    protected abstract boolean isValidMoveForAI(Connection conn);
}