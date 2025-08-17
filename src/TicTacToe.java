import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class TicTacToe extends JFrame {
    private final JButton[] cells = new JButton[9];
    private final JLabel status = new JLabel("X to move");
    private final JLabel score = new JLabel("Score  X: 0   O: 0   Draws: 0");
    private final JCheckBox vsComputer = new JCheckBox("Play vs Computer (O)");

    private char current = 'X';
    private int moves = 0;
    private boolean gameOver = false;

    private int scoreX = 0, scoreO = 0, scoreDraw = 0;

    private final Random rng = new Random();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TicTacToe app = new TicTacToe();
            app.setVisible(true);
        });
    }

    public TicTacToe() {
        super("Tic Tac Toe — Swing");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top panel: status + scoreboard
        JPanel top = new JPanel(new GridLayout(2, 1));
        status.setHorizontalAlignment(SwingConstants.CENTER);
        status.setFont(status.getFont().deriveFont(Font.BOLD, 18f));
        score.setHorizontalAlignment(SwingConstants.CENTER);
        top.add(status);
        top.add(score);
        add(top, BorderLayout.NORTH);

        // Center panel: 3x3 grid
        JPanel grid = new JPanel(new GridLayout(3, 3, 6, 6));
        grid.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        Font f = new Font(Font.SANS_SERIF, Font.BOLD, 48);
        for (int i = 0; i < 9; i++) {
            JButton b = new JButton("");
            b.setFont(f);
            b.setFocusPainted(false);
            final int idx = i;
            b.addActionListener(e -> onCellClicked(idx));
            cells[i] = b;
            grid.add(b);
        }
        add(grid, BorderLayout.CENTER);

        // Bottom panel: controls
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        vsComputer.setSelected(true); // default on
        JButton newGameBtn = new JButton("New Game");
        newGameBtn.addActionListener(this::newGame);
        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(this::resetAll);
        bottom.add(vsComputer);
        bottom.add(newGameBtn);
        bottom.add(resetBtn);
        add(bottom, BorderLayout.SOUTH);
    }

    private void onCellClicked(int idx) {
        if (gameOver) return;
        JButton b = cells[idx];
        if (!Objects.equals(b.getText(), "")) return; // occupied
        playMove(idx, current);
        if (gameOver) return;

        if (vsComputer.isSelected() && current == 'O') {
            // simple AI move after a short delay to feel smoother
            Timer t = new Timer(120, e -> {
                int aiIndex = chooseAIMove();
                playMove(aiIndex, 'O');
            });
            t.setRepeats(false);
            t.start();
        }
    }

    private void playMove(int idx, char player) {
        JButton b = cells[idx];
        if (!Objects.equals(b.getText(), "")) return;
        b.setText(String.valueOf(player));
        b.setForeground(player == 'X' ? new Color(30, 30, 30) : new Color(20, 90, 160));
        moves++;

        if (checkWin(player)) {
            gameOver = true;
            highlightWin(player);
            status.setText(player + " wins!");
            if (player == 'X') scoreX++; else scoreO++;
            updateScore();
            return;
        }

        if (moves == 9) {
            gameOver = true;
            status.setText("Draw");
            scoreDraw++;
            updateScore();
            return;
        }

        current = (player == 'X') ? 'O' : 'X';
        status.setText(current + " to move");
    }

    private void newGame(ActionEvent e) {
        resetBoardOnly();
    }

    private void resetAll(ActionEvent e) {
        scoreX = scoreO = scoreDraw = 0;
        updateScore();
        resetBoardOnly();
    }

    private void resetBoardOnly() {
        for (JButton b : cells) {
            b.setText("");
            b.setBackground(null);
        }
        current = 'X';
        moves = 0;
        gameOver = false;
        status.setText("X to move");
    }

    private void updateScore() {
        score.setText(String.format("Score  X: %d   O: %d   Draws: %d", scoreX, scoreO, scoreDraw));
    }

    // --- Win detection ---
    private static final int[][] LINES = {
            {0,1,2},{3,4,5},{6,7,8}, // rows
            {0,3,6},{1,4,7},{2,5,8}, // cols
            {0,4,8},{2,4,6}          // diagonals
    };

    private boolean checkWin(char p) {
        for (int[] line : LINES) {
            if (cell(line[0]) == p && cell(line[1]) == p && cell(line[2]) == p) return true;
        }
        return false;
    }

    private void highlightWin(char p) {
        for (int[] line : LINES) {
            if (cell(line[0]) == p && cell(line[1]) == p && cell(line[2]) == p) {
                for (int i : line) cells[i].setBackground(new Color(200, 230, 255));
                break;
            }
        }
    }

    private char cell(int i) {
        String t = cells[i].getText();
        return t.isEmpty() ? ' ' : t.charAt(0);
    }

    private List<Integer> emptyCells() {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < 9; i++) if (cell(i) == ' ') list.add(i);
        return list;
    }

    // --- Simple AI: win -> block -> center -> corner -> side ---
    private int chooseAIMove() {
        // 1) Can we win now?
        Integer win = findTacticalMove('O');
        if (win != null) return win;

        // 2) Must we block?
        Integer block = findTacticalMove('X');
        if (block != null) return block;

        // 3) Center
        if (cell(4) == ' ') return 4;

        // 4) Corners
        int[] corners = {0, 2, 6, 8};
        List<Integer> openCorners = new ArrayList<>();
        for (int c : corners) if (cell(c) == ' ') openCorners.add(c);
        if (!openCorners.isEmpty()) return openCorners.get(rng.nextInt(openCorners.size()));

        // 5) Sides
        int[] sides = {1, 3, 5, 7};
        List<Integer> openSides = new ArrayList<>();
        for (int s : sides) if (cell(s) == ' ') openSides.add(s);
        if (!openSides.isEmpty()) return openSides.get(rng.nextInt(openSides.size()));

        // fallback (shouldn’t happen)
        List<Integer> empties = emptyCells();
        return empties.isEmpty() ? 0 : empties.getFirst();
    }

    private Integer findTacticalMove(char player) {
        for (int[] line : LINES) {
            int a = line[0], b = line[1], c = line[2];
            int countP = 0, countEmpty = 0, emptyIdx = -1;
            int[] trio = {a, b, c};
            for (int idx : trio) {
                char v = cell(idx);
                if (v == player) countP++;
                else if (v == ' ') { countEmpty++; emptyIdx = idx; }
            }
            if (countP == 2 && countEmpty == 1) return emptyIdx;
        }
        return null;
    }
}
