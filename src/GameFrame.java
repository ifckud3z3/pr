import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class GameFrame extends JFrame {
    public GameFrame() {
        setTitle("Bus Out - Уровень");
        setSize(589, 1050);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        add(new GamePanel(this));
        setVisible(true);
    }
}

class Bus {
    int id;
    int row;
    int col;
    int x;
    int y;
    int w;
    int h;
    boolean movingToSlot = false;
    boolean inSlot = false;

    Bus(int id, int row, int col, int x, int y, int w, int h) {
        this.id = id;
        this.row = row;
        this.col = col;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    Rectangle getBounds() {
        return new Rectangle(x, y, w, h);
    }
}

class GamePanel extends JPanel {
    private final JFrame parentFrame;
    private BufferedImage backgroundImg;
    private BufferedImage busImg;
    private BufferedImage guyImg;
    private BufferedImage restartButtonImg;
    private BufferedImage closeButtonImg;

    // Сетка парковки: 4 строки, 4 столбца (0 = свободно)
    private final int rows = 4;
    private final int cols = 4;
    private final int[][] grid = new int[rows][cols];

    // Увеличенный размер клетки и автобуса (спрайт 60x60 масштабируется до 95x95)
    private final int cellSize = 95;
    private final int gridStartX = 104;
    private final int gridStartY = 470;
    private final int busW = cellSize;
    private final int busH = cellSize;

    private final List<Bus> buses = new ArrayList<>();

    // Фиксированная целевая точка для расчёта движения
    private final int targetX = 360;
    private final int targetY = 160;

    // Кнопки на экране уровня
    private final Rectangle restartBounds = new Rectangle(370, 20, 100, 100);
    private final Rectangle exitBounds = new Rectangle(475, 20, 100, 100);

    public GamePanel(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        try {
            backgroundImg = ImageIO.read(new File("src/img/backgroung.png"));
            busImg = ImageIO.read(new File("src/img/yellow_bus.png"));
            guyImg = ImageIO.read(new File("src/img/blue_guy.png"));
            restartButtonImg = ImageIO.read(new File("src/img/restart_button.png"));
            closeButtonImg = ImageIO.read(new File("src/img/close_button.png"));
        } catch (Exception e) {
            throw new RuntimeException("Ошибка загрузки спрайтов уровня из src/img", e);
        }

        // Расставляем автобусы по клеткам (каждый занимает 1 клетку)
        addBus(0, 0);
        addBus(0, 2);
        addBus(1, 1);
        addBus(2, 0);
        addBus(1, 1); // занята — не добавится

        Timer moveTimer = new Timer(16, e -> {
            boolean anyMoving = false;
            int speed = 6;

            for (Bus bus : buses) {
                if (!bus.movingToSlot) continue;
                anyMoving = true;

                if (bus.x < targetX) bus.x = Math.min(bus.x + speed, targetX);
                if (bus.x > targetX) bus.x = Math.max(bus.x - speed, targetX);
                if (bus.y < targetY) bus.y = Math.min(bus.y + speed, targetY);
                if (bus.y > targetY) bus.y = Math.max(bus.y - speed, targetY);

                if (bus.x == targetX && bus.y == targetY) {
                    bus.movingToSlot = false;
                    bus.inSlot = true;
                }
            }

            if (anyMoving) {
                repaint();
            }
        });
        moveTimer.start();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Point p = e.getPoint();

                for (Bus bus : buses) {
                    if (!bus.movingToSlot && !bus.inSlot && bus.getBounds().contains(p)) {
                        grid[bus.row][bus.col] = 0;
                        bus.movingToSlot = true;
                        return;
                    }
                }

                if (restartBounds.contains(p)) {
                    // Кнопка рестарта пока просто отрисована; логику добавим позже
                } else if (exitBounds.contains(p)) {
                    parentFrame.dispose();
                    SwingUtilities.invokeLater(MenuFrame::new);
                }
            }
        });
    }

    private boolean addBus(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            return false;
        }
        if (grid[row][col] != 0) {
            return false;
        }

        int id = buses.size() + 1;
        grid[row][col] = id;

        int x = gridStartX + col * cellSize;
        int y = gridStartY + row * cellSize;
        buses.add(new Bus(id, row, col, x, y, busW, busH));
        return true;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (backgroundImg != null) {
            g.drawImage(backgroundImg, 0, 0, getWidth(), getHeight(), this);
        }

        // Человечек рядом с зоной посадки
        if (guyImg != null) {
            g.drawImage(guyImg, 315, 165, 30, 60, this);
        }

        // Все автобусы
        for (Bus bus : buses) {
            if (busImg != null) {
                g.drawImage(busImg, bus.x, bus.y, bus.w, bus.h, this);
            }
        }

        // Кнопка рестарта (просто нарисована)
        if (restartButtonImg != null) {
            g.drawImage(restartButtonImg, restartBounds.x, restartBounds.y, restartBounds.width, restartBounds.height, this);
        }

        // Рабочая кнопка выхода
        if (closeButtonImg != null) {
            g.drawImage(closeButtonImg, exitBounds.x, exitBounds.y, exitBounds.width, exitBounds.height, this);
        }
    }
}
