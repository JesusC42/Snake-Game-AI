import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

public class GamePanelV4 extends JPanel implements ActionListener {
    static final int SCREEN_WIDTH = 1300;//800, 1300, 1500, PC 2400 TV 3700
    static final int SCREEN_HEIGHT = 700;//500, 700, 800, PC 1300, TV 2000
    static final int UNIT_SIZE = 25;//Size of squares. Can use 50, 25, 10
    private static final int GRID_COLUMNS = SCREEN_WIDTH / UNIT_SIZE;
    private static final int GRID_ROWS = SCREEN_HEIGHT / UNIT_SIZE;
    static final int GAME_UNITS = GRID_COLUMNS * GRID_ROWS;
    static final int DELAY = 0;//Frames per snake move. Can use 0, 25, 50
    private static final Color APPLE_COLOR = Color.RED;
    private static final Color SNAKE_COLOR = new Color(0, 150, 0);
    private static final Color HEAD_COLOR = new Color(0, 50, 0);
    private static final BasicStroke SNAKE_STROKE = new BasicStroke(UNIT_SIZE - 10);
    private static final Font SCORE_FONT = new Font("Ink Free", Font.BOLD, 40);
    private static final Font GAME_OVER_FONT = new Font("Ink Free", Font.BOLD, 50);
    private static final int[] MOVE_DX = {1, -1, 0, 0};
    private static final int[] MOVE_DY = {0, 0, -1, 1};
    private static final char[] MOVE_DIRECTIONS = {'R', 'L', 'U', 'D'};
    private static final int[] MAZE_DX = {0, 1, 0, -1};
    private static final int[] MAZE_DY = {-1, 0, 1, 0};
    final int[] x = new int[GAME_UNITS];
    final int[] y = new int[GAME_UNITS];
    static final int INITIAL_SIZE = 6;
    int movesPerTimerEvent = 1;//Snake moves per frame, adjustable during runtime with open and close bracket key and backslash key
    int bodyParts = INITIAL_SIZE;
    int applesEaten;
    int appleX;
    int appleY;
    char direction = 'D';
    boolean running = false;
    Timer timer;
    final Random random = new Random();
    final ArrayList<SquareUnit> squareUnitsArray = new ArrayList<>(GAME_UNITS);
    private final int[] cycleNumberByCell = new int[GAME_UNITS];
    private final boolean[] bodyOccupancy = new boolean[GAME_UNITS];

