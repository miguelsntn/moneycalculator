package software.ulpgc.moneycalculator.application.queen;

import software.ulpgc.moneycalculator.architecture.control.Command;
import software.ulpgc.moneycalculator.architecture.model.Currency;
import software.ulpgc.moneycalculator.architecture.model.Money;
import software.ulpgc.moneycalculator.architecture.ui.CurrencyDialog;
import software.ulpgc.moneycalculator.architecture.ui.MoneyDialog;
import software.ulpgc.moneycalculator.architecture.ui.MoneyDisplay;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.awt.FlowLayout.CENTER;

public class Desktop extends JFrame {
    private final Map<String, Command> commands;
    private final List<Currency> currencies;
    private JTextField inputAmount;
    private JComboBox<Currency> inputCurrency;
    private JTextField outputAmount;
    private JComboBox<Currency> outputCurrency;

    public Desktop(List<Currency> currencies) throws HeadlessException {
        this.commands = new HashMap<>();
        this.currencies = currencies;
        this.setTitle("Money Calculator");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(800, 600);
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        this.setLayout(new BorderLayout());
        this.getContentPane().add(panel());
    }

    private JPanel panel() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(CENTER));

        panel.add(inputAmount = amountInput());
        panel.add(inputCurrency = currencySelector());
        panel.add(swapButton());
        panel.add(outputCurrency = currencySelector());
        panel.add(outputAmount = amountOutput());

        return panel;
    }

    private Component swapButton() {
        JButton button = new JButton("<->");
        button.addActionListener(e -> {
            Currency input = inputCurrency.getItemAt(inputCurrency.getSelectedIndex());
            Currency output = outputCurrency.getItemAt(outputCurrency.getSelectedIndex());
            inputCurrency.setSelectedItem(output);
            outputCurrency.setSelectedItem(input);
            calculate();
        });
        return button;
    }

    private JTextField amountInput() {
        JTextField textField = new JTextField(10);
        textField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                calculate();
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                calculate();
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                calculate();
            }
        });
        return textField;
    }

    private void calculate() {
        if (commands.containsKey("exchange")) {
            commands.get("exchange").execute();
        }
    }

    private JTextField amountOutput() {
        JTextField textField = new JTextField(10);
        textField.setEditable(false);
        return textField;
    }

    private JComboBox<Currency> currencySelector() {
        JComboBox<Currency> combo = new JComboBox<>(toArray(currencies));
        combo.addActionListener(e -> calculate());
        return combo;
    }

    private Currency[] toArray(List<Currency> currencies) {
        return currencies.toArray(new Currency[0]);
    }

    public void addCommand(String name, Command command) {
        this.commands.put(name, command);
    }

    public MoneyDialog moneyDialog() {
        return () -> {
            try {
                String text = inputAmount.getText();
                if (text.isEmpty() || !text.matches("-?\\d+(\\.\\d+)?")) {
                    return new Money(0, inputCurrency());
                }
                return new Money(inputAmount(), inputCurrency());
            } catch (NumberFormatException e) {
                return new Money(0, inputCurrency());
            }
        };
    }

    public CurrencyDialog currencyDialog() {
        return this::outputCurrency;
    }

    public MoneyDisplay moneyDisplay() {
        return money -> outputAmount.setText(String.format("%.2f", money.amount()));
    }

    private double inputAmount() {
        return toDouble(inputAmount.getText());
    }

    private double toDouble(String text) {
        return Double.parseDouble(text);
    }

    private Currency inputCurrency() {
        return (Currency) inputCurrency.getSelectedItem();
    }

    private Currency outputCurrency() {
        return (Currency) outputCurrency.getSelectedItem();
    }
}
