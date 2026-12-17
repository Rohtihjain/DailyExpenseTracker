package com.expensetracker;

import com.expensetracker.service.ExpenseService;
import com.expensetracker.storage.CsvExpenseRepository;
import com.expensetracker.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Application entry point for the Daily Expense Tracker.
 */
public class App {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look & Feel if system L&F is unavailable
        }

        SwingUtilities.invokeLater(() -> {
            try {
                Path dataDir = Paths.get("data");
                CsvExpenseRepository repository = new CsvExpenseRepository(dataDir);
                ExpenseService service = new ExpenseService(repository);
                MainFrame frame = new MainFrame(service);
                frame.setVisible(true);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                        null,
                        "Unable to initialize application storage:\n" + ex.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
