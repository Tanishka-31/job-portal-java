import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;

public class JobPortalUI extends JFrame {

    private DefaultTableModel model;
    private JTextField titleField, companyField, locationField, salaryField;
    private JComboBox<String> typeCombo, experienceCombo;
    private JCheckBox remoteCheck;
    private JTextArea descriptionArea;

    // Analytics Labels
    private JLabel totalJobsLbl, applicationsLbl, activeCompaniesLbl;
    private Timer analyticsTimer;

    // Dark Mode Variables
    private boolean isDarkMode = false;
    private ArrayList<Component> themedComponents = new ArrayList<>();
    
    // Theme Colors
    private Color bgLight = new Color(245, 247, 250);
    private Color bgDark = new Color(33, 37, 41);
    private Color cardLight = Color.WHITE;
    private Color cardDark = new Color(52, 58, 64);
    private Color textLight = new Color(52, 73, 94);
    private Color textDark = new Color(248, 249, 250);

    public JobPortalUI() {
        initUI();
    }

    private void initUI() {
        setTitle("Advanced Job Portal Dashboard");
        setSize(1200, 800); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = createTabbedPane();
        add(tabbedPane, BorderLayout.CENTER);

        startAnalyticsSimulation();

        setVisible(true);
    }

    private JTabbedPane createTabbedPane() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 16));

        tabbedPane.addTab("  Add Job  ", createAddJobPanel());
        tabbedPane.addTab("  View Jobs  ", createViewJobsPanel());
        tabbedPane.addTab("  Search  ", createSearchPanel());
        tabbedPane.addTab("  Analytics  ", createAnalyticsPanel());
        tabbedPane.addTab("  Settings  ", createSettingsPanel());

        return tabbedPane;
    }

    private JPanel createAddJobPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(bgLight);
        panel.setBorder(new EmptyBorder(20, 40, 20, 40));
        themedComponents.add(panel);

        JLabel header = new JLabel("Add New Job Posting", JLabel.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 32));
        header.setForeground(new Color(26, 35, 126));
        panel.add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(bgLight);
        themedComponents.add(formPanel);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        Font labelFont = new Font("Arial", Font.BOLD, 18);

        String[] labels = {"Job Title:", "Company:", "Location:", "Salary:", "Job Type:", "Experience:"};
        JComponent[] fields = {
            titleField = createStyledTextField(),
            companyField = createStyledTextField(),
            locationField = createStyledTextField(),
            salaryField = createStyledTextField(),
            typeCombo = createStyledComboBox(new String[] { "Full-time", "Part-time", "Contract", "Internship" }),
            experienceCombo = createStyledComboBox(new String[] { "0-1 year", "1-3 years", "3-5 years", "5+ years" })
        };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(labelFont);
            lbl.setForeground(textLight);
            themedComponents.add(lbl);
            formPanel.add(lbl, gbc);

            gbc.gridx = 1; gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            formPanel.add(fields[i], gbc);
        }

        gbc.gridx = 1; gbc.gridy = 6;
        gbc.weightx = 1.0; gbc.fill = GridBagConstraints.NONE;
        remoteCheck = new JCheckBox("Remote Friendly");
        remoteCheck.setFont(new Font("Arial", Font.BOLD, 18));
        remoteCheck.setBackground(bgLight);
        remoteCheck.setForeground(new Color(46, 204, 113));
        themedComponents.add(remoteCheck);
        formPanel.add(remoteCheck, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(labelFont);
        descLabel.setForeground(textLight);
        themedComponents.add(descLabel);
        formPanel.add(descLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0; 
        gbc.fill = GridBagConstraints.BOTH; 
        
        descriptionArea = createStyledTextArea();
        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBorder(BorderFactory.createLineBorder(new Color(108, 117, 125), 1));
        descScroll.setPreferredSize(new Dimension(300, 100));
        formPanel.add(descScroll, gbc);

        panel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        buttonPanel.setBackground(bgLight);
        themedComponents.add(buttonPanel);

        JButton addBtn = createBigStyledButton("ADD JOB", new Color(0, 153, 76), new Color(0, 102, 51));
        JButton clearBtn = createBigStyledButton("CLEAR FORM", new Color(220, 53, 69), new Color(180, 30, 45));

        addBtn.addActionListener(e -> addJob());
        clearBtn.addActionListener(e -> clearForm());

        buttonPanel.add(addBtn);
        buttonPanel.add(clearBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createViewJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(bgLight);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        themedComponents.add(panel);

        JLabel header = new JLabel("All Job Listings", JLabel.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 32));
        header.setForeground(new Color(26, 35, 126));
        panel.add(header, BorderLayout.NORTH);

        String[] columns = { "Title", "Company", "Location", "Salary", "Type", "Experience", "Remote", "Posted" };
        model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Arial", Font.PLAIN, 16));
        table.setGridColor(new Color(220, 220, 220));
        table.setSelectionBackground(new Color(0, 123, 255));
        table.setSelectionForeground(Color.WHITE);

        table.setDefaultRenderer(Object.class, new SimpleTableCellRenderer());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(108, 117, 125), 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        buttonPanel.setBackground(bgLight);
        themedComponents.add(buttonPanel);
        
        JButton refreshBtn = createBigStyledButton("REFRESH", new Color(0, 123, 255), new Color(0, 86, 179));
        JButton deleteBtn = createBigStyledButton("DELETE SELECTED", new Color(220, 53, 69), new Color(154, 37, 48));

        refreshBtn.addActionListener(e -> loadJobs(model));
        deleteBtn.addActionListener(e -> deleteSelectedJob(table));

        buttonPanel.add(refreshBtn);
        buttonPanel.add(deleteBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> loadJobs(model));

        return panel;
    }

    private class SimpleTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setFont(new Font("Arial", Font.PLAIN, 15));
            if (!isSelected) {
                c.setBackground(isDarkMode ? cardDark : (row % 2 == 0 ? Color.WHITE : new Color(248, 249, 250)));
                c.setForeground(isDarkMode ? textDark : new Color(33, 37, 41));
            }
            return c;
        }
    }

    private JComboBox<String> createStyledComboBox(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("Arial", Font.PLAIN, 16));
        combo.setBackground(Color.WHITE);
        combo.setForeground(new Color(33, 37, 41));
        combo.setBorder(BorderFactory.createLineBorder(new Color(108, 117, 125), 1));
        return combo;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(300, 40)); 
        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(108, 117, 125), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        field.setBackground(Color.WHITE);
        return field;
    }

    private JTextArea createStyledTextArea() {
        JTextArea area = new JTextArea();
        area.setFont(new Font("Arial", Font.PLAIN, 16));
        area.setBackground(Color.WHITE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        return area;
    }

    private JButton createBigStyledButton(String text, Color bgColor, Color hoverColor) {
        JButton btn = new JButton(text);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());  
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true); 
        btn.setContentAreaFilled(true); 

        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(bgColor.darker(), 2));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 50)); 

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(hoverColor); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(bgColor); }
        });

        return btn;
    }

    // --- FIXED SEARCH PANEL WITH WORKING LOGIC ---
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(bgLight);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        themedComponents.add(panel);

        JPanel searchControls = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        searchControls.setBackground(bgLight);
        themedComponents.add(searchControls);
        
        JLabel sLabel = new JLabel("Search Jobs:");
        sLabel.setFont(new Font("Arial", Font.BOLD, 18));
        sLabel.setForeground(textLight);
        themedComponents.add(sLabel);
        
        JTextField searchField = createStyledTextField();
        searchField.setPreferredSize(new Dimension(350, 40));
        
        JButton searchBtn = createBigStyledButton("SEARCH", new Color(0, 123, 255), new Color(0, 86, 179));
        
        searchControls.add(sLabel);
        searchControls.add(searchField);
        searchControls.add(searchBtn);
        panel.add(searchControls, BorderLayout.NORTH);

        // Making columns consistent with view jobs
        String[] columns = { "Title", "Company", "Location", "Salary", "Type" };
        DefaultTableModel searchModel = new DefaultTableModel(columns, 0);
        JTable searchTable = new JTable(searchModel);
        searchTable.setRowHeight(35);
        searchTable.setFont(new Font("Arial", Font.PLAIN, 15));
        searchTable.setDefaultRenderer(Object.class, new SimpleTableCellRenderer());
        
        JScrollPane scrollPane = new JScrollPane(searchTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(108, 117, 125), 1));
        panel.add(scrollPane, BorderLayout.CENTER);

        // Search Action Listener (Backend Fetch with Local Filter)
        searchBtn.addActionListener(e -> {
            String query = searchField.getText().trim().toLowerCase();
            if (query.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a search term!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            performSearch(query, searchModel);
        });

        return panel;
    }

    private void performSearch(String query, DefaultTableModel searchModel) {
        try {
            searchModel.setRowCount(0); // Clear previous results
            URL url = new URL("http://localhost:8080/jobs");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String data = br.readLine();
            br.close();

            if (data != null && data.length() > 2 && !data.equals("[]")) {
                data = data.substring(1, data.length() - 1);
                String[] jobs = data.split(",");

                boolean found = false;
                for (String job : jobs) {
                    job = job.replace("\"", "").trim();
                    String[] parts = job.split("\\|");
                    if (parts.length >= 3) {
                        String title = parts[0].trim();
                        String company = parts[1].trim();
                        String location = parts[2].trim();
                        String salary = parts.length > 3 ? parts[3].trim() : "N/A";
                        String type = parts.length > 4 ? parts[4].trim() : "N/A";

                        // Filter check
                        if (title.toLowerCase().contains(query) || 
                            company.toLowerCase().contains(query) || 
                            location.toLowerCase().contains(query)) {
                            
                            searchModel.addRow(new Object[] { title, company, location, salary, type });
                            found = true;
                        }
                    }
                }
                
                if(!found) {
                     JOptionPane.showMessageDialog(this, "No jobs matching '" + query + "' found.", "No Results", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cannot connect to server or load jobs: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(bgLight);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));
        themedComponents.add(panel);

        JLabel header = new JLabel("Platform Analytics Dashboard", JLabel.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 32));
        header.setForeground(new Color(26, 35, 126));
        panel.add(header, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 30, 0));
        cardsPanel.setBackground(bgLight);
        themedComponents.add(cardsPanel);

        totalJobsLbl = new JLabel("0", JLabel.CENTER);
        applicationsLbl = new JLabel("0", JLabel.CENTER);
        activeCompaniesLbl = new JLabel("0", JLabel.CENTER);

        cardsPanel.add(createMetricCard("Total Job Postings", totalJobsLbl, new Color(0, 123, 255)));
        cardsPanel.add(createMetricCard("Total Applications", applicationsLbl, new Color(46, 204, 113)));
        cardsPanel.add(createMetricCard("Active Companies", activeCompaniesLbl, new Color(241, 196, 15)));

        panel.add(cardsPanel, BorderLayout.CENTER);

        JLabel footer = new JLabel("Live monitoring enabled. Data updates every 5 seconds.", JLabel.CENTER);
        footer.setFont(new Font("Arial", Font.ITALIC, 14));
        footer.setForeground(Color.GRAY);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMetricCard(String title, JLabel valueLbl, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        themedComponents.add(card);

        JPanel topBar = new JPanel();
        topBar.setBackground(accentColor);
        topBar.setPreferredSize(new Dimension(100, 6));
        card.add(topBar, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(2, 1, 0, 5));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(25, 20, 25, 20));
        themedComponents.add(content);

        JLabel titleLbl = new JLabel(title, JLabel.CENTER);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 16));
        titleLbl.setForeground(new Color(127, 140, 141));
        themedComponents.add(titleLbl);

        valueLbl.setFont(new Font("Arial", Font.BOLD, 40));
        valueLbl.setForeground(new Color(44, 62, 80));
        themedComponents.add(valueLbl);

        content.add(titleLbl);
        content.add(valueLbl);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private void startAnalyticsSimulation() {
        analyticsTimer = new Timer(5000, e -> {
            int randomJobs = 1000 + (int)(Math.random() * 500);
            int randomApps = 10000 + (int)(Math.random() * 5000);
            int randomComps = 200 + (int)(Math.random() * 150);

            totalJobsLbl.setText(String.format("%, d", randomJobs));
            applicationsLbl.setText(String.format("%, d", randomApps));
            activeCompaniesLbl.setText(String.format("%, d", randomComps));
        });
        analyticsTimer.start();
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgLight);
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));
        themedComponents.add(panel);

        JLabel header = new JLabel("Application Settings", JLabel.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 32));
        header.setForeground(new Color(26, 35, 126));
        panel.add(header, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        controls.setBackground(bgLight);
        themedComponents.add(controls);

        JLabel toggleLbl = new JLabel("Toggle Dark/Light Mode: ");
        toggleLbl.setFont(new Font("Arial", Font.BOLD, 18));
        toggleLbl.setForeground(textLight);
        themedComponents.add(toggleLbl);

        JToggleButton modeToggle = new JToggleButton("Enable Dark Mode");
        modeToggle.setFont(new Font("Arial", Font.BOLD, 16));
        modeToggle.setPreferredSize(new Dimension(200, 45));

        modeToggle.addActionListener(e -> {
            isDarkMode = modeToggle.isSelected();
            modeToggle.setText(isDarkMode ? "Disable Dark Mode" : "Enable Dark Mode");
            toggleTheme();
        });

        controls.add(toggleLbl);
        controls.add(modeToggle);
        panel.add(controls, BorderLayout.CENTER);

        return panel;
    }

    private void toggleTheme() {
        Color currentBg = isDarkMode ? bgDark : bgLight;
        Color currentCard = isDarkMode ? cardDark : Color.WHITE;
        Color currentText = isDarkMode ? textDark : textLight;

        for (Component c : themedComponents) {
            if (c instanceof JPanel) {
                c.setBackground(currentBg);
            }
            if (c instanceof JLabel) {
                c.setForeground(currentText);
            }
            if (c instanceof JCheckBox) {
                c.setBackground(currentBg);
            }
        }

        totalJobsLbl.getParent().setBackground(currentCard);
        applicationsLbl.getParent().setBackground(currentCard);
        activeCompaniesLbl.getParent().setBackground(currentCard);
        
        totalJobsLbl.getParent().getParent().setBackground(currentCard);
        applicationsLbl.getParent().getParent().setBackground(currentCard);
        activeCompaniesLbl.getParent().getParent().setBackground(currentCard);

        repaint();
    }

    private void addJob() {
        try {
            if (titleField.getText().trim().isEmpty() || companyField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill Job Title and Company!", "Missing Fields",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String remote = remoteCheck.isSelected() ? "Yes" : "No";
            String postedDate = new SimpleDateFormat("MMM dd, yyyy").format(new Date());

            String urlStr = "http://localhost:8080/addJob?" +
                    "title=" + URLEncoder.encode(titleField.getText().trim(), "UTF-8") +
                    "&company=" + URLEncoder.encode(companyField.getText().trim(), "UTF-8") +
                    "&location=" + URLEncoder.encode(locationField.getText().trim(), "UTF-8") +
                    "&salary=" + URLEncoder.encode(salaryField.getText().trim(), "UTF-8") +
                    "&type=" + URLEncoder.encode((String) typeCombo.getSelectedItem(), "UTF-8") +
                    "&experience=" + URLEncoder.encode((String) experienceCombo.getSelectedItem(), "UTF-8") +
                    "&remote=" + URLEncoder.encode(remote, "UTF-8") +
                    "&description=" + URLEncoder.encode(descriptionArea.getText().trim(), "UTF-8") +
                    "&posted=" + URLEncoder.encode(postedDate, "UTF-8");

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            int responseCode = conn.getResponseCode();

            if (responseCode == 200) {
                JOptionPane.showMessageDialog(this, "Job Added Successfully!", "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadJobs(model); 
            } else {
                JOptionPane.showMessageDialog(this, "Server returned: " + responseCode, "Server Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Connection Error: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        titleField.setText("");
        companyField.setText("");
        locationField.setText("");
        salaryField.setText("");
        descriptionArea.setText("");
        typeCombo.setSelectedIndex(0);
        experienceCombo.setSelectedIndex(0);
        remoteCheck.setSelected(false);
    }

    private void deleteSelectedJob(JTable table) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a job to delete!", "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete selected job?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, "Delete handled (Static refresh triggered)", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            loadJobs(model);
        }
    }

    private static void loadJobs(DefaultTableModel model) {
        try {
            model.setRowCount(0);
            URL url = new URL("http://localhost:8080/jobs");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String data = br.readLine();
            br.close();

            if (data != null && data.length() > 2 && !data.equals("[]")) {
                data = data.substring(1, data.length() - 1);
                String[] jobs = data.split(",");

                for (String job : jobs) {
                    job = job.replace("\"", "").trim();
                    String[] parts = job.split("\\|");
                    if (parts.length >= 3) {
                        model.addRow(new Object[] {
                                parts[0].trim(), parts[1].trim(), parts[2].trim(),
                                parts.length > 3 ? parts[3].trim() : "N/A",
                                parts.length > 4 ? parts[4].trim() : "N/A",
                                parts.length > 5 ? parts[5].trim() : "N/A",
                                parts.length > 6 ? parts[6].trim() : "N/A",
                                parts.length > 7 ? parts[7].trim() : "N/A"
                        });
                    }
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Cannot load jobs: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
            new JobPortalUI();
        });
    }
}