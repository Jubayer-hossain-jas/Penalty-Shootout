package GUI;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class FootballGame extends JFrame {

    int score = 0;
    int shots = 0;

    JLabel scoreLabel;
    JLabel resultLabel;

    JButton left, center, right;

    GamePanel gamePanel;

    Timer timer;

    double progress = 0;

    boolean animating = false;
    boolean shotFinished = false;
    boolean saved = false;

    String shotDirection = "Center";
    String keeperDirection = "Center";

    // CONSTRUCTOR
    FootballGame() {

        setTitle("Football Penalty Shootout");
        setSize(1000, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // TITLE
        JLabel title = new JLabel(
                "FOOTBALL PENALTY SHOOTOUT",
                JLabel.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setBackground(new Color(0, 65, 35));

        title.setPreferredSize(new Dimension(1000, 65));

        add(title, BorderLayout.NORTH);

        // STADIUM
        gamePanel = new GamePanel();

        add(gamePanel, BorderLayout.CENTER);

        // BOTTOM DASHBOARD
        JPanel bottom = new JPanel();

        bottom.setLayout(new BorderLayout(10, 10));
        bottom.setBackground(new Color(12, 25, 32));

        bottom.setBorder(
                BorderFactory.createEmptyBorder(12, 18, 12, 18));

        // RESULT
        resultLabel = new JLabel(
                "CHOOSE YOUR SHOT DIRECTION!",
                JLabel.CENTER);

        resultLabel.setFont(
                new Font("Arial", Font.BOLD, 18));

        resultLabel.setForeground(Color.WHITE);
        resultLabel.setOpaque(true);
        resultLabel.setBackground(new Color(30, 65, 55));

        resultLabel.setBorder(
                BorderFactory.createEmptyBorder(12, 10, 12, 10));

        bottom.add(resultLabel, BorderLayout.NORTH);

        // BUTTONS
        JPanel buttons = new JPanel(
                new GridLayout(1, 3, 12, 5));

        buttons.setBackground(new Color(12, 25, 32));

        left = new JButton("LEFT");
        center = new JButton("CENTER");
        right = new JButton("RIGHT");

        styleButton(left);
        styleButton(center);
        styleButton(right);

        buttons.add(left);
        buttons.add(center);
        buttons.add(right);

        bottom.add(buttons, BorderLayout.CENTER);

        // SCOREBOARD
        JPanel scorePanel = new JPanel(
                new BorderLayout());

        scorePanel.setBackground(new Color(0, 85, 40));

        scoreLabel = new JLabel(
                "SCORE: 0       SHOTS: 0/5",
                JLabel.CENTER);

        scoreLabel.setFont(
                new Font("Arial", Font.BOLD, 20));

        scoreLabel.setForeground(Color.YELLOW);

        JButton reset = new JButton("RESET GAME");

        reset.setFont(new Font("Arial", Font.BOLD, 15));
        reset.setBackground(new Color(210, 65, 45));
        reset.setForeground(Color.WHITE);
        reset.setFocusPainted(false);

        scorePanel.add(scoreLabel, BorderLayout.CENTER);
        scorePanel.add(reset, BorderLayout.EAST);

        bottom.add(scorePanel, BorderLayout.SOUTH);

        add(bottom, BorderLayout.SOUTH);

        // BUTTON ACTIONS
        left.addActionListener(e -> shoot("Left"));

        center.addActionListener(e -> shoot("Center"));

        right.addActionListener(e -> shoot("Right"));

        reset.addActionListener(e -> resetGame());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // BUTTON DESIGN
    void styleButton(JButton button) {

        button.setFont(
                new Font("Arial", Font.BOLD, 18));

        button.setBackground(new Color(0, 110, 220));
        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(100, 190, 255), 2),
                        BorderFactory.createEmptyBorder(
                                12, 20, 12, 20)));

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR));
    }

    // SHOOT METHOD
    void shoot(String direction) {

        if (shots >= 5 || animating) {
            return;
        }

        shotDirection = direction;

        String[] directions = {
                "Left", "Center", "Right"
        };

        int random = (int)(Math.random() * 3);

        keeperDirection = directions[random];

        saved = shotDirection.equals(keeperDirection);

        shots++;

        progress = 0;
        animating = true;
        shotFinished = false;

        left.setEnabled(false);
        center.setEnabled(false);
        right.setEnabled(false);

        resultLabel.setText("SHOOTING...!");

        // BALL AND GOALKEEPER ANIMATION
        timer = new Timer(16, e -> {

            progress += 0.018;

            if (progress >= 1) {

                progress = 1;

                timer.stop();

                animating = false;
                shotFinished = true;

                if (saved) {

                    resultLabel.setText(
                            "SAVED! GOALKEEPER STOPPED THE BALL!");

                } else {

                    score++;

                    resultLabel.setText(
                            "GOAL! AMAZING SHOT!");
                }

                updateScore();

                if (shots == 5) {

                    resultLabel.setText(
                            "GAME OVER! FINAL SCORE: "
                                    + score + "/5");

                } else {

                    left.setEnabled(true);
                    center.setEnabled(true);
                    right.setEnabled(true);
                }
            }

            gamePanel.repaint();
        });

        timer.start();
    }

    // UPDATE SCORE
    void updateScore() {

        scoreLabel.setText(
                "SCORE: " + score +
                "       SHOTS: " + shots + "/5");
    }

    // RESET GAME
    void resetGame() {

        if (timer != null) {
            timer.stop();
        }

        score = 0;
        shots = 0;

        progress = 0;

        animating = false;
        shotFinished = false;
        saved = false;

        shotDirection = "Center";
        keeperDirection = "Center";

        resultLabel.setText(
                "CHOOSE YOUR SHOT DIRECTION!");

        updateScore();

        left.setEnabled(true);
        center.setEnabled(true);
        right.setEnabled(true);

        gamePanel.repaint();
    }

    // GAME PANEL
    class GamePanel extends JPanel {

        GamePanel() {
            setBackground(Color.BLACK);
        }

        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D)g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            // SCALE GRAPHICS
            double sx = getWidth() / 900.0;
            double sy = getHeight() / 520.0;

            g2.scale(sx, sy);

            // DRAW STADIUM
            drawStadium(g2);

            // DRAW FIELD
            drawField(g2);

            // DRAW GOAL
            drawGoal(g2);

            // DRAW GOALKEEPER
            drawGoalkeeper(g2);

            // DRAW FOOTBALL
            drawBall(g2);

            g2.dispose();
        }

        // STADIUM
        void drawStadium(Graphics2D g2) {

            GradientPaint sky = new GradientPaint(
                    0, 0, new Color(3, 10, 35),
                    0, 200, new Color(35, 75, 115));

            g2.setPaint(sky);
            g2.fillRect(0, 0, 900, 520);

            // CROWD
            Color[] colors = {
                    Color.RED,
                    Color.YELLOW,
                    Color.BLUE,
                    Color.WHITE,
                    Color.PINK,
                    Color.ORANGE,
                    Color.CYAN
            };

            for (int i = 0; i < 650; i++) {

                int x = (i * 37) % 900;
                int y = 45 + (i * 17) % 125;

                g2.setColor(colors[i % colors.length]);

                g2.fillOval(x, y, 6, 6);
            }

            // FLOODLIGHTS
            g2.setColor(Color.WHITE);

            for (int i = 0; i < 7; i++) {

                g2.fillOval(20 + i * 13, 12, 9, 9);

                g2.fillOval(790 + i * 13, 12, 9, 9);
            }

            // STADIUM LIGHT GLOW
            g2.setColor(new Color(255, 255, 180, 30));

            g2.fillOval(0, 0, 200, 180);
            g2.fillOval(700, 0, 200, 180);

            // TITLE
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 20));

            g2.drawString("PENALTY KICK", 25, 35);
        }

        // FOOTBALL FIELD
        void drawField(Graphics2D g2) {

            GradientPaint grass = new GradientPaint(
                    0, 175, new Color(75, 190, 65),
                    0, 520, new Color(0, 90, 30));

            g2.setPaint(grass);

            g2.fillRect(0, 175, 900, 345);

            // GRASS STRIPES
            for (int i = 0; i < 9; i++) {

                if (i % 2 == 0) {

                    g2.setColor(
                            new Color(255, 255, 255, 20));

                    g2.fillRect(
                            i * 100, 175, 100, 345);
                }
            }

            // FIELD LINES
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(3));

            g2.drawRect(20, 195, 860, 310);

            // PENALTY AREA
            g2.drawRect(175, 175, 550, 180);

            // PENALTY SPOT
            g2.fillOval(445, 430, 10, 10);
        }

        // GOALPOST AND NET
        void drawGoal(Graphics2D g2) {

            int gx = 250;
            int gy = 115;

            int gw = 400;
            int gh = 195;

            // NET
            g2.setColor(new Color(240, 245, 255, 190));

            g2.setStroke(new BasicStroke(1));

            for (int x = gx + 15; x < gx + gw; x += 20) {

                g2.drawLine(x, gy, x, gy + gh);
            }

            for (int y = gy + 15; y < gy + gh; y += 20) {

                g2.drawLine(gx, y, gx + gw, y);
            }

            // GOAL FRAME
            g2.setColor(Color.WHITE);

            g2.setStroke(new BasicStroke(9));

            g2.drawLine(gx, gy, gx + gw, gy);

            g2.drawLine(gx, gy, gx, gy + gh);

            g2.drawLine(
                    gx + gw, gy,
                    gx + gw, gy + gh);

            // CROSSBAR SHADOW
            g2.setColor(new Color(0, 0, 0, 70));

            g2.setStroke(new BasicStroke(3));

            g2.drawLine(
                    gx + 5, gy + 7,
                    gx + gw - 5, gy + 7);
        }

        // GOALKEEPER
        void drawGoalkeeper(Graphics2D g2) {

            double t = 0;

            if (shots > 0) {

                t = progress;
            }

            double smooth = t * t * (3 - 2 * t);

            int startX = 450;
            int targetX = 450;

            if (keeperDirection.equals("Left")) {
                targetX = 330;
            }

            if (keeperDirection.equals("Right")) {
                targetX = 570;
            }

            int x = (int)(
                    startX + (targetX - startX) * smooth);

            double angle = 0;

            if (shots > 0) {

                if (keeperDirection.equals("Left")) {
                    angle = -0.55 * smooth;
                }

                if (keeperDirection.equals("Right")) {
                    angle = 0.55 * smooth;
                }
            }

            // SHADOW
            g2.setColor(new Color(0, 0, 0, 65));

            g2.fillOval(x - 45, 300, 90, 15);

            Graphics2D p = (Graphics2D)g2.create();

            p.rotate(angle, x, 220);

            // LEGS
            p.setColor(new Color(20, 25, 35));

            p.setStroke(new BasicStroke(18));

            p.drawLine(x - 12, 255, x - 35, 305);
            p.drawLine(x + 12, 255, x + 35, 305);

            // SHOES
            p.setColor(Color.WHITE);

            p.setStroke(new BasicStroke(9));

            p.drawLine(x - 35, 305, x - 50, 308);
            p.drawLine(x + 35, 305, x + 50, 308);

            // BODY
            p.setColor(new Color(0, 170, 65));

            p.fillRoundRect(
                    x - 30, 175, 60, 85, 15, 15);

            // JERSEY NUMBER
            p.setColor(Color.WHITE);

            p.setFont(new Font("Arial", Font.BOLD, 22));

            p.drawString("1", x - 7, 225);

            // ARMS
            int arm = 0;

            if (keeperDirection.equals("Left")) {
                arm = -30;
            }

            if (keeperDirection.equals("Right")) {
                arm = 30;
            }

            p.setColor(new Color(0, 170, 65));

            p.setStroke(new BasicStroke(15));

            p.drawLine(
                    x - 22, 190,
                    x - 65 + arm, 225);

            p.drawLine(
                    x + 22, 190,
                    x + 65 + arm, 225);

            // GLOVES
            p.setColor(Color.WHITE);

            p.fillOval(x - 80 + arm, 213, 27, 27);

            p.fillOval(x + 53 + arm, 213, 27, 27);

            // HEAD
            p.setColor(new Color(255, 190, 145));

            p.fillOval(x - 21, 130, 42, 45);

            // HAIR
            p.setColor(new Color(30, 20, 15));

            p.fillArc(x - 21, 127, 42, 25, 0, 180);

            p.dispose();
        }

        // FOOTBALL
        void drawFootball(
                Graphics2D g2,
                double x,
                double y,
                int size,
                double rotation) {

            Graphics2D b = (Graphics2D)g2.create();

            b.translate(x, y);
            b.rotate(rotation);

            int r = size / 2;

            // SHADOW
            b.setColor(new Color(0, 0, 0, 85));

            b.fillOval(
                    -r + 4, r - 2, size, 8);

            // BALL BASE
            b.setColor(Color.WHITE);

            b.fillOval(-r, -r, size, size);

            b.setColor(Color.BLACK);

            b.setStroke(new BasicStroke(2));

            b.drawOval(-r, -r, size, size);

            // BLACK CENTER PATTERN
            int[] px = {
                    0, -r / 2, r / 2
            };

            int[] py = {
                    -r / 3, r / 3, r / 3
            };

            Polygon pattern = new Polygon(px, py, 3);

            b.fillPolygon(pattern);

            // BLACK SIDE PANELS
            b.fillOval(-r + 3, -5, r / 2, r / 2);

            b.fillOval(r / 2 - 2, -r + 4,
                    r / 2, r / 2);

            b.fillOval(-5, r / 2 - 3,
                    r / 2, r / 2);

            b.dispose();
        }

        // BALL MOVEMENT
        void drawBall(Graphics2D g2) {

            // STARTING BALL POSITION
            double startX = 450;
            double startY = 450;

            // GOAL POSITION
            double endX = 450;
            double endY = 185;

            if (shotDirection.equals("Left")) {
                endX = 330;
            }

            if (shotDirection.equals("Right")) {
                endX = 570;
            }

            // SAVED BALL POSITION
            if (saved) {

                endY = 255;

                if (keeperDirection.equals("Left")) {
                    endX = 330;
                }

                if (keeperDirection.equals("Right")) {
                    endX = 570;
                }

                if (keeperDirection.equals("Center")) {
                    endX = 450;
                }
            }

            double x = startX;
            double y = startY;

            double t = 0;

            if (shots > 0) {

                t = progress;
            }

            // SMOOTH MOVEMENT
            double smooth = t * t * (3 - 2 * t);

            x = startX + (endX - startX) * smooth;

            // BALL FLIGHT CURVE
            y = startY + (endY - startY) * smooth
                    - 75 * Math.sin(Math.PI * smooth);

            // DISTANCE BASED BALL SIZE
            int size = (int)(38 - 17 * smooth);

            // BALL ROTATION
            double rotation = smooth * 8;

            drawFootball(
                    g2, x, y, size, rotation);
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new FootballGame();

        });
    }
}