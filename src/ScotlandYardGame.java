import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.Timer;

public class ScotlandYardGame extends JFrame {

    private List<Station> map = new ArrayList<>();
    private MrX mrX;
    private Detective detective;
    private TurnState currentTurn = TurnState.TURN_MRX;
    private boolean gameOver = false;
    private Timer currentTimer;

    // GUI элементы
    private MapPanel mapPanel;
    private JTextArea logArea;
    private JPanel buttonPanel;
    private JLabel statusLabel;
    private JLabel ticketLabel;

    public ScotlandYardGame(int gameMode) {
        initGame(gameMode);
        initUI();
        updateControlPanel();
    }

    private void initGame(int mode) {
        setupMap();
        PlayerType mrXType = PlayerType.AI;
        PlayerType detType = PlayerType.HUMAN;

        switch (mode) {
            case 0: mrXType = PlayerType.AI; detType = PlayerType.HUMAN; break;
            case 1: mrXType = PlayerType.AI; detType = PlayerType.AI; break;
            case 2: mrXType = PlayerType.HUMAN; detType = PlayerType.HUMAN; break;
        }

        mrX = new MrX(mrXType);
        mrX.location = map.get(0);
        detective = new Detective("Детектив", detType, 11, 8, 4);
        detective.location = map.get(9);
    }

    private void initUI() {
        setTitle("Scotland Yard: " + mrX.type + " vs " + detective.type);
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Используем вынесенный класс MapPanel
        mapPanel = new MapPanel(map, mrX, detective);
        add(mapPanel, BorderLayout.CENTER);

        JPanel sidePanel = new JPanel();
        sidePanel.setLayout(new BoxLayout(sidePanel, BoxLayout.Y_AXIS));
        sidePanel.setPreferredSize(new Dimension(300, 0));
        sidePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statusLabel = new JLabel("Старт игры");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        sidePanel.add(statusLabel);
        sidePanel.add(Box.createVerticalStrut(10));

        ticketLabel = new JLabel();
        sidePanel.add(ticketLabel);
        sidePanel.add(Box.createVerticalStrut(20));

        sidePanel.add(new JLabel("Панель управления:"));
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(0, 1, 5, 5));
        sidePanel.add(buttonPanel);

        sidePanel.add(Box.createVerticalStrut(20));
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        sidePanel.add(new JScrollPane(logArea));

