package com.resumescreener.ui;

import com.resumescreener.db.DatabaseManager;
import com.resumescreener.engine.Matcher;
import com.resumescreener.model.Candidate;
import com.resumescreener.parser.ResumeParser;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * DashboardFrame is the main Swing GUI for the Resume Screening System.
 * Provides a modern dark-themed dashboard with upload, job input, and results display.
 */
public class DashboardFrame extends JFrame {

    // ===== Color Palette (Dark Theme) =====
    private static final Color BG_DARK       = new Color(18, 18, 24);
    private static final Color BG_PANEL      = new Color(28, 28, 40);
    private static final Color BG_INPUT      = new Color(38, 38, 55);
    private static final Color ACCENT_BLUE   = new Color(80, 120, 255);
    private static final Color ACCENT_GREEN  = new Color(50, 205, 100);
    private static final Color ACCENT_PURPLE = new Color(140, 80, 255);
    private static final Color TEXT_PRIMARY   = new Color(230, 230, 240);
    private static final Color TEXT_SECONDARY = new Color(150, 150, 170);
    private static final Color BORDER_COLOR   = new Color(50, 50, 70);
    private static final Color TABLE_ROW_ALT  = new Color(32, 32, 48);
    private static final Color TABLE_HEADER   = new Color(45, 45, 65);

    // ===== Components =====
    private JTextArea jobDescriptionArea;
    private DefaultTableModel tableModel;
    private JTable resultsTable;
    private JLabel statusLabel;
    private JLabel fileCountLabel;
    private DefaultListModel<String> fileListModel;
    private JList<String> fileList;

    // ===== Data =====
    private final List<File> uploadedFiles = new ArrayList<>();
    private final DatabaseManager dbManager;
    private final ResumeParser parser;
    private final Matcher matcher;

    /**
     * Creates the dashboard window.
     */
    public DashboardFrame(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.parser = new ResumeParser();
        this.matcher = new Matcher();

        setupFrame();
        buildUI();
        setVisible(true);
    }

