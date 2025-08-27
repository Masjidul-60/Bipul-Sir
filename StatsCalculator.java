import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class StatsCalculator extends JFrame {

    private JTextField inputField;
    private JTextArea outputArea;

    public StatsCalculator() {
        setTitle("📊 Stats Calculator");
        setSize(700, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        // Main background
        getContentPane().setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(new Color(30, 33, 36));

        // ================= Input Panel =================
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBackground(new Color(43, 43, 43));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel inputLabel = new JLabel("Enter numbers (comma or space separated): ");
        inputLabel.setForeground(Color.WHITE);
        inputLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        inputField = new JTextField();
        inputField.setFont(new Font("Consolas", Font.PLAIN, 22));
        inputField.setBackground(new Color(60, 63, 65));
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(Color.WHITE);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(75, 110, 175), 2, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        inputPanel.add(inputLabel, BorderLayout.NORTH);
        inputPanel.add(inputField, BorderLayout.CENTER);
        getContentPane().add(inputPanel, BorderLayout.NORTH);

        // ================= Button Panel =================
        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        buttonPanel.setBackground(new Color(30, 33, 36));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Create buttons
        JButton meanButton = createButton("Mean");
        JButton medianButton = createButton("Median");
        JButton mode25Button = createButton("Mode 25%");
        JButton mode50Button = createButton("Mode 50%");
        JButton mode75Button = createButton("Mode 75%");
        JButton mode100Button = createButton("Mode 100%");
        JButton clearButton = createButton("Clear");
        clearButton.setBackground(new Color(200, 70, 70));

        // Add buttons
        buttonPanel.add(meanButton);
        buttonPanel.add(medianButton);
        buttonPanel.add(mode25Button);
        buttonPanel.add(mode50Button);
        buttonPanel.add(mode75Button);
        buttonPanel.add(mode100Button);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBackground(new Color(30, 33, 36));
        centerWrapper.add(buttonPanel, BorderLayout.CENTER);

        JPanel clearWrapper = new JPanel();
        clearWrapper.setBackground(new Color(30, 33, 36));
        clearWrapper.add(clearButton);

        centerWrapper.add(clearWrapper, BorderLayout.SOUTH);

        getContentPane().add(centerWrapper, BorderLayout.CENTER);

        // ================= Output Panel =================
        outputArea = new JTextArea(10, 50);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 20));
        outputArea.setEditable(false);
        outputArea.setBackground(new Color(43, 43, 43));
        outputArea.setForeground(Color.WHITE);
        outputArea.setBorder(BorderFactory.createLineBorder(new Color(75, 110, 175), 3, true));
        outputArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setPreferredSize(new Dimension(680, 200));
        getContentPane().add(scrollPane, BorderLayout.SOUTH);

        // ================= Button Actions =================
        meanButton.addActionListener(e -> calculateMean());
        medianButton.addActionListener(e -> calculateMedian());
        mode25Button.addActionListener(e -> calculateMode(0.25));
        mode50Button.addActionListener(e -> calculateMode(0.50));
        mode75Button.addActionListener(e -> calculateMode(0.75));
        mode100Button.addActionListener(e -> calculateMode(1.00));
        clearButton.addActionListener(e -> clearFields());
    }

    // Helper: Styled Button
    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(75, 110, 175));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setPreferredSize(new Dimension(150, 50));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(btn.getBackground().brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(75, 110, 175));
            }
        });
        return btn;
    }

    // Parse input numbers
    private List<Double> parseInput() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return null;

        String[] parts = text.split("[,\\s]+");
        List<Double> numbers = new ArrayList<>();
        try {
            for (String part : parts) {
                numbers.add(Double.parseDouble(part));
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "❌ Invalid input. Please enter numbers separated by commas or spaces.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        return numbers;
    }

    // Mean
    private void calculateMean() {
        List<Double> numbers = parseInput();
        if (numbers == null) return;

        double sum = 0;
        for (double num : numbers) sum += num;
        double mean = sum / numbers.size();

        appendOutput("Mean: " + String.format("%.3f", mean));
    }

    // Median
    private void calculateMedian() {
        List<Double> numbers = parseInput();
        if (numbers == null) return;

        Collections.sort(numbers);
        double median;
        int n = numbers.size();
        if (n % 2 == 1) {
            median = numbers.get(n / 2);
        } else {
            median = (numbers.get(n / 2 - 1) + numbers.get(n / 2)) / 2;
        }

        appendOutput("Median: " + String.format("%.3f", median));
    }

    // Mode with threshold
    private void calculateMode(double thresholdPercent) {
        List<Double> numbers = parseInput();
        if (numbers == null) return;

        Map<Double, Integer> freqMap = new HashMap<>();
        for (double num : numbers) {
            freqMap.put(num, freqMap.getOrDefault(num, 0) + 1);
        }

        int n = numbers.size();
        int threshold = (int) ((thresholdPercent * n) + 0.9999); // ceil
        int maxFreq = Collections.max(freqMap.values());

        List<Double> modes = new ArrayList<>();
        for (Map.Entry<Double, Integer> entry : freqMap.entrySet()) {
            if (entry.getValue() == maxFreq && entry.getValue() >= threshold) {
                modes.add(entry.getKey());
            }
        }

        if (modes.isEmpty()) {
            appendOutput("Mode " + (int)(thresholdPercent*100) + "% → No mode (frequency < " + (int)(thresholdPercent*100) + "%)");
        } else {
            appendOutput("Mode " + (int)(thresholdPercent*100) + "% → " + modes + " (freq = " + maxFreq + ")");
        }
    }

    // Append results instead of replacing
    private void appendOutput(String text) {
        outputArea.append(text + "\n");
    }

    private void clearFields() {
        inputField.setText("");
        outputArea.setText("");
    }

    // Main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StatsCalculator calc = new StatsCalculator();
            calc.setVisible(true);
        });
    }
}
