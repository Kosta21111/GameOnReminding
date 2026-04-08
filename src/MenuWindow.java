import javax.swing.*;
import java.awt.*;

public class MenuWindow extends JFrame {

    public MenuWindow() {
        setTitle("Memory Game - Меню");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 1, 10, 10));

        // Заголовок
        JLabel titleLabel = new JLabel("Memory Game", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLabel);

        // Кнопки сложности
        JButton easyBtn = new JButton("Легко (4 пары)");
        JButton normalBtn = new JButton("Нормально (8 пар)");
        JButton hardBtn = new JButton("Сложно (15 пар)");
        JButton nightmareBtn = new JButton("Кошмар! (26 пары)");

        easyBtn.addActionListener(e -> startGame(4));
        normalBtn.addActionListener(e -> startGame(8));
        hardBtn.addActionListener(e -> startGame(15));
        nightmareBtn.addActionListener(e -> startGame(26));

        // Настройка внешнего вида кнопок
        Font buttonFont = new Font("Arial", Font.BOLD, 16);
        easyBtn.setFont(buttonFont);
        normalBtn.setFont(buttonFont);
        hardBtn.setFont(buttonFont);
        nightmareBtn.setFont(buttonFont);

        add(easyBtn);
        add(normalBtn);
        add(hardBtn);
        add(nightmareBtn);

        setVisible(true);
    }

    private void startGame(int pairsCount) {
        dispose();
        new GameWindow(pairsCount);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new MenuWindow();
        });
    }
}