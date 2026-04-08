import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import javax.swing.border.LineBorder;

public class GameWindow extends JFrame {

    private JButton[] cards;
    private int[] cardValues;
    private boolean[] cardFlipped;
    private boolean[] cardMatched;
    private int firstIndex = -1;
    private int secondIndex = -1;
    private boolean waiting = false;
    private int matchedCount = 0;
    private int pairsTotal;

    // Все доступные изображения (8 штук для нормального режима)
    private String[] allImageNames = {
            "AMX_40.jpg", "MS_1.jpg", "Leichttraktor.jpg", "TKS_20.jpg",
            "KV_5.jpg", "L6_40.jpg", "Major_Shatarkhanov.jpg", "SU_85.jpg",
            "Chi_Ri.jpg", "Churchill_GC.jpg", "KV_4.jpg", "P43_ter.jpg", "Sav_m_43.jpg", "VK_100.jpg", "VK_168.jpg",
            "Kolohousenka.jpg", "ELC_EVEN_90.jpg", "WT_E_100.jpg", "T95.jpg", "T18.jpg", "AMX_40_Granny.jpg",
            "M53_M55.jpg", "G_W_Tiger_P.jpg", "TOG_2.jpg", "Chi_He.jpg", "BZT_70.jpg"
    };

    private ImageIcon[] cardImages;
    private ImageIcon backImage;
    private int cardSize = 100; // Размер карточки