        add(sidePanel, BorderLayout.EAST);
        log("Режим: " + mrX.type + " против " + detective.type);
    }


    private void updateControlPanel() {
        buttonPanel.removeAll();
        if (currentTimer != null && currentTimer.isRunning()) {
            currentTimer.stop();
        }

        // Обновляем состояние в панели рисования
        mapPanel.setCurrentTurn(currentTurn);
        updateInfoLabels();

        if (gameOver) {
            JButton exitBtn = new JButton("Выход");
            exitBtn.addActionListener(e -> System.exit(0));
            buttonPanel.add(exitBtn);
            redrawUI();
            return;
        }

        Player currentPlayer = (currentTurn == TurnState.TURN_MRX) ? mrX : detective;
        Player opponent = (currentTurn == TurnState.TURN_MRX) ? detective : mrX;

        // ХОД ЧЕЛОВЕКА
        if (currentPlayer.type == PlayerType.HUMAN) {
            JLabel info = new JLabel("<html>Ваш ход (" + currentPlayer.name + ")<br>Выберите путь:</html>");
            buttonPanel.add(info);

            boolean hasMoves = false;
            for (Connection conn : currentPlayer.location.connections) {
                boolean canMove = (currentPlayer instanceof MrX)
                        ? (currentPlayer.hasTicket(conn.type) || currentPlayer.hasTicket(Transport.BLACK))
                        : currentPlayer.hasTicket(conn.type);

                if (canMove) {
                    hasMoves = true;
                    JButton btn = new JButton("-> Ст." + conn.station.id + " (" + conn.type + ")");
                    btn.setBackground(conn.type.color);
                    if (conn.type == Transport.BLACK) btn.setForeground(Color.WHITE);
                    btn.addActionListener(e -> executeMove(currentPlayer, conn));
                    buttonPanel.add(btn);
                }
            }
            if (!hasMoves) {
                if (currentPlayer instanceof Detective) {
                    JButton skipBtn = new JButton("Пропустить ход");
                    skipBtn.addActionListener(e -> switchTurn());
                    buttonPanel.add(skipBtn);
                } else {
                    endGame(true);
                }
            }
        }
        // ХОД ИИ
        else {
            JLabel aiLabel = new JLabel("<html><center>Ходит " + currentPlayer.name + "...<br>ЖДЕМ 2 СЕК...</center></html>");
            aiLabel.setForeground(Color.RED);
            aiLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            buttonPanel.add(aiLabel);

            // Таймер 2 секунды
            currentTimer = new Timer(2000, e -> {
                Connection aiMove = currentPlayer.getAiMove(Collections.singletonList(opponent));
                if (aiMove == null) {
                    if (currentPlayer instanceof MrX) endGame(true);
                    else switchTurn();
                } else {
                    executeMove(currentPlayer, aiMove);
                }
            });
            currentTimer.setRepeats(false);
            currentTimer.start();
        }

        redrawUI();
    }

    private void executeMove(Player player, Connection move) {
        Transport ticketToUse = move.type;
        // Проверка является ли игрок объектом класса MrX
        if (player instanceof MrX) {
            if ((!player.hasTicket(move.type) || move.type == Transport.BOAT) && player.hasTicket(Transport.BLACK)) {
                ticketToUse = Transport.BLACK;
            }
        }
        player.useTicket(ticketToUse);
        player.location = move.station;

        if (player instanceof MrX) {
            mrX.turnCount++;
            mrX.isVisible = mrX.revealTurns.contains(mrX.turnCount);
            log("Mr. X (Ход " + mrX.turnCount + "): " + ticketToUse);
            if (mrX.isVisible) {
                log("!!! ОБНАРУЖЕН !!! Mr. X на станции " + mrX.location.id);
                mapPanel.pulse();
            }
        } else {
            log(player.name + ": прибыл на ст. " + move.station.id + " (" + move.type + ")");
            mrX.addTicket(move.type, 1);
        }

        checkWinConditions();
        if (!gameOver) switchTurn();
    }

    // Смена игрока (если был мистер х, то теперь детектив и наоборот)
    private void switchTurn() {
        currentTurn = (currentTurn == TurnState.TURN_MRX) ? TurnState.TURN_DETECTIVE : TurnState.TURN_MRX;
        updateControlPanel();
    }

    private void checkWinConditions() {
        if (detective.location.id == mrX.location.id) {
            endGame(true);
            return;
        }
        if (mrX.turnCount >= 22) {
            endGame(false);
            return;
        }
    }

    private void endGame(boolean detectiveWins) {
        gameOver = true;
        mrX.isVisible = true;
        mapPanel.setGameOver(true);
        mapPanel.repaint();

        if (detectiveWins) log("--- ПОБЕДА ДЕТЕКТИВОВ ---");
        else log("--- ПОБЕДА МИСТЕРА ИКС ---");

        buttonPanel.removeAll();
        JButton exitBtn = new JButton("Выход");
        exitBtn.addActionListener(e -> System.exit(0));
        buttonPanel.add(exitBtn);
        redrawUI();
    }

    private void updateInfoLabels() {
        String turnOwner = (currentTurn == TurnState.TURN_MRX) ? "Ход: Mr. X" : "Ход: Детектив";
        statusLabel.setText(turnOwner);
        ticketLabel.setText("<html>Билеты Детектива:<br>" +
                "T: " + detective.tickets.get(Transport.TAXI) + " | B: " + detective.tickets.get(Transport.BUS) +
                " | M: " + detective.tickets.get(Transport.UNDERGROUND) + "</html>");
    }

    private void redrawUI() {
        buttonPanel.revalidate();
        buttonPanel.repaint();
        mapPanel.repaint();
    }

    private void log(String msg) {
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void setupMap() {
        map.add(new Station(1, 100, 100)); map.add(new Station(2, 300, 50));
        map.add(new Station(3, 500, 100)); map.add(new Station(4, 600, 300));
        map.add(new Station(5, 500, 500)); map.add(new Station(6, 300, 550));
        map.add(new Station(7, 100, 500)); map.add(new Station(8, 50, 300));
        map.add(new Station(9, 300, 300)); map.add(new Station(10, 450, 200));

        connect(1, 2, Transport.TAXI); connect(2, 3, Transport.BUS);
        connect(3, 4, Transport.TAXI); connect(4, 5, Transport.UNDERGROUND);
        connect(5, 6, Transport.BUS); connect(6, 7, Transport.TAXI);
        connect(7, 8, Transport.BUS); connect(8, 1, Transport.UNDERGROUND);
        connect(2, 9, Transport.UNDERGROUND); connect(9, 6, Transport.TAXI);
        connect(9, 10, Transport.BUS); connect(10, 3, Transport.TAXI);
    }

    private void connect(int id1, int id2, Transport type) {
        Station s1 = map.get(id1 - 1); Station s2 = map.get(id2 - 1);
        s1.addConnection(s2, type); s2.addConnection(s1, type);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            System.out.println("Запуск меню...");
            String[] options = {"Игрок (Детектив) vs ИИ", "ИИ vs ИИ (Наблюдение)", "Игрок vs Игрок"};
            int choice = JOptionPane.showOptionDialog(null, "Выберите режим:", "Scotland Yard",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

            if (choice == -1) System.exit(0);

            ScotlandYardGame game = new ScotlandYardGame(choice);
            game.setVisible(true);
            game.toFront();
        });
    }
}