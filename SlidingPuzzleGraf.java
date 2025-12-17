import java.awt.*;
import java.util.*;
import javax.swing.*;

public class SlidingPuzzleGraf extends JFrame {

    private final int SIZE = 3;
    private JButton[][] buttons = new JButton[SIZE][SIZE];
    private int emptyRow, emptyCol;

    // ===== STRUKTUR DATA =====
    private Stack<String> history = new Stack<>(); // STACK (Undo)

    public SlidingPuzzleGraf() {
        setTitle("Sliding Puzzle (Stack + Queue + Graf)");
        setSize(420, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel gridPanel = new JPanel(new GridLayout(SIZE, SIZE, 5, 5));
        JPanel controlPanel = new JPanel();

        // ===== INIT STATE =====
        ArrayList<String> numbers = new ArrayList<>();
        for (int i = 1; i <= 8; i++) numbers.add(String.valueOf(i));
        numbers.add("");
        Collections.shuffle(numbers);

        int idx = 0;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                JButton btn = new JButton(numbers.get(idx++));
                btn.setFont(new Font("Arial", Font.BOLD, 32));
                buttons[r][c] = btn;

                if (btn.getText().isEmpty()) {
                    emptyRow = r;
                    emptyCol = c;
                }

                int rr = r, cc = c;
                btn.addActionListener(e -> moveTile(rr, cc));

                gridPanel.add(btn);
            }
        }

        // ===== BUTTON =====
        JButton undoBtn = new JButton("Undo (Stack)");
        JButton solveBtn = new JButton("Auto Solve (BFS)");

        undoBtn.addActionListener(e -> undoMove());
        solveBtn.addActionListener(e -> autoSolve());

        controlPanel.add(undoBtn);
        controlPanel.add(solveBtn);

        mainPanel.add(gridPanel, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // ===== MOVE TILE (PLAYER) =====
    private void moveTile(int r, int c) {
        boolean valid =
                (Math.abs(r - emptyRow) == 1 && c == emptyCol) ||
                (Math.abs(c - emptyCol) == 1 && r == emptyRow);

        if (!valid) return;

        history.push(getCurrentState()); // STACK SAVE

        swap(r, c);
        if (checkWin()) {
            JOptionPane.showMessageDialog(this, "Puzzle Selesai!");
        }
    }

    private void swap(int r, int c) {
        String temp = buttons[r][c].getText();
        buttons[r][c].setText("");
        buttons[emptyRow][emptyCol].setText(temp);
        emptyRow = r;
        emptyCol = c;
    }

    // ===== STACK: UNDO =====
    private void undoMove() {
        if (history.isEmpty()) return;
        setBoard(history.pop());
    }

    // ===== GRAF: REPRESENTASI STATE =====
    private String getCurrentState() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                sb.append(buttons[r][c].getText().isEmpty() ? "_" : buttons[r][c].getText());
        return sb.toString();
    }

    private void setBoard(String state) {
        int i = 0;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                char ch = state.charAt(i++);
                buttons[r][c].setText(ch == '_' ? "" : String.valueOf(ch));
                if (ch == '_') {
                    emptyRow = r;
                    emptyCol = c;
                }
            }
        }
    }

    // ===== GRAF: ADJACENCY LIST (ArrayList) =====
    private ArrayList<String> getNeighbors(String state) {
        ArrayList<String> neighbors = new ArrayList<>();
        int idx = state.indexOf('_');
        int r = idx / 3;
        int c = idx % 3;

        int[][] dir = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int[] d : dir) {
            int nr = r + d[0], nc = c + d[1];
            if (nr >= 0 && nr < 3 && nc >= 0 && nc < 3) {
                char[] arr = state.toCharArray();
                int ni = nr * 3 + nc;
                arr[idx] = arr[ni];
                arr[ni] = '_';
                neighbors.add(new String(arr));
            }
        }
        return neighbors;
    }

    // ===== QUEUE + GRAF: BFS =====
    private void autoSolve() {
        String start = getCurrentState();
        String goal = "12345678_";

        Queue<String> queue = new LinkedList<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            String cur = queue.poll();
            if (cur.equals(goal)) break;

            for (String next : getNeighbors(cur)) {
                if (!visited.contains(next)) {
                    visited.add(next);
                    parent.put(next, cur);
                    queue.add(next);
                }
            }
        }

        // Rekonstruksi jalur
        ArrayList<String> path = new ArrayList<>();
        String step = goal;
        while (step != null && parent.containsKey(step)) {
            path.add(step);
            step = parent.get(step);
        }
        Collections.reverse(path);

        // Animasi solusi
        new javax.swing.Timer(500, e -> {
            if (path.isEmpty()) ((javax.swing.Timer)e.getSource()).stop();
            else setBoard(path.remove(0));
        }).start();
    }

    // ===== CEK MENANG =====
    private boolean checkWin() {
        int k = 1;
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++) {
                String exp = (k == 9) ? "" : String.valueOf(k++);
                if (!buttons[r][c].getText().equals(exp)) return false;
            }
        return true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SlidingPuzzleGraf().setVisible(true));
    }
}
