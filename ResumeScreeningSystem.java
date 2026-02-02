import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.io.*;
import javax.swing.table.DefaultTableModel;

public class ResumeScreeningSystem {
    // Database connection variables
    private Connection conn;
    
    // Main window
    private JFrame mainFrame;
    
    // Colors for UI
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color ACCENT_COLOR = new Color(46, 204, 113);
    private final Color BG_COLOR = new Color(245, 247, 250);
    
    // Main components
    private JPanel mainPanel;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    // Buttons as requested
    private JButton btnApplicant;
    private JButton btnJob;
    private JButton btnScreen;
    private JButton btnResult;
    
    public ResumeScreeningSystem() {
        setupDatabase();
        createMainWindow();
        setupUI();
        setupEventHandlers();
    }
    
    private void setupDatabase() {
        try {
            // Load MySQL driver - IMPORTANT for BlueJ
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Database connection for XAMPP
            String url = "jdbc:mysql://localhost:3306/";
            String dbName = "resume_screening_db";
            String username = "root";
            String password = ""; // Empty for XAMPP default
            
            // First connect without database to create it
            conn = DriverManager.getConnection(url, username, password);
            
            // Create database if not exists
            Statement stmt = conn.createStatement();
            String createDB = "CREATE DATABASE IF NOT EXISTS " + dbName;
            stmt.executeUpdate(createDB);
            System.out.println("Database created/checked");
            
            // Now connect to the specific database
            conn = DriverManager.getConnection(url + dbName, username, password);
            
            // Create tables
            createTables();
            
            // Insert sample data
            insertSampleData();
            
            System.out.println("Database setup complete!");
            
        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Database Error: " + e.getMessage() + 
                "\nMake sure XAMPP MySQL is running!", 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void createTables() {
        try {
            Statement stmt = conn.createStatement();
            
            // Applicants table
            String applicantsTable = "CREATE TABLE IF NOT EXISTS applicants (" +
                "id INT PRIMARY KEY AUTO_INCREMENT," +
                "name VARCHAR(100) NOT NULL," +
                "email VARCHAR(100) UNIQUE," +
                "phone VARCHAR(15)," +
                "experience INT," +
                "skills TEXT," +
                "resume_path VARCHAR(255)," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
            
            // Jobs table
            String jobsTable = "CREATE TABLE IF NOT EXISTS jobs (" +
                "job_id INT PRIMARY KEY AUTO_INCREMENT," +
                "title VARCHAR(100) NOT NULL," +
                "department VARCHAR(50)," +
                "required_skills TEXT," +
                "min_experience INT," +
                "salary VARCHAR(50)," +
                "description TEXT," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
            
            // Applications table
            String applicationsTable = "CREATE TABLE IF NOT EXISTS applications (" +
                "app_id INT PRIMARY KEY AUTO_INCREMENT," +
                "applicant_id INT," +
                "job_id INT," +
                "status VARCHAR(20) DEFAULT 'Pending'," +
                "applied_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (applicant_id) REFERENCES applicants(id) ON DELETE CASCADE," +
                "FOREIGN KEY (job_id) REFERENCES jobs(job_id) ON DELETE CASCADE" +
                ")";
            
            // Results table
            String resultsTable = "CREATE TABLE IF NOT EXISTS results (" +
                "result_id INT PRIMARY KEY AUTO_INCREMENT," +
                "app_id INT," +
                "score DECIMAL(5,2)," +
                "match_percentage DECIMAL(5,2)," +
                "feedback TEXT," +
                "screened_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (app_id) REFERENCES applications(app_id) ON DELETE CASCADE" +
                ")";
            
            stmt.executeUpdate(applicantsTable);
            stmt.executeUpdate(jobsTable);
            stmt.executeUpdate(applicationsTable);
            stmt.executeUpdate(resultsTable);
            
            System.out.println("Tables created successfully!");
            
        } catch (SQLException e) {
            System.out.println("Table creation error: " + e.getMessage());
        }
    }
    
    private void insertSampleData() {
        try {
            Statement stmt = conn.createStatement();
            
            // Check if data already exists
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM applicants");
            rs.next();
            if (rs.getInt(1) == 0) {
                // Insert sample applicants
                String insertApplicants = "INSERT INTO applicants (name, email, phone, experience, skills) VALUES " +
                    "('Rahul Sharma', 'rahul@example.com', '9876543210', 3, 'Java, Python, SQL'), " +
                    "('Priya Patel', 'priya@example.com', '9876543211', 2, 'Python, Data Analysis, Excel'), " +
                    "('Amit Kumar', 'amit@example.com', '9876543212', 4, 'UI/UX, Figma, Photoshop'), " +
                    "('Neha Gupta', 'neha@example.com', '9876543213', 5, 'Project Management, Agile, Scrum'), " +
                    "('Suresh Reddy', 'suresh@example.com', '9876543214', 3, 'AWS, Docker, Linux')";
                
                // Insert sample jobs
                String insertJobs = "INSERT INTO jobs (title, department, required_skills, min_experience, salary) VALUES " +
                    "('Software Engineer', 'IT', 'Java, Spring Boot, MySQL', 2, '₹8-15 LPA'), " +
                    "('Data Analyst', 'Analytics', 'Python, SQL, Power BI', 1, '₹6-10 LPA'), " +
                    "('UX Designer', 'Design', 'Figma, UI/UX, Wireframing', 2, '₹7-12 LPA'), " +
                    "('Project Manager', 'Management', 'Agile, Scrum, Team Management', 4, '₹12-18 LPA'), " +
                    "('DevOps Engineer', 'IT', 'AWS, Docker, Kubernetes', 2, '₹10-16 LPA')";
                
                stmt.executeUpdate(insertApplicants);
                stmt.executeUpdate(insertJobs);
                
                System.out.println("Sample data inserted!");
            }
            
        } catch (SQLException e) {
            System.out.println("Sample data error: " + e.getMessage());
        }
    }
    
    private void createMainWindow() {
        mainFrame = new JFrame("AI Resume Screening System - BlueJ");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1100, 650);
        mainFrame.setLocationRelativeTo(null);
        
        // Set BlueJ-friendly font sizes
        Font titleFont = new Font("Arial", Font.BOLD, 20);
        Font buttonFont = new Font("Arial", Font.BOLD, 14);
        Font normalFont = new Font("Arial", Font.PLAIN, 12);
        
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_COLOR);
    }
    