    GamePanelV4() {
        validateBoardDimensions();
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.black);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        generateHamiltonianCycle();
        initializeSnake();
        startGame();
    }

    private void initializeSnake() {
        reNumberHamiltonianCycle(0, 0);
        for (int i = 0; i < bodyParts; i++) {
            SquareUnit segment = squareUnitsArray.get((GAME_UNITS - i) % GAME_UNITS);
            x[i] = segment.getX();
            y[i] = segment.getY();
        }

        setDirectionToward(squareUnitsArray.get(1));
    }

    private void setDirectionToward(SquareUnit next) {
        if (next.getX() > x[0])
            direction = 'R';
        else if (next.getX() < x[0])
            direction = 'L';
        else if (next.getY() < y[0])
            direction = 'U';
        else
            direction = 'D';
    }

    private void validateBoardDimensions() {
        if (UNIT_SIZE <= 0 || SCREEN_WIDTH % UNIT_SIZE != 0 || SCREEN_HEIGHT % UNIT_SIZE != 0
                || GRID_COLUMNS < 2 || GRID_ROWS < 2 || GRID_COLUMNS % 2 != 0 || GRID_ROWS % 2 != 0) {
            throw new IllegalStateException("The maze-based cycle requires even grid dimensions and whole cells");
        }
    }

    public void startGame() {
        if (timer != null)
            timer.stop();
        if (checkWin())
            return;
        newApple();
        running = true;
        timer = new Timer(DELAY,this);
        timer.start();
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            if (running) {
                g2.setColor(APPLE_COLOR);
                g2.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);
            }

            g2.setColor(SNAKE_COLOR);
            g2.setStroke(SNAKE_STROKE);
            for (int i = 1; i < bodyParts; i++) {
                int centerX = x[i] + UNIT_SIZE / 2;
                int centerY = y[i] + UNIT_SIZE / 2;
                int previousCenterX = x[i - 1] + UNIT_SIZE / 2;
                int previousCenterY = y[i - 1] + UNIT_SIZE / 2;
                g2.drawLine(centerX, centerY, previousCenterX, previousCenterY);
            }

            g2.setColor(HEAD_COLOR);
            g2.fillRect(x[0], y[0], UNIT_SIZE, UNIT_SIZE);
            if (running)
                drawScore(g2);
            else
                gameOver(g2);
        } finally {
            g2.dispose();
        }
    }

    private void drawScore(Graphics g) {
        String score = "Score: " + applesEaten;
        g.setColor(Color.WHITE);
        g.setFont(SCORE_FONT);
        FontMetrics metrics = g.getFontMetrics(SCORE_FONT);
        g.drawString(score, (SCREEN_WIDTH - metrics.stringWidth(score)) / 2, SCORE_FONT.getSize());
    }

    public void newApple() {
        if (checkWin())
            return;

        refreshBodyOccupancy();
        int freeCellCount = 0;
        for (boolean occupied : bodyOccupancy)
            if (!occupied)
                freeCellCount++;
        if (freeCellCount == 0)
            return;

        int selectedFreeCell = random.nextInt(freeCellCount);
        for (int cell = 0; cell < GAME_UNITS; cell++) {
            if (!bodyOccupancy[cell] && selectedFreeCell-- == 0) {
                appleX = cell % GRID_COLUMNS * UNIT_SIZE;
                appleY = cell / GRID_COLUMNS * UNIT_SIZE;
                return;
            }
        }
    }

    public void move() {
        System.arraycopy(x, 0, x, 1, bodyParts);
        System.arraycopy(y, 0, y, 1, bodyParts);

        switch(direction) {
            case 'U':
                y[0] = y[0] - UNIT_SIZE;
                break;
            case 'D':
                y[0] = y[0] + UNIT_SIZE;
                break;
            case 'L':
                x[0] = x[0] - UNIT_SIZE;
                break;
            case 'R':
                x[0] = x[0] + UNIT_SIZE;
                break;
        }
    }
    public void checkApple() {
        if (x[0] == appleX && y[0] == appleY) {
            bodyParts++;
            applesEaten++;
            newApple();
            if (applesEaten < GAME_UNITS * (3 / 5.0))
                reNumberHamiltonianCycle(x[0], y[0]);
        }
    }

    public void checkCollisions() {
        if (checkWin())
            return;

        for (int i = bodyParts - 1; i > 0; i--) {
            if (x[0] == x[i] && y[0] == y[i]) {
                running = false;
                break;
            }
        }

        if (x[0] < 0 || x[0] >= SCREEN_WIDTH || y[0] < 0 || y[0] >= SCREEN_HEIGHT)
            running = false;

        if (!running && timer != null)
            timer.stop();
    }

    public void gameOver(Graphics g) {
        drawScore(g);
        g.setColor(Color.WHITE);
        g.setFont(GAME_OVER_FONT);
        String winOrLose = bodyParts == GAME_UNITS ? "win!" : "lose!";
        String message = "Game Over: You " + winOrLose;
        FontMetrics metrics = g.getFontMetrics(GAME_OVER_FONT);
        g.drawString(message, (SCREEN_WIDTH - metrics.stringWidth(message)) / 2, SCREEN_HEIGHT / 2);
    }

    private int getSquareUnitNumber(int x, int y) {
        int cell = getCellIndex(x, y);
        return cell < 0 ? -1 : cycleNumberByCell[cell];
    }

    private int getCellIndex(int x, int y) {
        if (x < 0 || x >= SCREEN_WIDTH || y < 0 || y >= SCREEN_HEIGHT
                || x % UNIT_SIZE != 0 || y % UNIT_SIZE != 0)
            return -1;
        return y / UNIT_SIZE * GRID_COLUMNS + x / UNIT_SIZE;
    }

    private void refreshBodyOccupancy() {
        Arrays.fill(bodyOccupancy, false);
        for (int i = 0; i < bodyParts; i++) {
            int cell = getCellIndex(x[i], y[i]);
            if (cell >= 0)
                bodyOccupancy[cell] = true;
        }
    }

    private boolean specialCheckCollision(int startNumber, int endNumber) {
        int start = startNumber - 1;
        int end = endNumber - 1;
        for (int i = start + 1; i <= end; i++) {
            SquareUnit squareUnit = squareUnitsArray.get(i);
            if (bodyOccupancy[getCellIndex(squareUnit.getX(), squareUnit.getY())])
                return false;
        }
        return true;
    }

    public int countSkip(int newX, int newY) {
        int startNumber = getSquareUnitNumber(x[0], y[0]);
        int endNumber = getSquareUnitNumber(newX, newY);
        return endNumber >= startNumber ? endNumber - startNumber : 1 - startNumber;
    }

    public void SnekBot() {
        if (applesEaten < GAME_UNITS * (3 / 5.0)) {
            int headNumber = getSquareUnitNumber(x[0], y[0]);
            int appleNumber = getSquareUnitNumber(appleX, appleY);
            int target = headNumber < appleNumber ? appleNumber : GAME_UNITS;
            refreshBodyOccupancy();

            int bestSkip = Integer.MIN_VALUE;
            char bestDirection = 0;
            for (int i = 0; i < MOVE_DIRECTIONS.length; i++) {
                int nextX = x[0] + MOVE_DX[i] * UNIT_SIZE;
                int nextY = y[0] + MOVE_DY[i] * UNIT_SIZE;
                int nextNumber = getSquareUnitNumber(nextX, nextY);
                int skip = countSkip(nextX, nextY);
                if (nextNumber >= headNumber && nextNumber <= target
                        && skip >= bestSkip && specialCheckCollision(headNumber, nextNumber)) {
                    bestSkip = skip;
                    bestDirection = MOVE_DIRECTIONS[i];
                }
            }

            if (bestDirection != 0) {
                direction = bestDirection;
                return;
            }
        }

        int headNumber = getSquareUnitNumber(x[0], y[0]);
        int nextIndex = headNumber > 0 && headNumber < GAME_UNITS ? headNumber : 0;
        setDirectionToward(squareUnitsArray.get(nextIndex));
    }

    public boolean checkWin() {
        if (bodyParts >= GAME_UNITS) {
            running = false;
            if (timer != null)
                timer.stop();
            return true;
        }
        return false;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        for (int i = 0; i < movesPerTimerEvent && running; i++) {
            if (checkWin())
                break;
            move();
            checkApple();
            checkCollisions();
            if (running)
                SnekBot();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch(e.getKeyCode()) {
                case KeyEvent.VK_OPEN_BRACKET:
                    movesPerTimerEvent = Math.max(1, movesPerTimerEvent - 5);
                    break;
                case KeyEvent.VK_CLOSE_BRACKET:
                    // Higher numbers, especially with a large window, can lead to lag, beware
                    movesPerTimerEvent = Math.min(Integer.MAX_VALUE, movesPerTimerEvent + 5);
                    //System.out.println(movesPerTimerEvent);For debugging speed
                    break;
                case KeyEvent.VK_BACK_SLASH:
                    movesPerTimerEvent = 1;
                    break;
            }
        }
    }
    // Maze Based Generation
    private void generateHamiltonianCycle() {
        int rows = GRID_ROWS;
        int cols = GRID_COLUMNS;

        int mazeRows = rows / 2;
        int mazeCols = cols / 2;
        boolean[][] rightPassages = new boolean[mazeRows][mazeCols - 1];
        boolean[][] downPassages = new boolean[mazeRows - 1][mazeCols];
        generateRandomMaze(mazeRows, mazeCols, rightPassages, downPassages);

        int[] graph = new int[GAME_UNITS * 2];
        int[] degree = new int[GAME_UNITS];

        for (int mazeY = 0; mazeY < mazeRows; mazeY++) {
            for (int mazeX = 0; mazeX < mazeCols; mazeX++) {
                int x = mazeX * 2;
                int y = mazeY * 2;
                int topLeft = y * cols + x;
                int topRight = topLeft + 1;
                int bottomLeft = topLeft + cols;
                int bottomRight = bottomLeft + 1;

                boolean hasRightPassage = mazeX < mazeCols - 1 && rightPassages[mazeY][mazeX];
                boolean hasDownPassage = mazeY < mazeRows - 1 && downPassages[mazeY][mazeX];
                boolean hasLeftPassage = mazeX > 0 && rightPassages[mazeY][mazeX - 1];
                boolean hasUpPassage = mazeY > 0 && downPassages[mazeY - 1][mazeX];

                if (!hasUpPassage)
                    addCycleEdge(graph, degree, topLeft, topRight);
                if (!hasLeftPassage)
                    addCycleEdge(graph, degree, topLeft, bottomLeft);

                if (hasRightPassage) {
                    addCycleEdge(graph, degree, topRight, topLeft + 2);
                    addCycleEdge(graph, degree, bottomRight, bottomLeft + 2);
                } else {
                    addCycleEdge(graph, degree, topRight, bottomRight);
                }

                if (hasDownPassage) {
                    addCycleEdge(graph, degree, bottomLeft, bottomLeft + cols);
                    addCycleEdge(graph, degree, bottomRight, bottomRight + cols);
                } else {
                    addCycleEdge(graph, degree, bottomLeft, bottomRight);
                }
            }
        }

        if (!traceMazeCycle(graph, degree, rows, cols))
            throw new IllegalStateException("Random maze did not produce a Hamiltonian cycle");
    }

    private void generateRandomMaze(int rows, int cols, boolean[][] rightPassages, boolean[][] downPassages) {
        boolean[][] visited = new boolean[rows][cols];
        ArrayList<int[]> frontier = new ArrayList<>(rows * cols * 2);
        int startX = random.nextInt(cols);
        int startY = random.nextInt(rows);
        visited[startY][startX] = true;
        addMazeFrontier(startX, startY, visited, frontier, rows, cols);

        while (!frontier.isEmpty()) {
            int edgeIndex = random.nextInt(frontier.size());
            int lastIndex = frontier.size() - 1;
            int[] edge = frontier.get(edgeIndex);
            int[] lastEdge = frontier.remove(lastIndex);
            if (edgeIndex < lastIndex)
                frontier.set(edgeIndex, lastEdge);
            int fromX = edge[0];
            int fromY = edge[1];
            int toX = edge[2];
            int toY = edge[3];
            if (visited[toY][toX])
                continue;

            visited[toY][toX] = true;
            if (fromY == toY)
                rightPassages[fromY][Math.min(fromX, toX)] = true;
            else
                downPassages[Math.min(fromY, toY)][fromX] = true;

            addMazeFrontier(toX, toY, visited, frontier, rows, cols);
        }
    }

    private void addMazeFrontier(int x, int y, boolean[][] visited, ArrayList<int[]> frontier, int rows, int cols) {
        for (int direction = 0; direction < MAZE_DX.length; direction++) {
            int nextX = x + MAZE_DX[direction];
            int nextY = y + MAZE_DY[direction];
            if (nextX >= 0 && nextX < cols && nextY >= 0 && nextY < rows && !visited[nextY][nextX])
                frontier.add(new int[]{x, y, nextX, nextY});
        }
    }

    private void addCycleEdge(int[] graph, int[] degree, int first, int second) {
        if (degree[first] >= 2 || degree[second] >= 2)
            throw new IllegalStateException("Maze graph vertex has more than two cycle edges");
        graph[first * 2 + degree[first]++] = second;
        graph[second * 2 + degree[second]++] = first;
    }

    private boolean traceMazeCycle(int[] graph, int[] degree, int rows, int cols) {
        int total = rows * cols;
        int start = random.nextInt(total);
        int current = start;
        int previous = -1;
        boolean[] visited = new boolean[total];
        int[] cycle = new int[total];

        for (int step = 0; step < total; step++) {
            if (visited[current] || degree[current] != 2)
                return false;

            visited[current] = true;
            cycle[step] = current;

            int next;
            if (previous == -1) {
                next = graph[current * 2 + random.nextInt(degree[current])];
            } else {
                int firstNeighbor = graph[current * 2];
                next = firstNeighbor == previous ? graph[current * 2 + 1] : firstNeighbor;
            }

            if (step == total - 1) {
                if (next != start)
                    return false;
            } else if (visited[next]) {
                return false;
            }

            previous = current;
            current = next;
        }

        for (int step = 0; step < total; step++) {
            int cell = cycle[step];
            int x = cell % cols * UNIT_SIZE;
            int y = cell / cols * UNIT_SIZE;
            squareUnitsArray.add(new SquareUnit(x, y, step + 1));
            cycleNumberByCell[cell] = step + 1;
        }
        return true;
    }

    private void reNumberHamiltonianCycle(int xPos, int yPos) {
        int index = getSquareUnitNumber(xPos, yPos) - 1;
        if (index < 0)
            throw new IllegalArgumentException("The requested position is not part of the Hamiltonian cycle");

        Collections.rotate(squareUnitsArray, -index);
        Arrays.fill(cycleNumberByCell, 0);
        for (int i = 0; i < GAME_UNITS; i++) {
            SquareUnit squareUnit = squareUnitsArray.get(i);
            squareUnit.setN(i + 1);
            cycleNumberByCell[getCellIndex(squareUnit.getX(), squareUnit.getY())] = i + 1;
        }
    }
}