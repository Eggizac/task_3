public class Detective extends Player {
    public Detective(String name, PlayerType type, int taxi, int bus, int underground) {
        super(name, type);
        addTicket(Transport.TAXI, taxi);
        addTicket(Transport.BUS, bus);
        addTicket(Transport.UNDERGROUND, underground);
    }

    @Override
    protected boolean isValidMoveForAI(Connection conn) {
        return hasTicket(conn.type);
    }
}