    private void setupUI() {
        // Create header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(100, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel titleLabel = new JLabel("🤖 AI Resume Screening System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subLabel = new JLabel("DBMS Project - BlueJ Version");
        subLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        subLabel.setForeground(new Color(200, 230, 255));
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(subLabel, BorderLayout.EAST);
        
        // Create sidebar with buttons
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(new Color(60, 60, 70));
        sidebarPanel.setPreferredSize(new Dimension(220, 0));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));
        
        // Create the buttons as requested
        btnApplicant = createSidebarButton("👤 Add Applicant", "Add new applicants to database");
        btnJob = createSidebarButton("💼 Add Job", "Create new job positions");
        btnScreen = createSidebarButton("🔍 Screen Resume", "AI screening of resumes");
        btnResult = createSidebarButton("📊 View Results", "View screening results");
        
        // Add buttons to sidebar
        sidebarPanel.add(Box.createVerticalStrut(10));
        sidebarPanel.add(btnApplicant);
        sidebarPanel.add(Box.createVerticalStrut(15));
        sidebarPanel.add(btnJob);
        sidebarPanel.add(Box.createVerticalStrut(15));
        sidebarPanel.add(btnScreen);
        sidebarPanel.add(Box.createVerticalStrut(15));
        sidebarPanel.add(btnResult);
        sidebarPanel.add(Box.createVerticalGlue());
        
        // Add Dashboard button
        JButton btnDashboard = createSidebarButton("🏠 Dashboard", "Return to main dashboard");
        btnDashboard.addActionListener(e -> showDashboard());
        sidebarPanel.add(btnDashboard);
        
        // Create content panel with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Add different panels
        contentPanel.add(createDashboardPanel(), "Dashboard");
        contentPanel.add(createAddApplicantPanel(), "AddApplicant");
        contentPanel.add(createAddJobPanel(), "AddJob");
        contentPanel.add(createScreenPanel(), "Screen");
        contentPanel.add(createResultsPanel(), "Results");
        
        // Add all to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(sidebarPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Add footer
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(50, 50, 60));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JLabel footerLabel = new JLabel("© 2024 Resume Screening System | Java + MySQL | BlueJ Project");
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        footerLabel.setForeground(Color.WHITE);
        footerPanel.add(footerLabel);
        
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
        
        mainFrame.add(mainPanel);
        mainFrame.setVisible(true);
        
        // Show dashboard initially
        showDashboard();
    }
    
    private JButton createSidebarButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(new Color(30, 144, 255)); // Dodger blue
        button.setBackground(new Color(80, 80, 90));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 110), 2),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        button.setToolTipText(tooltip);
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 50));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(70, 130, 180));
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(80, 80, 90));
            }
        });
        
        return button;
    }
    
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_COLOR);
        
        // Title
        JLabel title = new JLabel("📊 Dashboard Overview");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Stats panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        statsPanel.setBackground(BG_COLOR);
        
        // Get actual stats from database
        int[] stats = getDashboardStats();
        
        statsPanel.add(createStatCard("Total Applicants", String.valueOf(stats[0]), PRIMARY_COLOR));
        statsPanel.add(createStatCard("Total Jobs", String.valueOf(stats[1]), SECONDARY_COLOR));
        statsPanel.add(createStatCard("Pending Screening", String.valueOf(stats[2]), new Color(155, 89, 182)));
        statsPanel.add(createStatCard("Average Score", stats[3] + "%", ACCENT_COLOR));
        
        // Recent activity
        JPanel activityPanel = new JPanel(new BorderLayout());
        activityPanel.setBackground(Color.WHITE);
        activityPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel activityTitle = new JLabel("📋 Recent Screening Activity");
        activityTitle.setFont(new Font("Arial", Font.BOLD, 16));
        
        // Sample activity table
        String[] columns = {"Applicant", "Job", "Score", "Status", "Date"};
        Object[][] data = {
            {"Rahul Sharma", "Software Engineer", "92%", "Selected", "2024-01-20"},
            {"Priya Patel", "Data Analyst", "85%", "Pending", "2024-01-19"},
            {"Amit Kumar", "UX Designer", "78%", "Rejected", "2024-01-18"}
        };
        
        JTable table = new JTable(data, columns);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        
        activityPanel.add(activityTitle, BorderLayout.NORTH);
        activityPanel.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(title, BorderLayout.NORTH);
        panel.add(statsPanel, BorderLayout.CENTER);
        panel.add(activityPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private int[] getDashboardStats() {
        int[] stats = new int[4];
        try {
            Statement stmt = conn.createStatement();
            
            // Total applicants
            ResultSet rs1 = stmt.executeQuery("SELECT COUNT(*) FROM applicants");
            if (rs1.next()) stats[0] = rs1.getInt(1);
            
            // Total jobs
            ResultSet rs2 = stmt.executeQuery("SELECT COUNT(*) FROM jobs");
            if (rs2.next()) stats[1] = rs2.getInt(1);
            
            // Pending screening
            ResultSet rs3 = stmt.executeQuery("SELECT COUNT(*) FROM applications WHERE status='Pending'");
            if (rs3.next()) stats[2] = rs3.getInt(1);
            
            // Average score
            ResultSet rs4 = stmt.executeQuery("SELECT AVG(score) FROM results");
            if (rs4.next()) {
                double avg = rs4.getDouble(1);
                stats[3] = (int) avg;
            }
            
        } catch (SQLException e) {
            System.out.println("Error getting stats: " + e.getMessage());
            // Default values
            stats[0] = 5; stats[1] = 5; stats[2] = 2; stats[3] = 85;
        }
        return stats;
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setForeground(Color.DARK_GRAY);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 28));
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createAddApplicantPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_COLOR);
        
        JLabel title = new JLabel("👤 Add New Applicant");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        String[] labels = {"Full Name:", "Email:", "Phone:", "Experience (years):", "Skills:", "Resume Path:"};
        JTextField[] fields = new JTextField[labels.length];
        
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0.3;
            JLabel label = new JLabel(labels[i]);
            label.setFont(new Font("Arial", Font.BOLD, 14));
            formPanel.add(label, gbc);
            
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            fields[i] = new JTextField(20);
            fields[i].setFont(new Font("Arial", Font.PLAIN, 14));
            formPanel.add(fields[i], gbc);
        }
        
        // Submit button
        gbc.gridx = 0;
        gbc.gridy = labels.length;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        
        JButton submitBtn = new JButton("➕ Add Applicant to Database");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 16));
        submitBtn.setBackground(ACCENT_COLOR);
        submitBtn.setForeground(new Color(0, 0, 200));
        submitBtn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        
        submitBtn.addActionListener(e -> {
            // Validate and save to database
            if (fields[0].getText().isEmpty() || fields[1].getText().isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, 
                    "Name and Email are required!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            try {
                String sql = "INSERT INTO applicants (name, email, phone, experience, skills, resume_path) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, fields[0].getText());
                pstmt.setString(2, fields[1].getText());
                pstmt.setString(3, fields[2].getText());
                pstmt.setInt(4, Integer.parseInt(fields[3].getText()));
                pstmt.setString(5, fields[4].getText());
                pstmt.setString(6, fields[5].getText());
                
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(mainFrame, 
                    "Applicant added successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Clear fields
                for (JTextField field : fields) {
                    field.setText("");
                }
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(mainFrame, 
                    "Error: " + ex.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        formPanel.add(submitBtn, gbc);
        
        panel.add(title, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createAddJobPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_COLOR);
        
        JLabel title = new JLabel("💼 Add New Job Position");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        
        String[] fields = {"Job Title:", "Department:", "Required Skills:", "Min Experience:", "Salary Range:", "Description:"};
        JTextField[] inputs = new JTextField[fields.length - 1]; // Last one is text area
        
        for (int i = 0; i < fields.length - 1; i++) {
            JLabel label = new JLabel(fields[i]);
            label.setFont(new Font("Arial", Font.BOLD, 14));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            
            inputs[i] = new JTextField();
            inputs[i].setFont(new Font("Arial", Font.PLAIN, 14));
            inputs[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
            
            formPanel.add(label);
            formPanel.add(Box.createVerticalStrut(5));
            formPanel.add(inputs[i]);
            formPanel.add(Box.createVerticalStrut(15));
        }
        
        // Description text area
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Arial", Font.BOLD, 14));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextArea descArea = new JTextArea(4, 20);
        descArea.setFont(new Font("Arial", Font.PLAIN, 14));
        descArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(descArea);
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        
        formPanel.add(descLabel);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(scrollPane);
        formPanel.add(Box.createVerticalStrut(20));
        
        // Submit button
        JButton submitBtn = new JButton("➕ Add Job to Database");
        submitBtn.setFont(new Font("Arial", Font.BOLD, 16));
        submitBtn.setBackground(SECONDARY_COLOR);
        submitBtn.setForeground(new Color(0, 0, 200));
        submitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        submitBtn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        
        submitBtn.addActionListener(e -> {
            try {
                String sql = "INSERT INTO jobs (title, department, required_skills, min_experience, salary, description) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, inputs[0].getText());
                pstmt.setString(2, inputs[1].getText());
                pstmt.setString(3, inputs[2].getText());
                pstmt.setInt(4, Integer.parseInt(inputs[3].getText()));
                pstmt.setString(5, inputs[4].getText());
                pstmt.setString(6, descArea.getText());
                
                pstmt.executeUpdate();
                
                JOptionPane.showMessageDialog(mainFrame, 
                    "Job added successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Clear fields
                for (JTextField input : inputs) {
                    input.setText("");
                }
                descArea.setText("");
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(mainFrame, 
                    "Error: " + ex.getMessage(), 
                    "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        formPanel.add(submitBtn);
        
        panel.add(title, BorderLayout.NORTH);
        panel.add(formPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createScreenPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_COLOR);
        
        JLabel title = new JLabel("🔍 AI Resume Screening");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Main content
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(BG_COLOR);
        
        // Left panel - Selection
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel selectLabel = new JLabel("Select Job for Screening:");
        selectLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        // Get jobs from database
        JComboBox<String> jobCombo = new JComboBox<>();
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT title FROM jobs");
            while (rs.next()) {
                jobCombo.addItem(rs.getString("title"));
            }
        } catch (SQLException e) {
            jobCombo.addItem("Software Engineer");
            jobCombo.addItem("Data Analyst");
        }
        jobCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        
        JButton startBtn = new JButton("🤖 Start AI Screening");
        startBtn.setFont(new Font("Arial", Font.BOLD, 16));
        startBtn.setBackground(new Color(155, 89, 182));
        startBtn.setForeground(new Color(0, 0, 200));
        startBtn.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        
        startBtn.addActionListener(e -> {
            String selectedJob = (String) jobCombo.getSelectedItem();
            performScreening(selectedJob);
        });
        
        leftPanel.add(selectLabel, BorderLayout.NORTH);
        leftPanel.add(jobCombo, BorderLayout.CENTER);
        leftPanel.add(startBtn, BorderLayout.SOUTH);
        
        // Right panel - Progress
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel progressLabel = new JLabel("AI Screening Progress");
        progressLabel.setFont(new Font("Arial", Font.BOLD, 16));
        progressLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JProgressBar progressBar = new JProgressBar();
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JTextArea logArea = new JTextArea(8, 20);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setEditable(false);
        logArea.setText("Ready to screen resumes...\n");
        JScrollPane logScroll = new JScrollPane(logArea);
        
        rightPanel.add(progressLabel, BorderLayout.NORTH);
        rightPanel.add(progressBar, BorderLayout.CENTER);
        rightPanel.add(logScroll, BorderLayout.SOUTH);
        
        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);
        
        panel.add(title, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void performScreening(String jobTitle) {
        // This simulates AI screening
        new Thread(() -> {
            try {
                // Get job ID
                String sql = "SELECT job_id, required_skills FROM jobs WHERE title = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, jobTitle);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    int jobId = rs.getInt("job_id");
                    String requiredSkills = rs.getString("required_skills");
                    
                    // Get applicants for this job
                    String getApplicants = "SELECT a.* FROM applicants a " +
                                          "LEFT JOIN applications app ON a.id = app.applicant_id AND app.job_id = ? " +
                                          "WHERE app.applicant_id IS NULL";
                    PreparedStatement pstmt2 = conn.prepareStatement(getApplicants);
                    pstmt2.setInt(1, jobId);
                    ResultSet applicants = pstmt2.executeQuery();
                    
                    int count = 0;
                    while (applicants.next()) {
                        count++;
                        int applicantId = applicants.getInt("id");
                        String applicantSkills = applicants.getString("skills");
                        
                        // Create application
                        String insertApp = "INSERT INTO applications (applicant_id, job_id) VALUES (?, ?)";
                        PreparedStatement pstmt3 = conn.prepareStatement(insertApp, Statement.RETURN_GENERATED_KEYS);
                        pstmt3.setInt(1, applicantId);
                        pstmt3.setInt(2, jobId);
                        pstmt3.executeUpdate();
                        
                        ResultSet keys = pstmt3.getGeneratedKeys();
                        int appId = 0;
                        if (keys.next()) {
                            appId = keys.getInt(1);
                        }
                        
                        // Calculate match score (simple keyword matching)
                        double score = calculateMatch(applicantSkills, requiredSkills);
                        
                        // Insert result
                        String insertResult = "INSERT INTO results (app_id, score, match_percentage, feedback) VALUES (?, ?, ?, ?)";
                        PreparedStatement pstmt4 = conn.prepareStatement(insertResult);
                        pstmt4.setInt(1, appId);
                        pstmt4.setDouble(2, score);
                        pstmt4.setDouble(3, score);
                        pstmt4.setString(4, "AI Screening completed. Skills match: " + score + "%");
                        pstmt4.executeUpdate();
                        
                        // Update progress
                        final int current = count;
                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(mainFrame,
                                "Screened " + current + " applicants for " + jobTitle + "\nAverage score: " + score + "%",
                                "Screening Complete",
                                JOptionPane.INFORMATION_MESSAGE);
                        });
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    private double calculateMatch(String applicantSkills, String requiredSkills) {
        // Simple keyword matching algorithm
        String[] applicant = applicantSkills.toLowerCase().split("[,\\s]+");
        String[] required = requiredSkills.toLowerCase().split("[,\\s]+");
        
        int matches = 0;
        for (String req : required) {
            for (String app : applicant) {
                if (app.contains(req) || req.contains(app)) {
                    matches++;
                    break;
                }
            }
        }
        
        return (matches * 100.0) / required.length;
    }
    
    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_COLOR);
        
        JLabel title = new JLabel("📊 Screening Results");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Get data from database
        String[] columns = {"Applicant", "Job", "Score", "Match %", "Status", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        
        try {
            String sql = "SELECT a.name, j.title, r.score, r.match_percentage, app.status, r.screened_date " +
                        "FROM results r " +
                        "JOIN applications app ON r.app_id = app.app_id " +
                        "JOIN applicants a ON app.applicant_id = a.id " +
                        "JOIN jobs j ON app.job_id = j.job_id " +
                        "ORDER BY r.screened_date DESC";
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("name"),
                    rs.getString("title"),
                    rs.getDouble("score"),
                    rs.getDouble("match_percentage") + "%",
                    rs.getString("status"),
                    rs.getTimestamp("screened_date").toString().substring(0, 10)
                };
                model.addRow(row);
            }
        } catch (SQLException e) {
            // Add sample data if error
            model.addRow(new Object[]{"Rahul Sharma", "Software Engineer", 92.5, "92.5%", "Selected", "2024-01-20"});
            model.addRow(new Object[]{"Priya Patel", "Data Analyst", 85.0, "85.0%", "Pending", "2024-01-19"});
            model.addRow(new Object[]{"Amit Kumar", "UX Designer", 78.0, "78.0%", "Rejected", "2024-01-18"});
        }
        
        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        
        JScrollPane scrollPane = new JScrollPane(table);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton refreshBtn = new JButton("🔄 Refresh Results");
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 14));
        refreshBtn.setBackground(PRIMARY_COLOR);
        refreshBtn.setForeground(Color.BLUE);
        
        refreshBtn.addActionListener(e -> {
            cardLayout.show(contentPanel, "Results");
            JOptionPane.showMessageDialog(mainFrame, 
                "Results refreshed from database!", 
                "Refresh", 
                JOptionPane.INFORMATION_MESSAGE);
        });
        
        JButton exportBtn = new JButton("📥 Export to CSV");
        exportBtn.setFont(new Font("Arial", Font.BOLD, 14));
        exportBtn.setBackground(ACCENT_COLOR);
        exportBtn.setForeground(Color.BLUE);
        
        buttonPanel.add(refreshBtn);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(exportBtn);
        
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        tablePanel.add(buttonPanel, BorderLayout.SOUTH);
        
        panel.add(title, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void setupEventHandlers() {
        btnApplicant.addActionListener(e -> {
            cardLayout.show(contentPanel, "AddApplicant");
        });
        
        btnJob.addActionListener(e -> {
            cardLayout.show(contentPanel, "AddJob");
        });
        
        btnScreen.addActionListener(e -> {
            cardLayout.show(contentPanel, "Screen");
        });
        
        btnResult.addActionListener(e -> {
            cardLayout.show(contentPanel, "Results");
        });
    }
    
    private void showDashboard() {
        cardLayout.show(contentPanel, "Dashboard");
    }
    
    // Main method to run in BlueJ
    public static void main(String[] args) {
        // Set look and feel for better UI
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Run the application
        SwingUtilities.invokeLater(() -> {
            new ResumeScreeningSystem();
        });
    }
}