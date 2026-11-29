import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class GamePanelV3 extends JPanel implements ActionListener {
    static final int SCREEN_WIDTH = 1300;//1200, 800, 1500, 1300, TV 3600
    static final int SCREEN_HEIGHT = 700;//600, 500, 800, 700, TV 1900
    static final int UNIT_SIZE = 50;//best to keep at 50
    static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    static final int DELAY = 0;//Snake speed 0, 25, 50, 90
    final int[] x = new int[GAME_UNITS];
    final int[] y = new int[GAME_UNITS];
    static final int INITIAL_SIZE = 6;
    int movesPerTimerEvent = 1;//Also snake speed, adjustable during runtime with open and close bracket key
    int bodyParts = INITIAL_SIZE;
    int applesEaten;
    int appleX;
    int appleY;
    char direction = 'D';
    boolean running = false;
    Timer timer;
    Random random;
    ArrayList<SquareUnit> squareUnitsArray = new ArrayList<>();

    GamePanelV3() {
        random = new Random();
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

        SquareUnit next = squareUnitsArray.get(1);
        if (next.getX() > x[0])
            direction = 'R';
        else if (next.getX() < x[0])
            direction = 'L';
        else if (next.getY() < y[0])
            direction = 'U';
        else
            direction = 'D';
    }

    public void startGame() {
        newApple();
        running = true;
        timer = new Timer(DELAY,this);
        timer.start();
    }
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    public void draw(Graphics g) {
        if(running) {
            g.setColor(new Color(255, 0, 0));
            g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);

            //shows the number of each square unit
            g.setColor(new Color(255, 255, 255));
            g.setFont(new Font("Ink Free", Font.BOLD, 20));
            for (SquareUnit current : squareUnitsArray) {
                if (current != null)
                    g.drawString(String.valueOf(current.getN()), current.getX(), current.getY() + UNIT_SIZE / 2);
                else
                    break;
            }
            for(int i = 1; i < bodyParts; i++) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0, 150, 0));
                g2.setStroke(new BasicStroke(UNIT_SIZE - 10));
                int centerX = x[i] + UNIT_SIZE / 2;
                int centerY = y[i] + UNIT_SIZE / 2;
                int centerX2 = x[i - 1] + UNIT_SIZE / 2;
                int centerY2 = y[i - 1] + UNIT_SIZE / 2;
                g2.drawLine(centerX, centerY, centerX2, centerY2);
            }
            g.setColor(Color.white);
            g.setFont( new Font("Ink Free", Font.BOLD, 40));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Score: " + applesEaten, (SCREEN_WIDTH - metrics.stringWidth("Score: " + applesEaten)) / 2, g.getFont().getSize());
        }
        else {
            for(int i = 1; i < bodyParts; i++) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0, 150, 0));
                g2.setStroke(new BasicStroke(UNIT_SIZE - 10));
                int centerX = x[i] + UNIT_SIZE / 2;
                int centerY = y[i] + UNIT_SIZE / 2;
                int centerX2 = x[i - 1] + UNIT_SIZE / 2;
                int centerY2 = y[i - 1] + UNIT_SIZE / 2;
                g2.drawLine(centerX, centerY, centerX2, centerY2);
            }
            gameOver(g);
        }
        g.setColor(new Color(0, 50, 0)); // choose any color
        g.fillRect(x[0], y[0], UNIT_SIZE, UNIT_SIZE);
    }
    public void newApple() {
        if (!checkWin()) {
            appleX = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
            appleY = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
            for (int i = 0; i < bodyParts; i++)
                if (x[i] == appleX && y[i] == appleY)
                    newApple();
        }
    }

    public void move() {
        for(int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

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
        if((x[0] == appleX) && (y[0] == appleY)) {
            bodyParts++;
            applesEaten++;
            newApple();
            if (applesEaten < GAME_UNITS * (3 / 5.0))
                reNumberHamiltonianCycle(x[0], y[0]);
        }
    }
    public void checkCollisions() {
        if (!checkWin()) {
            //checks if head collides with body
            for (int i = bodyParts - 1; i > 0; i--) {
                if (x[0] == x[i] && y[0] == y[i]) {
                    running = false;
                    break;
                }
            }
            //check if head touches left border
            if (x[0] < 0) {
                running = false;
            }
            //check if head touches right border
            if (x[0] >= SCREEN_WIDTH) {
                running = false;
            }
            //check if head touches top border
            if (y[0] < 0) {
                running = false;
            }
            //check if head touches bottom border
            if (y[0] >= SCREEN_HEIGHT) {
                running = false;
            }

            if (!running) {
                timer.stop();
            }
        }
    }
    public void gameOver(Graphics g) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        //Score
        g.setColor(Color.white);
        g.setFont( new Font("Ink Free", Font.BOLD, 40));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("Score: " + applesEaten, (SCREEN_WIDTH - metrics1.stringWidth("Score: " + applesEaten)) / 2, g.getFont().getSize());
        //Game Over text
        g.setColor(Color.white);
        g.setFont( new Font("Ink Free", Font.BOLD, 50));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        String winOrLose = bodyParts == GAME_UNITS ? "win!" : "lose!";
        g.drawString("Game Over: You " + winOrLose, (SCREEN_WIDTH - metrics2.stringWidth("Game Over")) / 2, SCREEN_HEIGHT / 2);
    }

    private int getSquareUnitNumber(int x, int y) {
        for (SquareUnit squareUnit : squareUnitsArray) {
            if (squareUnit.getX() == x && squareUnit.getY() == y)
                return squareUnit.getN();
        }
        return -1;
    }

    private boolean specialCheckCollision(int newX, int newY) {
        int start = 0;
        for (int i = 0; i < squareUnitsArray.size(); i++) {
            if (squareUnitsArray.get(i).getX() == x[0] && squareUnitsArray.get(i).getY() == y[0]) {
                start = i;
                break;
            }
        }
        int end = 0;
        for (int i = start; i < squareUnitsArray.size(); i++) {
            if (squareUnitsArray.get(i).getX() == newX && squareUnitsArray.get(i).getY() == newY) {
                end = i;
                break;
            }
        }
        for (int i = start; i <= end; i++) {
            int currentX = squareUnitsArray.get(i).getX();
            int currentY = squareUnitsArray.get(i).getY();
            for (int j = bodyParts - 1; j > 0; j--) {
                if (currentX == x[j] && currentY == y[j])
                    return false;
            }
        }
        return true;
    }

    public int countSkip(int newX, int newY) {
        int start = 0;
        for (int i = 0; i < squareUnitsArray.size(); i++) {
            if (squareUnitsArray.get(i).getX() == x[0] && squareUnitsArray.get(i).getY() == y[0]) {
                start = i;
                break;
            }
        }
        int end = 0;
        for (int i = start; i < squareUnitsArray.size(); i++) {
            if (squareUnitsArray.get(i).getX() == newX && squareUnitsArray.get(i).getY() == newY) {
                end = i;
                break;
            }
        }
        return end - start;
    }

    public void SnekBot() {
        if (applesEaten < GAME_UNITS * (3 / 5.0)) {
            int target;
            if (getSquareUnitNumber(x[0], y[0]) < getSquareUnitNumber(appleX, appleY))
                target = getSquareUnitNumber(appleX, appleY);
            else
                target = GAME_UNITS;

            int[] pathSkip = new int[4];
            pathSkip[0] = countSkip(x[0] + UNIT_SIZE, y[0]);//right
            pathSkip[1] = countSkip(x[0] - UNIT_SIZE, y[0]);//left
            pathSkip[2] = countSkip(x[0], y[0] - UNIT_SIZE);//up
            pathSkip[3] = countSkip(x[0], y[0] + UNIT_SIZE);//down
            char[] directions = {'R', 'L', 'U', 'D'};

            for (int i = 0; i < pathSkip.length - 1; i++) {
                for (int j = 0; j < pathSkip.length - i - 1; j++) {
                    if (pathSkip[j] > pathSkip[j + 1]) {
                        int temp = pathSkip[j];
                        pathSkip[j] = pathSkip[j + 1];
                        pathSkip[j + 1] = temp;

                        char temp2 = directions[j];
                        directions[j] = directions[j + 1];
                        directions[j + 1] = temp2;
                    }
                }
            }

            for (int i = 3; i >= 0; i--) {
                switch(directions[i]) {
                    case 'R':
                        int newX = x[0] + UNIT_SIZE;
                        if (getSquareUnitNumber(newX, y[0]) >= getSquareUnitNumber(x[0], y[0]) && getSquareUnitNumber(newX, y[0]) <= target && specialCheckCollision(newX, y[0])) {
                            direction = 'R';
                            return;
                        }
                        break;
                    case 'L':
                        int newX2 = x[0] - UNIT_SIZE;
                        if (getSquareUnitNumber(newX2, y[0]) >= getSquareUnitNumber(x[0], y[0]) && getSquareUnitNumber(newX2, y[0]) <= target && specialCheckCollision(newX2, y[0])) {
                            direction = 'L';
                            return;
                        }
                        break;
                    case 'U':
                        int newY = y[0] - UNIT_SIZE;
                        if (getSquareUnitNumber(x[0], newY) >= getSquareUnitNumber(x[0], y[0]) && getSquareUnitNumber(x[0], newY) <= target && specialCheckCollision(x[0], newY)) {
                            direction = 'U';
                            return;
                        }
                        break;
                    case 'D':
                        int newY2 = y[0] + UNIT_SIZE;
                        if (getSquareUnitNumber(x[0], newY2) >= getSquareUnitNumber(x[0], y[0]) && getSquareUnitNumber(x[0], newY2) <= target && specialCheckCollision(x[0], newY2)) {
                            direction = 'D';
                            return;
                        }
                        break;
                }
            }
        }
        for (int i = 0; i < squareUnitsArray.size() - 1; i++) {
            if (squareUnitsArray.get(i).getX() == x[0] && squareUnitsArray.get(i).getY() == y[0]) {
                SquareUnit next = squareUnitsArray.get(i + 1);
                if (next.getX() > x[0])
                    direction = 'R';
                else if (next.getX() < x[0])
                    direction = 'L';
                else if (next.getY() < y[0])
                    direction = 'U';
                else if (next.getY() > y[0])
                    direction = 'D';
                return;
            }
            if (i == squareUnitsArray.size() - 2) {
                SquareUnit next = squareUnitsArray.getFirst();
                if (next.getX() > x[0])
                    direction = 'R';
                else if (next.getX() < x[0])
                    direction = 'L';
                else if (next.getY() < y[0])
                    direction = 'U';
                else if (next.getY() > y[0])
                    direction = 'D';
                return;
            }
        }
    }

    public boolean checkWin() {
        if (bodyParts == GAME_UNITS) {
            running = false;
            timer.stop();
            return true;
        }
        return false;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        for (int i = 0; i < movesPerTimerEvent && running; i++) {
            checkWin();
            if (!running)
                return;
            move();
            checkApple();
            checkCollisions();
            SnekBot();
        }
        repaint();
    }

    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch(e.getKeyCode()) {
                case KeyEvent.VK_LEFT, KeyEvent.VK_A:
                    if(direction != 'R') {
                        direction = 'L';
                    }
                    break;
                case KeyEvent.VK_RIGHT, KeyEvent.VK_D:
                    if(direction != 'L') {
                        direction = 'R';
                    }
                    break;
                case KeyEvent.VK_UP, KeyEvent.VK_W:
                    if(direction != 'D') {
                        direction = 'U';
                    }
                    break;
                case KeyEvent.VK_DOWN, KeyEvent.VK_S:
                    if(direction != 'U') {
                        direction = 'D';
                    }
                    break;
                case KeyEvent.VK_OPEN_BRACKET:
                    movesPerTimerEvent = Math.max(1, movesPerTimerEvent - 5);
                    break;
                case KeyEvent.VK_CLOSE_BRACKET:
                    movesPerTimerEvent = Math.min(1000, movesPerTimerEvent + 5);
                    break;
            }
        }
    }
    // Maze Based Generation
    private void generateHamiltonianCycle() {
        int rows = SCREEN_HEIGHT / UNIT_SIZE;
        int cols = SCREEN_WIDTH / UNIT_SIZE;

        int mazeRows = rows / 2;
        int mazeCols = cols / 2;
        boolean[][] rightPassages = new boolean[mazeRows][Math.max(0, mazeCols - 1)];
        boolean[][] downPassages = new boolean[Math.max(0, mazeRows - 1)][mazeCols];
        generateRandomMaze(mazeRows, mazeCols, rightPassages, downPassages);

        ArrayList<ArrayList<Integer>> graph = new ArrayList<>();
        for (int i = 0; i < rows * cols; i++)
            graph.add(new ArrayList<>());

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
                    addCycleEdge(graph, topLeft, topRight);
                if (!hasLeftPassage)
                    addCycleEdge(graph, topLeft, bottomLeft);

                if (hasRightPassage) {
                    addCycleEdge(graph, topRight, topLeft + 2);
                    addCycleEdge(graph, bottomRight, bottomLeft + 2);
                } else {
                    addCycleEdge(graph, topRight, bottomRight);
                }

                if (hasDownPassage) {
                    addCycleEdge(graph, bottomLeft, bottomLeft + cols);
                    addCycleEdge(graph, bottomRight, bottomRight + cols);
                } else {
                    addCycleEdge(graph, bottomLeft, bottomRight);
                }
            }
        }

        if (!traceMazeCycle(graph, rows, cols))
            throw new IllegalStateException("Random maze did not produce a Hamiltonian cycle");
    }

    private void generateRandomMaze(int rows, int cols, boolean[][] rightPassages, boolean[][] downPassages) {
        boolean[][] visited = new boolean[rows][cols];
        ArrayList<int[]> frontier = new ArrayList<>();
        int startX = random.nextInt(cols);
        int startY = random.nextInt(rows);
        visited[startY][startX] = true;
        addMazeFrontier(startX, startY, visited, frontier, rows, cols);

        while (!frontier.isEmpty()) {
            int[] edge = frontier.remove(random.nextInt(frontier.size()));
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
        int[] dx = {0, 1, 0, -1};
        int[] dy = {-1, 0, 1, 0};
        for (int direction = 0; direction < dx.length; direction++) {
            int nextX = x + dx[direction];
            int nextY = y + dy[direction];
            if (nextX >= 0 && nextX < cols && nextY >= 0 && nextY < rows && !visited[nextY][nextX])
                frontier.add(new int[]{x, y, nextX, nextY});
        }
    }

    private void addCycleEdge(ArrayList<ArrayList<Integer>> graph, int first, int second) {
        graph.get(first).add(second);
        graph.get(second).add(first);
    }

    private boolean traceMazeCycle(ArrayList<ArrayList<Integer>> graph, int rows, int cols) {
        int total = rows * cols;
        int start = random.nextInt(total);
        int current = start;
        int previous = -1;
        boolean[] visited = new boolean[total];
        ArrayList<SquareUnit> cycle = new ArrayList<>(total);

        for (int step = 0; step < total; step++) {
            if (visited[current] || graph.get(current).size() != 2)
                return false;

            visited[current] = true;
            cycle.add(new SquareUnit((current % cols) * UNIT_SIZE, (current / cols) * UNIT_SIZE, step + 1));

            ArrayList<Integer> neighbors = graph.get(current);
            int next;
            if (previous == -1) {
                next = neighbors.get(random.nextInt(neighbors.size()));
            } else {
                next = neighbors.get(0) == previous ? neighbors.get(1) : neighbors.get(0);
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

        squareUnitsArray.addAll(cycle);
        return true;
    }

    private void reNumberHamiltonianCycle(int xPos, int yPos) {
        ArrayList<SquareUnit> newSquareUnitsArray = new ArrayList<>();
        int index = getSquareUnitNumber(xPos, yPos) - 1;
        for (int i = 0; i < GAME_UNITS; i++) {
            SquareUnit squareUnit = squareUnitsArray.get(index);
            squareUnit.setN(newSquareUnitsArray.size() + 1);
            newSquareUnitsArray.add(squareUnit);
            index = (index + 1) % GAME_UNITS;
        }
        Collections.copy(squareUnitsArray, newSquareUnitsArray);
    }
}
