import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class Calculator {
    public static double calculate(double firstNumber, char operator, double secondNumber) {
        switch (operator) {
            case '+':
                return firstNumber + secondNumber;
            case '-':
                return firstNumber - secondNumber;
            case '*':
                return firstNumber * secondNumber;
            case '/':
                if (secondNumber == 0) {
                    throw new ArithmeticException("Cannot divide by zero.");
                }
                return firstNumber / secondNumber;
            default:
                throw new IllegalArgumentException("Invalid operator: " + operator);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Calculator::createWindow);
    }

    private static void createWindow() {
        JFrame frame = new JFrame("Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        JTextField display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 32));
        display.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel buttons = new JPanel(new GridBagLayout());
        String[][] keys = {
            {"C", "/", "*", "-"},
            {"7", "8", "9", "+"},
            {"4", "5", "6", "="},
            {"1", "2", "3", "."},
            {"0", "", "", ""}
        };
        CalculatorState state = new CalculatorState(display);

        for (int row = 0; row < keys.length; row++) {
            for (int column = 0; column < keys[row].length; column++) {
                String key = keys[row][column];
                if (key.isEmpty()) {
                    continue;
                }

                JButton button = new JButton(key);
                button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 22));
                button.addActionListener(event -> state.press(key));

                GridBagConstraints constraints = new GridBagConstraints();
                constraints.gridx = column;
                constraints.gridy = row;
                constraints.gridwidth = row == 4 && column == 0 ? 4 : 1;
                constraints.fill = GridBagConstraints.BOTH;
                constraints.weightx = constraints.gridwidth;
                constraints.weighty = 1;
                constraints.insets = new Insets(3, 3, 3, 3);
                buttons.add(button, constraints);
            }
        }

        frame.add(display, BorderLayout.NORTH);
        frame.add(buttons, BorderLayout.CENTER);
        frame.setSize(320, 420);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static class CalculatorState {
        private final JTextField display;
        private double storedValue;
        private char pendingOperator;
        private boolean awaitingOperand;

        private CalculatorState(JTextField display) {
            this.display = display;
        }

        private void press(String key) {
            if (display.getText().equals("Error")
                    && !key.equals("C") && !key.matches("[0-9]") && !key.equals(".")) {
                return;
            }
            try {
                if (key.equals("C")) {
                    storedValue = 0;
                    pendingOperator = '\0';
                    awaitingOperand = false;
                    display.setText("0");
                } else if (key.matches("[0-9]")) {
                    enterDigit(key);
                } else if (key.equals(".")) {
                    enterDecimalPoint();
                } else if (key.equals("=")) {
                    calculateResult();
                } else {
                    selectOperator(key.charAt(0));
                }
            } catch (ArithmeticException error) {
                display.setText("Error");
                pendingOperator = '\0';
                awaitingOperand = true;
            }
        }

        private void enterDigit(String digit) {
            if (awaitingOperand || display.getText().equals("Error")) {
                display.setText(digit);
                awaitingOperand = false;
            } else if (display.getText().equals("0")) {
                display.setText(digit);
            } else {
                display.setText(display.getText() + digit);
            }
        }

        private void enterDecimalPoint() {
            if (awaitingOperand || display.getText().equals("Error")) {
                display.setText("0.");
                awaitingOperand = false;
            } else if (!display.getText().contains(".")) {
                display.setText(display.getText() + ".");
            }
        }

        private void selectOperator(char operator) {
            double currentValue = Double.parseDouble(display.getText());
            if (pendingOperator != '\0' && !awaitingOperand) {
                currentValue = applyOperation(currentValue);
                display.setText(format(currentValue));
            }
            storedValue = currentValue;
            pendingOperator = operator;
            awaitingOperand = true;
        }

        private void calculateResult() {
            if (pendingOperator == '\0' || awaitingOperand) {
                return;
            }
            double result = applyOperation(Double.parseDouble(display.getText()));
            display.setText(format(result));
            pendingOperator = '\0';
            awaitingOperand = true;
        }

        private double applyOperation(double secondValue) {
            return calculate(storedValue, pendingOperator, secondValue);
        }

        private String format(double value) {
            if (Double.isFinite(value) && value == Math.rint(value)) {
                return String.format("%.0f", value);
            }
            return Double.toString(value);
        }
    }
}