    public GameWindow(int pairsCount) {
        pairsTotal = pairsCount;

        // Проверяем, хватает ли у нас изображений
        if (pairsCount > allImageNames.length) {
            JOptionPane.showMessageDialog(this,
                    "Недостаточно изображений! Нужно " + pairsCount + ", есть " + allImageNames.length,
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
            dispose();
            new MenuWindow();
            return;
        }

        int totalCards = pairsCount * 2;
        cards = new JButton[totalCards];
        cardValues = new int[totalCards];
        cardFlipped = new boolean[totalCards];
        cardMatched = new boolean[totalCards];

        // Загружаем изображения (только нужное количество)
        loadImages(pairsCount);

        // Создаем пары
        for (int i = 0; i < pairsCount; i++) {
            cardValues[i * 2] = i;
            cardValues[i * 2 + 1] = i;
        }
        shuffleArray(cardValues);

        // Настраиваем размер окна в зависимости от количества карт
        setupWindowSize(pairsCount);

        setTitle("Memory Game - " + getDifficultyName(pairsCount) + " (" + pairsCount + " пар)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Создаем сетку (автоматически подбираем количество колонок)
        int cols = calculateColumns(totalCards);
        int rows = (int) Math.ceil((double) totalCards / cols);
        setLayout(new GridLayout(rows, cols, 10, 10));

        // Создаем кнопки с изображениями
        for (int i = 0; i < totalCards; i++) {
            final int idx = i;
            JButton btn = new JButton();
            btn.setIcon(backImage);
            btn.setPreferredSize(new Dimension(cardSize, cardSize));
            btn.setBorder(new LineBorder(Color.BLACK, 2));
            btn.addActionListener(e -> onCardClick(idx));
            cards[i] = btn;
            add(btn);
        }

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void setupWindowSize(int pairsCount) {
        int totalCards = pairsCount * 2;
        int cols = calculateColumns(totalCards);
        int rows = (int) Math.ceil((double) totalCards / cols);

        // Регулируем размер карточек в зависимости от количества
        if (pairsCount <= 4) {
            cardSize = 120;
            setSize(650, 500);
        } else if (pairsCount <= 8) {
            cardSize = 100;
            setSize(700, 550);
        } else if (pairsCount <= 15) {
            cardSize = 90;
            setSize(900, 700);
        } else {
            cardSize = 80;
            setSize(1200, 800);
        }
    }

    private int calculateColumns(int totalCards) {
        // Красиво располагаем карты
        if (totalCards <= 8) return 4;
        if (totalCards <= 12) return 4;
        if (totalCards <= 16) return 4;
        if (totalCards <= 20) return 5;
        return 5;
    }

    private String getDifficultyName(int pairsCount) {
        switch(pairsCount) {
            case 4: return "Легко";
            case 8: return "Нормально";
            case 15: return "Сложно";
            case 10: return "Кошмар!";
            default: return "Пользовательский";
        }
    }

    private void loadImages(int pairsCount) {
        // Загружаем рубашку
        try {
            ImageIcon tempIcon = new ImageIcon("images/back.jpg");
            Image img = tempIcon.getImage().getScaledInstance(cardSize, cardSize, Image.SCALE_SMOOTH);
            backImage = new ImageIcon(img);
        } catch (Exception e) {
            System.err.println("Не найден файл back.jpg, создаю заглушку");
            backImage = createPlaceholderImage("?");
        }

        // Загружаем изображения для карт (только нужное количество)
        cardImages = new ImageIcon[pairsCount];
        for (int i = 0; i < pairsCount; i++) {
            try {
                ImageIcon originalIcon = new ImageIcon("C:/Users/Костя/IdeaProjects/Game_on_reminding/src/resorces/images/" + allImageNames[i]);
                Image img = originalIcon.getImage().getScaledInstance(cardSize, cardSize, Image.SCALE_SMOOTH);
                cardImages[i] = new ImageIcon(img);
            } catch (Exception e) {
                System.err.println("Не найден файл: " + allImageNames[i] + ", создаю заглушку");
                cardImages[i] = createPlaceholderImage(String.valueOf(i));
            }
        }
    }

    private ImageIcon createPlaceholderImage(String text) {
        BufferedImage img = new BufferedImage(cardSize, cardSize, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setColor(Color.GRAY);
        g2d.fillRect(0, 0, cardSize, cardSize);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, cardSize / 3));
        FontMetrics fm = g2d.getFontMetrics();
        int x = (cardSize - fm.stringWidth(text)) / 2;
        int y = (cardSize - fm.getHeight()) / 2 + fm.getAscent();
        g2d.drawString(text, x, y);
        g2d.dispose();
        return new ImageIcon(img);
    }

    private void onCardClick(int idx) {
        if (waiting) return;
        if (cardMatched[idx]) return;
        if (firstIndex == idx) return;

        cardFlipped[idx] = true;
        updateCardImage(idx);

        if (firstIndex == -1) {
            firstIndex = idx;
        } else if (secondIndex == -1) {
            secondIndex = idx;
            checkMatch();
        }
    }

    private void checkMatch() {
        int val1 = cardValues[firstIndex];
        int val2 = cardValues[secondIndex];

        if (val1 == val2) {
            // Совпадение!
            cardMatched[firstIndex] = true;
            cardMatched[secondIndex] = true;
            matchedCount++;

            cards[firstIndex].setBorder(new LineBorder(Color.GREEN, 3));
            cards[secondIndex].setBorder(new LineBorder(Color.GREEN, 3));
            cards[firstIndex].setEnabled(false);
            cards[secondIndex].setEnabled(false);

            firstIndex = -1;
            secondIndex = -1;

            if (matchedCount == pairsTotal) {
                int option = JOptionPane.showConfirmDialog(this,
                        "Поздравляю! Вы выиграли!\nХотите сыграть ещё?",
                        "Победа!",
                        JOptionPane.YES_NO_OPTION);
                dispose();
                if (option == JOptionPane.YES_OPTION) {
                    new MenuWindow();
                } else {
                    System.exit(0);
                }
            }
        } else {
            // Не совпали
            waiting = true;
            Timer timer = new Timer(1000, (ActionEvent e) -> {
                cardFlipped[firstIndex] = false;
                cardFlipped[secondIndex] = false;
                updateCardImage(firstIndex);
                updateCardImage(secondIndex);

                firstIndex = -1;
                secondIndex = -1;
                waiting = false;
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    private void updateCardImage(int idx) {
        JButton btn = cards[idx];
        if (cardMatched[idx]) {
            btn.setIcon(null);
            btn.setText("✓");
            btn.setFont(new Font("Arial", Font.BOLD, cardSize / 2));
            btn.setForeground(Color.GREEN);
        } else if (cardFlipped[idx]) {
            int imageIndex = cardValues[idx];
            if (imageIndex < cardImages.length) {
                btn.setIcon(cardImages[imageIndex]);
            }
            btn.setText("");
        } else {
            btn.setIcon(backImage);
            btn.setText("");
            btn.setEnabled(true);
        }
    }

    private void shuffleArray(int[] arr) {
        for (int i = arr.length - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            int temp = arr[i];
            arr[i] = arr[j];
            arr[j] = temp;
        }
    }
}