    /**
     * Configures the main frame properties.
     */
    private void setupFrame() {
        setTitle("AI Resume Screening System");
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));
    }

    /**
     * Builds the complete user interface.
     */
    private void buildUI() {
        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);
    }

    // ==================== HEADER ====================

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(16, 24, 16, 24)
        ));

        // Title
        JLabel title = new JLabel("🤖  AI Resume Screening System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        // Subtitle
        JLabel subtitle = new JLabel("Upload resumes • Enter job description • Get ranked candidates");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_SECONDARY);
        header.add(subtitle, BorderLayout.EAST);

        return header;
    }

    // ==================== MAIN PANEL ====================

    private JPanel createMainPanel() {
        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBackground(BG_DARK);
        main.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));

        // Top section: Upload + Job Description side by side
        JPanel topSection = new JPanel(new GridLayout(1, 2, 12, 0));
        topSection.setBackground(BG_DARK);
        topSection.add(createUploadPanel());
        topSection.add(createJobPanel());

        main.add(topSection, BorderLayout.NORTH);
        main.add(createResultsPanel(), BorderLayout.CENTER);

        return main;
    }

    // ==================== UPLOAD PANEL ====================

    private JPanel createUploadPanel() {
        JPanel panel = createStyledPanel("📄  Upload Resumes");

        panel.setLayout(new BorderLayout(0, 10));

        // File list
        fileListModel = new DefaultListModel<>();
        fileList = new JList<>(fileListModel);
        fileList.setBackground(BG_INPUT);
        fileList.setForeground(TEXT_PRIMARY);
        fileList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        fileList.setSelectionBackground(ACCENT_BLUE);
        fileList.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JScrollPane listScroll = new JScrollPane(fileList);
        listScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        listScroll.setPreferredSize(new Dimension(0, 120));
        panel.add(listScroll, BorderLayout.CENTER);

        // Bottom buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonPanel.setBackground(BG_PANEL);

        JButton uploadBtn = createStyledButton("📁 Browse Files", ACCENT_BLUE);
        uploadBtn.addActionListener(e -> handleUpload());
        buttonPanel.add(uploadBtn);

        JButton clearBtn = createStyledButton("✕ Clear", new Color(200, 60, 60));
        clearBtn.addActionListener(e -> handleClearFiles());
        buttonPanel.add(clearBtn);

        fileCountLabel = new JLabel("  No files uploaded");
        fileCountLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        fileCountLabel.setForeground(TEXT_SECONDARY);
        buttonPanel.add(fileCountLabel);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== JOB DESCRIPTION PANEL ====================

    private JPanel createJobPanel() {
        JPanel panel = createStyledPanel("💼  Job Description");
        panel.setLayout(new BorderLayout(0, 10));

        // Text area for job description
        jobDescriptionArea = new JTextArea();
        jobDescriptionArea.setBackground(BG_INPUT);
        jobDescriptionArea.setForeground(TEXT_PRIMARY);
        jobDescriptionArea.setCaretColor(TEXT_PRIMARY);
        jobDescriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        jobDescriptionArea.setLineWrap(true);
        jobDescriptionArea.setWrapStyleWord(true);
        jobDescriptionArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        jobDescriptionArea.setText(
            "Looking for a Java developer with experience in Spring Boot, "
            + "REST API development, SQL databases, Docker, and Git. "
            + "Must have strong problem-solving skills and knowledge of microservices."
        );

        JScrollPane textScroll = new JScrollPane(jobDescriptionArea);
        textScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        panel.add(textScroll, BorderLayout.CENTER);

        // Analyze button
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(BG_PANEL);

        JButton analyzeBtn = createStyledButton("🔍 Analyze & Rank", ACCENT_GREEN);
        analyzeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        analyzeBtn.addActionListener(e -> handleAnalyze());
        btnPanel.add(analyzeBtn);

        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== RESULTS PANEL ====================

    private JPanel createResultsPanel() {
        JPanel panel = createStyledPanel("📊  Ranked Candidates");
        panel.setLayout(new BorderLayout(0, 8));

        // Table columns
        String[] columns = {"Rank", "Name", "Score (%)", "Match %", "Matched Keywords"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };

        resultsTable = new JTable(tableModel);
        resultsTable.setBackground(BG_INPUT);
        resultsTable.setForeground(TEXT_PRIMARY);
        resultsTable.setGridColor(BORDER_COLOR);
        resultsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resultsTable.setRowHeight(36);
        resultsTable.setShowGrid(true);
        resultsTable.setIntercellSpacing(new Dimension(1, 1));
        resultsTable.setSelectionBackground(ACCENT_BLUE.darker());
        resultsTable.setSelectionForeground(Color.WHITE);

        // Table header styling
        JTableHeader tableHeader = resultsTable.getTableHeader();
        tableHeader.setBackground(TABLE_HEADER);
        tableHeader.setForeground(TEXT_PRIMARY);
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_PURPLE));

        // Column widths
        resultsTable.getColumnModel().getColumn(0).setPreferredWidth(50);   // Rank
        resultsTable.getColumnModel().getColumn(1).setPreferredWidth(150);  // Name
        resultsTable.getColumnModel().getColumn(2).setPreferredWidth(80);   // Score
        resultsTable.getColumnModel().getColumn(3).setPreferredWidth(80);   // Match %
        resultsTable.getColumnModel().getColumn(4).setPreferredWidth(400);  // Keywords

        // Center-align Rank, Score, Match columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        resultsTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        resultsTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        resultsTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        // Alternating row colors
        resultsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value,
                        isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_INPUT : TABLE_ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }
                if (column == 0 || column == 2 || column == 3) {
                    ((JLabel) c).setHorizontalAlignment(JLabel.CENTER);
                }
                return c;
            }
        });

        JScrollPane tableScroll = new JScrollPane(resultsTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        tableScroll.getViewport().setBackground(BG_INPUT);
        panel.add(tableScroll, BorderLayout.CENTER);

        return panel;
    }

    // ==================== STATUS BAR ====================

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(BG_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));

        statusLabel = new JLabel("Ready. Upload resumes and enter a job description to begin.");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_SECONDARY);
        bar.add(statusLabel, BorderLayout.WEST);

        JLabel credit = new JLabel("Resume Screener v1.0  ");
        credit.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        credit.setForeground(TEXT_SECONDARY);
        bar.add(credit, BorderLayout.EAST);

        return bar;
    }

    // ==================== HELPER: Styled Panel ====================

    private JPanel createStyledPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(BG_PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                    BorderFactory.createEmptyBorder(),
                    title,
                    TitledBorder.LEFT,
                    TitledBorder.TOP,
                    new Font("Segoe UI", Font.BOLD, 14),
                    ACCENT_BLUE
                ),
                BorderFactory.createEmptyBorder(4, 10, 10, 10)
            )
        ));
        return panel;
    }

    // ==================== HELPER: Styled Button ====================

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(140, 32));

        // Hover effect
        Color hoverColor = bgColor.brighter();
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    // ==================== EVENT HANDLERS ====================

    /**
     * Handles the "Browse Files" button click.
     * Opens a file chooser dialog for .txt files.
     */
    private void handleUpload() {
        JFileChooser chooser = new JFileChooser();
        chooser.setMultiSelectionEnabled(true);
        chooser.setDialogTitle("Select Resume Files (.txt)");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Text Files (*.txt)", "txt"));

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] files = chooser.getSelectedFiles();
            for (File file : files) {
                if (!uploadedFiles.contains(file)) {
                    uploadedFiles.add(file);
                    fileListModel.addElement("📄 " + file.getName());
                }
            }
            fileCountLabel.setText("  " + uploadedFiles.size() + " file(s) uploaded");
            setStatus("✅ " + uploadedFiles.size() + " resume(s) loaded. Ready to analyze.");
        }
    }

    /**
     * Handles the "Clear" button click.
     */
    private void handleClearFiles() {
        uploadedFiles.clear();
        fileListModel.clear();
        fileCountLabel.setText("  No files uploaded");
        tableModel.setRowCount(0);
        setStatus("Files cleared.");
    }

    /**
     * Handles the "Analyze & Rank" button click.
     * Parses resumes, matches with job description, and displays results.
     */
    private void handleAnalyze() {
        // --- Validations ---
        if (uploadedFiles.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please upload at least one resume file first.",
                "No Resumes", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String jobDesc = jobDescriptionArea.getText().trim();
        if (jobDesc.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a job description.",
                "No Job Description", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setStatus("⏳ Analyzing resumes...");
        tableModel.setRowCount(0); // Clear previous results

        // Run analysis in background to keep UI responsive
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                try {
                    // Step 1: Clear old data
                    dbManager.clearAllData();

                    // Step 2: Parse all resumes
                    List<Candidate> candidates = new ArrayList<>();
                    for (File file : uploadedFiles) {
                        try {
                            Candidate c = parser.parseFile(file);
                            dbManager.insertCandidate(c);
                            candidates.add(c);
                            System.out.println("[UI] Parsed: " + c.getName()
                                    + " | Skills: " + c.getSkills());
                        } catch (Exception ex) {
                            System.err.println("[UI] Error parsing " + file.getName()
                                    + ": " + ex.getMessage());
                        }
                    }

                    // Step 3: Insert job description
                    int jobId = dbManager.insertJob("User Job", jobDesc);

                    // Step 4: Run matching and ranking
                    List<Candidate> ranked = matcher.matchAndRank(jobDesc, candidates);

                    // Step 5: Save results and update table
                    int rank = 1;
                    for (Candidate c : ranked) {
                        // Save to database
                        dbManager.saveResult(c.getId(), jobId,
                                c.getScore(), c.getMatchedKeywords());

                        // Add row to table
                        final int currentRank = rank;
                        final Candidate currentCandidate = c;
                        SwingUtilities.invokeLater(() -> {
                            tableModel.addRow(new Object[]{
                                "#" + currentRank,
                                currentCandidate.getName(),
                                String.format("%.1f", currentCandidate.getScore()),
                                String.format("%.1f%%", currentCandidate.getScore()),
                                String.join(", ", currentCandidate.getMatchedKeywords())
                            });
                        });
                        rank++;
                    }

                    // Step 6: Update status
                    final int totalCandidates = ranked.size();
                    SwingUtilities.invokeLater(() -> {
                        setStatus("✅ Analysis complete! " + totalCandidates
                                + " candidate(s) ranked. Results saved to database.");
                    });

                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        setStatus("❌ Error: " + ex.getMessage());
                        JOptionPane.showMessageDialog(DashboardFrame.this,
                            "Error during analysis:\n" + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    });
                }
                return null;
            }
        };
        worker.execute();
    }

    /**
     * Updates the status bar text.
     */
    private void setStatus(String message) {
        statusLabel.setText(message);
    }
}
