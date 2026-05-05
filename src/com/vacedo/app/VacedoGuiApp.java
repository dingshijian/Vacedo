package com.vacedo.app;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import com.vacedo.app.VacedoUiActions;
import com.vacedo.datastructures.TriggerBST;
import com.vacedo.datastructures.UsageLogList;
import com.vacedo.model.UsageEvent;
import com.vacedo.persistence.UsageLogCsvStore;
import com.vacedo.validation.TriggerCatalog;

/**
 * Swing GUI for Vacedo: log usage events, view history, sorted view, and summary.
 * Launches on the Event Dispatch Thread with validated intensity input (0–10).
 */
public final class VacedoGuiApp extends JFrame {

    private static final Path DEFAULT_FILE = Path.of("vacedo_log.csv");

    private final UsageLogList log = new UsageLogList();
    private final TriggerBST triggers = new TriggerBST();
    private final JComboBox<String> triggerCombo = new JComboBox<>(TriggerCatalog.getAllowedLabels());
    private final JSpinner intensitySpinner = new JSpinner(new SpinnerNumberModel(5, 0, 10, 1));
    private final JTextArea output = new JTextArea(16, 52);

    private VacedoGuiApp() {
        super("Vacedo");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        try {
            UsageLogCsvStore.load(DEFAULT_FILE, log, triggers);
        } catch (IOException ex) {
            SwingUtilities.invokeLater(() -> appendLine("Warning: could not load saved data: " + ex.getMessage()));
        }

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JPanel inputRow = new JPanel();
        inputRow.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        inputRow.add(new JLabel("Trigger:"));
        triggerCombo.setEditable(false);
        inputRow.add(triggerCombo);
        inputRow.add(new JLabel("Intensity (0–10):"));
        inputRow.add(intensitySpinner);

        JButton logBtn = new JButton("Log event");
        logBtn.addActionListener(e -> onLogEvent());
        inputRow.add(logBtn);

        JPanel viewRow = new JPanel();
        viewRow.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        JButton chronological = new JButton("View history (chronological)");
        chronological.addActionListener(e -> {
            clearOutput();
            VacedoUiActions.emitHistoryLines(log, this::appendLine);
        });
        JButton byIntensity = new JButton("View by intensity");
        byIntensity.addActionListener(e -> {
            clearOutput();
            VacedoUiActions.emitSortedByIntensityLines(log, this::appendLine);
        });
        JButton summary = new JButton("Summary");
        summary.addActionListener(e -> {
            clearOutput();
            VacedoUiActions.emitSummaryLines(log, triggers, this::appendLine);
        });
        viewRow.add(chronological);
        viewRow.add(byIntensity);
        viewRow.add(summary);

        JPanel north = new JPanel(new BorderLayout());
        north.add(inputRow, BorderLayout.NORTH);
        north.add(viewRow, BorderLayout.SOUTH);

        JPanel south = new JPanel();
        south.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        JButton saveExit = new JButton("Save & exit");
        saveExit.addActionListener(e -> saveAndExit());
        south.add(saveExit);

        JScrollPane scroll = new JScrollPane(output);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 8, 0, 8),
                scroll.getBorder()));

        getContentPane().setLayout(new BorderLayout(4, 4));
        getContentPane().add(north, BorderLayout.NORTH);
        getContentPane().add(scroll, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);

        setPreferredSize(new Dimension(760, 520));
        pack();
        setLocationRelativeTo(null);
    }

    private void clearOutput() {
        output.setText("");
    }

    private void appendLine(String s) {
        output.append(s + System.lineSeparator());
        output.setCaretPosition(output.getDocument().getLength());
    }

    private void onLogEvent() {
        Object sel = triggerCombo.getSelectedItem();
        if (sel == null) {
            JOptionPane.showMessageDialog(this,
                    "Select a trigger from the list.",
                    "Invalid trigger",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String trigger;
        try {
            trigger = TriggerCatalog.canonicalLabel(Objects.toString(sel, ""));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Choose a trigger from the list.",
                    "Invalid trigger",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int intensity = (Integer) intensitySpinner.getValue();
        UsageEvent event = new UsageEvent(LocalDateTime.now(), trigger, intensity);
        log.addEvent(event);
        triggers.recordTrigger(trigger);
        appendLine("Logged: " + event);
    }

    private void saveAndExit() {
        try {
            UsageLogCsvStore.save(DEFAULT_FILE, log);
            appendLine("Saved to " + DEFAULT_FILE.toAbsolutePath());
        } catch (IOException ex) {
            appendLine("Error saving file: " + ex.getMessage());
            return;
        }
        dispose();
        System.exit(0);
    }

    /**
     * Application entry point for the graphical interface.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VacedoGuiApp app = new VacedoGuiApp();
            app.setVisible(true);
        });
    }
}
