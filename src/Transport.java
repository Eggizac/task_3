import java.awt.Color;

public enum Transport {
    TAXI(Color.YELLOW),
    BUS(new Color(0, 150, 136)), // Темно-бирюзовый
    UNDERGROUND(new Color(200, 50, 50)), // Темно-красный
    BLACK(Color.BLACK),
    BOAT(Color.BLUE);

    public final Color color;
    Transport(Color color) {
        this.color = color;
    }
}