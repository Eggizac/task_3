import java.util.ArrayList;
import java.util.List;

public class Station {
    public int id;
    public int x, y; // Координаты для отрисовки
    public List<Connection> connections = new ArrayList<>();

    public Station(int id, int x, int y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public void addConnection(Station destination, Transport type) {
        connections.add(new Connection(destination, type));
    }
}