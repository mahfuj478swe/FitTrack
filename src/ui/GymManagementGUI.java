
package ui;

import javax.swing.*;
import java.time.LocalDate;
import java.util.ArrayList;
import model.Payment;
import javax.swing.table.DefaultTableModel;
import java.awt.*;


import model.Member;
import model.Trainer;
import service.GymService;
import service.FileHandler;

public class GymManagementGUI extends JFrame {

    private GymService service;
    
    private ArrayList<Payment> payments = new ArrayList<>();
    

    // UI Components
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JPanel sidebar;

    private JButton activeButton;

    // UI Colors
    private final Color PRIMARY =
            new Color(37, 99, 235);

    private final Color SIDEBAR_BG =
            new Color(20, 35, 60);

    private final Color MAIN_BG =
            new Color(245, 247, 251);

    private final Color TEXT_COLOR =
            new Color(40, 50, 65);


    private DefaultTableModel paymentModel;
    private JTable paymentTable;

    private JTable memberTable;
    private JTable trainerTable;

    private DefaultTableModel memberModel;
    private DefaultTableModel trainerModel;

    private JLabel totalMembers;
    private JLabel totalTrainers;
    private JLabel totalRevenue;

    


public GymManagementGUI() {

    service = new GymService();

    // Load saved data
    service.getMembers().addAll(FileHandler.loadMembers());
    service.getTrainers().addAll(FileHandler.loadTrainers());
    payments.addAll(FileHandler.loadPayments());

    setTitle("FitTrack - Gym Management System");
    setSize(1250, 750);
    setMinimumSize(new Dimension(1000, 650));
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    setLayout(new BorderLayout());
    getContentPane().setBackground(MAIN_BG);

    // Header
    add(createHeader(), BorderLayout.NORTH);

    // Sidebar
    sidebar = createSidebar();
    add(sidebar, BorderLayout.WEST);

    // Main Content
    cardLayout = new CardLayout();
    contentPanel = new JPanel(cardLayout);
    contentPanel.setBackground(MAIN_BG);

    contentPanel.add(createDashboard(), "Dashboard");
    contentPanel.add(createMemberPanel(), "Members");
    contentPanel.add(createTrainerPanel(), "Trainers");
    contentPanel.add(createPaymentPanel(), "Payments");

    add(contentPanel, BorderLayout.CENTER);

    cardLayout.show(contentPanel, "Dashboard");

    refreshTables();
    refreshDashboard();

    setVisible(true);
}


// Header Design
private JPanel createHeader() {

    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(Color.WHITE);
    header.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));

    JLabel logo = new JLabel("FITTRACK");
    logo.setFont(new Font("Arial", Font.BOLD, 25));
    logo.setForeground(PRIMARY);

    JLabel subtitle = new JLabel("  GYM MANAGEMENT SYSTEM");
    subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
    subtitle.setForeground(Color.GRAY);

    JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
    left.setBackground(Color.WHITE);
    left.add(logo);
    left.add(subtitle);

    JLabel admin = new JLabel("Admin Panel");
    admin.setFont(new Font("Arial", Font.BOLD, 14));
    admin.setForeground(TEXT_COLOR);

    header.add(left, BorderLayout.WEST);
    header.add(admin, BorderLayout.EAST);

    return header;
}


// Sidebar Design
private JPanel createSidebar() {

    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBackground(SIDEBAR_BG);
    panel.setPreferredSize(new Dimension(220, 0));
    panel.setBorder(BorderFactory.createEmptyBorder(25, 12, 20, 12));

    JLabel menuTitle = new JLabel("  MAIN MENU");
    menuTitle.setForeground(new Color(160, 175, 200));
    menuTitle.setFont(new Font("Arial", Font.BOLD, 12));

    panel.add(menuTitle);
    panel.add(Box.createVerticalStrut(25));

    addNavButton(panel, "Dashboard", "Dashboard");
    addNavButton(panel, "Members", "Members");
    addNavButton(panel, "Trainers", "Trainers");
    addNavButton(panel, "Payments", "Payments");

    panel.add(Box.createVerticalGlue());

    JLabel footer = new JLabel("  FitTrack v2.0");
    footer.setForeground(Color.LIGHT_GRAY);
    panel.add(footer);

    return panel;
}


// Sidebar Navigation Buttons
private void addNavButton(JPanel panel, String text, String page) {

    JButton button = new JButton(text);

    button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
    button.setPreferredSize(new Dimension(190, 48));
    button.setFont(new Font("Arial", Font.BOLD, 14));
    button.setForeground(Color.WHITE);
    button.setBackground(SIDEBAR_BG);
    button.setHorizontalAlignment(SwingConstants.LEFT);
    button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 10));
    button.setFocusPainted(false);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setOpaque(true);

    button.addActionListener(e -> {

        cardLayout.show(contentPanel, page);

        if (activeButton != null) {
            activeButton.setBackground(SIDEBAR_BG);
        }

        button.setBackground(PRIMARY);
        activeButton = button;
    });

    if (page.equals("Dashboard")) {
        button.setBackground(PRIMARY);
        activeButton = button;
    }

    panel.add(button);
    panel.add(Box.createVerticalStrut(8));
}



    // Dashboard Panel

private JPanel createDashboard() {

    JPanel panel = new JPanel(new BorderLayout(20, 25));
    panel.setBackground(MAIN_BG);
    panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

    // Welcome Section
    JPanel welcomePanel = new JPanel();
    welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
    welcomePanel.setBackground(MAIN_BG);

    JLabel heading = new JLabel("Dashboard Overview");
    heading.setFont(new Font("Arial", Font.BOLD, 28));
    heading.setForeground(TEXT_COLOR);

    JLabel subtitle = new JLabel("Welcome back! Here's your gym summary.");
    subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
    subtitle.setForeground(Color.GRAY);

    welcomePanel.add(heading);
    welcomePanel.add(Box.createVerticalStrut(8));
    welcomePanel.add(subtitle);

    panel.add(welcomePanel, BorderLayout.NORTH);

    // Statistics Cards
    JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 20));
    cardsPanel.setBackground(MAIN_BG);

    totalMembers = new JLabel("0");
    totalTrainers = new JLabel("0");
    totalRevenue = new JLabel("0 BDT");

    cardsPanel.add(createStatCard("TOTAL MEMBERS", totalMembers));
    cardsPanel.add(createStatCard("TOTAL TRAINERS", totalTrainers));
    cardsPanel.add(createStatCard("TOTAL REVENUE", totalRevenue));

    panel.add(cardsPanel, BorderLayout.CENTER);

    return panel;
}


// Dashboard Statistics Card
private JPanel createStatCard(String title, JLabel value) {

    JPanel card = new JPanel();
    card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(225, 230, 238)),
        BorderFactory.createEmptyBorder(25, 20, 25, 20)
    ));

    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font("Arial", Font.BOLD, 13));
    titleLabel.setForeground(Color.GRAY);
    titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    value.setFont(new Font("Arial", Font.BOLD, 28));
    value.setForeground(PRIMARY);
    value.setAlignmentX(Component.LEFT_ALIGNMENT);

    card.add(titleLabel);
    card.add(Box.createVerticalStrut(20));
    card.add(value);

    return card;
}

private void styleTable(JTable table) {

    table.setFont(new Font("Arial", Font.PLAIN, 13));
    table.setRowHeight(35);

    table.setBackground(Color.WHITE);
    table.setForeground(TEXT_COLOR);

    table.setSelectionBackground(new Color(219, 234, 254));
    table.setSelectionForeground(TEXT_COLOR);

    table.setGridColor(new Color(235, 238, 243));
    table.setShowVerticalLines(false);
    table.setShowHorizontalLines(true);

    table.setIntercellSpacing(new Dimension(0, 1));
    table.setFillsViewportHeight(true);

    table.getTableHeader().setFont(
        new Font("Arial", Font.BOLD, 13)
    );

    table.getTableHeader().setBackground(
        new Color(239, 243, 249)
    );

    table.getTableHeader().setForeground(TEXT_COLOR);
    table.getTableHeader().setPreferredSize(
        new Dimension(0, 42)
    );

    table.getTableHeader().setReorderingAllowed(false);
}

private void styleButton(JButton button, Color bg, Color fg) {

    button.setFont(new Font("Arial", Font.BOLD, 13));
    button.setBackground(bg);
    button.setForeground(fg);

    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setOpaque(true);

    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setPreferredSize(new Dimension(120, 38));

    button.setBorder(
        BorderFactory.createEmptyBorder(8, 15, 8, 15)
    );
}

private JPanel createPageHeader(String title, String subtitle) {

    JPanel panel = new JPanel();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setBackground(MAIN_BG);
    panel.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
    titleLabel.setForeground(TEXT_COLOR);

    JLabel subtitleLabel = new JLabel(subtitle);
    subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
    subtitleLabel.setForeground(Color.GRAY);

    titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
    subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

    panel.add(titleLabel);
    panel.add(Box.createVerticalStrut(7));
    panel.add(subtitleLabel);

    return panel;
}


    // Member Panel
    private JPanel createMemberPanel() {

    	JPanel panel = new JPanel(new BorderLayout(15, 20));
    	panel.setBackground(MAIN_BG);
    	panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        String[] columns = {
        		"ID", "Name", "Age", "Phone",
        	    "Membership", "Join Date", "Fee",
        	    "Expiry Date", "Status"
        };

        memberModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        memberTable = new JTable(memberModel);
        styleTable(memberTable);

        panel.add(new JScrollPane(memberTable),
                BorderLayout.CENTER);


JPanel topPanel = new JPanel(new BorderLayout(0, 15));
topPanel.setBackground(MAIN_BG);

topPanel.add(
    createPageHeader(
        "Members Management",
        "Manage your gym members and membership details."
    ),
    BorderLayout.NORTH
);

        JPanel buttons = new JPanel();

        JButton addButton = new JButton("Add Member");
        JButton searchButton = new JButton("Search Member");
        JButton updateButton = new JButton("Update Member");
        JButton deleteButton = new JButton("Delete Member");
        JButton refreshButton = new JButton("Refresh");
        
        styleButton(addButton, PRIMARY, Color.WHITE);
        styleButton(searchButton, new Color(14, 165, 233), Color.WHITE);
        styleButton(updateButton, new Color(22, 163, 74), Color.WHITE);
        styleButton(deleteButton, new Color(220, 38, 38), Color.WHITE);
        styleButton(refreshButton, new Color(100, 116, 139), Color.WHITE);
        
        addButton.addActionListener(e -> addMember());
        searchButton.addActionListener(e -> searchMember());
        updateButton.addActionListener(e -> updateMember());
        deleteButton.addActionListener(e -> deleteMember());
        refreshButton.addActionListener(e -> refreshTables());
        
        
        buttons.add(addButton);
        buttons.add(searchButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        topPanel.add(buttons, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);
        return panel;
    }

    // Trainer Panel
    


private JPanel createTrainerPanel() {

    JPanel panel = new JPanel(new BorderLayout(15, 20));
    panel.setBackground(MAIN_BG);
    panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

    // Trainer Table
    String[] columns = {
        "ID", "Name", "Age", "Phone", "Specialization", "Salary"
    };

    trainerModel = new DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    trainerTable = new JTable(trainerModel);
    styleTable(trainerTable);

    panel.add(new JScrollPane(trainerTable), BorderLayout.CENTER);

    // Page Header
    JPanel topPanel = new JPanel(new BorderLayout(0, 15));
    topPanel.setBackground(MAIN_BG);

    topPanel.add(
        createPageHeader(
            "Trainers Management",
            "Manage gym trainers and their information."
        ),
        BorderLayout.NORTH
    );

    // Buttons
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
    buttons.setBackground(MAIN_BG);

    JButton addButton = new JButton("Add Trainer");
    JButton deleteButton = new JButton("Delete Trainer");
    JButton refreshButton = new JButton("Refresh");

    styleButton(addButton, PRIMARY, Color.WHITE);
    styleButton(deleteButton, new Color(220, 38, 38), Color.WHITE);
    styleButton(refreshButton, new Color(100, 116, 139), Color.WHITE);

    addButton.addActionListener(e -> addTrainer());
    deleteButton.addActionListener(e -> deleteTrainer());
    refreshButton.addActionListener(e -> refreshTables());

    buttons.add(addButton);
    buttons.add(deleteButton);
    buttons.add(refreshButton);

    topPanel.add(buttons, BorderLayout.SOUTH);

    panel.add(topPanel, BorderLayout.NORTH);

    return panel;
}


    // Add Member
    private void addMember() {

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField age = new JTextField();
        JTextField phone = new JTextField();

        String[] plans = {
            "Monthly", "3 Months", "6 Months"
        };

        JComboBox<String> plan = new JComboBox<>(plans);

        JTextField fee = new JTextField();

        Object[] fields = {
            "Member ID:", id,
            "Name:", name,
            "Age:", age,
            "Phone:", phone,
            "Membership Plan:", plan,
            "Fee:", fee
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add New Member",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {

            try {

                if (id.getText().trim().isEmpty()
                        || name.getText().trim().isEmpty()
                        || phone.getText().trim().isEmpty()) {

                    throw new IllegalArgumentException(
                            "Please fill all fields.");
                }

                if (service.searchMember(id.getText().trim()) != null) {
                    throw new IllegalArgumentException(
                            "Member ID already exists.");
                }

                int memberAge = Integer.parseInt(age.getText());
                double memberFee = Double.parseDouble(fee.getText());

                if (memberAge <= 0 || memberFee < 0) {
                    throw new IllegalArgumentException(
                            "Invalid age or fee.");
                }

                Member member = new Member(
                    id.getText().trim(),
                    name.getText().trim(),
                    memberAge,
                    phone.getText().trim(),
                    plan.getSelectedItem().toString(),
                    LocalDate.now().toString(),
                    memberFee
                );

                service.addMember(member);

                FileHandler.saveMembers(service.getMembers());

                refreshTables();
                refreshDashboard();

                JOptionPane.showMessageDialog(
                        this, "Member Added Successfully!");

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this, "Enter valid Age and Fee!");

            } catch (IllegalArgumentException ex) {

                JOptionPane.showMessageDialog(
                        this, ex.getMessage());
            }
        }
    }

    // Delete Member
    private void deleteMember() {

        int row = memberTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a member!");
            return;
        }

        String id = memberModel.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this member?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {

            service.deleteMember(id);

            FileHandler.saveMembers(service.getMembers());

            refreshTables();
            refreshDashboard();

            JOptionPane.showMessageDialog(
                    this, "Member Deleted Successfully!");
        }
    }

 // Search Member
 private void searchMember() {

     String keyword = JOptionPane.showInputDialog(
             this,
             "Enter Member ID or Name:"
     );

     if (keyword == null || keyword.trim().isEmpty()) {
         return;
     }

     keyword = keyword.trim().toLowerCase();

     boolean found = false;

     for (int i = 0; i < memberModel.getRowCount(); i++) {

         String id = memberModel.getValueAt(i, 0)
                 .toString().toLowerCase();

         String name = memberModel.getValueAt(i, 1)
                 .toString().toLowerCase();

         if (id.contains(keyword) || name.contains(keyword)) {

             memberTable.setRowSelectionInterval(i, i);

             memberTable.scrollRectToVisible(
                     memberTable.getCellRect(i, 0, true)
             );

             found = true;
             break;
         }
     }

     if (found) {
         JOptionPane.showMessageDialog(
                 this,
                 "Member Found Successfully!"
         );
     } else {
         JOptionPane.showMessageDialog(
                 this,
                 "No Member Found!"
         );
     }
 }


 // Update Member
 private void updateMember() {

     int row = memberTable.getSelectedRow();

     if (row == -1) {
         JOptionPane.showMessageDialog(
                 this, "Please select a member to update!");
         return;
     }

     String id = memberModel.getValueAt(row, 0).toString();

     Member member = service.searchMember(id);

     if (member == null) {
         JOptionPane.showMessageDialog(
                 this, "Member not found!");
         return;
     }

     JTextField name = new JTextField(member.getName());
     JTextField age = new JTextField(
             String.valueOf(member.getAge()));
     JTextField phone = new JTextField(member.getPhone());

     String[] plans = {
         "Monthly", "3 Months", "6 Months"
     };

     JComboBox<String> plan = new JComboBox<>(plans);
     plan.setSelectedItem(member.getMembershipType());

     JTextField fee = new JTextField(
             String.valueOf(member.getFee()));

     Object[] fields = {
         "Member ID:", new JLabel(member.getId()),
         "Name:", name,
         "Age:", age,
         "Phone:", phone,
         "Membership Plan:", plan,
         "Fee:", fee
     };

     int result = JOptionPane.showConfirmDialog(
             this, fields,
             "Update Member Information",
             JOptionPane.OK_CANCEL_OPTION
     );

     if (result == JOptionPane.OK_OPTION) {

         try {
             if (name.getText().trim().isEmpty()
                     || phone.getText().trim().isEmpty()) {
                 throw new IllegalArgumentException(
                         "Please fill all fields!");
             }

             int newAge = Integer.parseInt(age.getText());
             double newFee = Double.parseDouble(fee.getText());

             if (newAge <= 0 || newFee < 0) {
                 throw new IllegalArgumentException(
                         "Invalid age or fee!");
             }

             member.setName(name.getText().trim());
             member.setAge(newAge);
             member.setPhone(phone.getText().trim());
             member.setMembershipType(
                     plan.getSelectedItem().toString());
             member.setFee(newFee);

             FileHandler.saveMembers(service.getMembers());

             refreshTables();
             refreshDashboard();

             JOptionPane.showMessageDialog(
                     this, "Member Updated Successfully!");

         } catch (NumberFormatException ex) {
             JOptionPane.showMessageDialog(
                     this, "Enter valid Age and Fee!");

         } catch (IllegalArgumentException ex) {
             JOptionPane.showMessageDialog(
                     this, ex.getMessage());
         }
     }
 }

//Payment Panel
private JPanel createPaymentPanel() {

  JPanel panel = new JPanel(new BorderLayout(15, 20));
  panel.setBackground(MAIN_BG);
  panel.setBorder(
      BorderFactory.createEmptyBorder(25, 25, 25, 25)
  );

  // Payment Table
  String[] columns = {
      "Member ID", "Amount", "Payment Date", "Status"
  };

  paymentModel = new DefaultTableModel(columns, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
          return false;
      }
  };

  paymentTable = new JTable(paymentModel);
  styleTable(paymentTable);

  panel.add(
      new JScrollPane(paymentTable),
      BorderLayout.CENTER
  );

  // Top Panel
  JPanel topPanel = new JPanel(new BorderLayout(0, 15));
  topPanel.setBackground(MAIN_BG);

  topPanel.add(
      createPageHeader(
          "Payments Management",
          "Manage gym membership payments and payment records."
      ),
      BorderLayout.NORTH
  );

  // Buttons
  JPanel buttons = new JPanel(
      new FlowLayout(FlowLayout.LEFT, 10, 5)
  );
  buttons.setBackground(MAIN_BG);

  JButton addButton = new JButton("Add Payment");
  JButton refreshButton = new JButton("Refresh");

  styleButton(addButton, PRIMARY, Color.WHITE);
  styleButton(
      refreshButton,
      new Color(100, 116, 139),
      Color.WHITE
  );

  addButton.addActionListener(e -> addPayment());
  refreshButton.addActionListener(e -> refreshTables());

  buttons.add(addButton);
  buttons.add(refreshButton);

  topPanel.add(buttons, BorderLayout.SOUTH);

  panel.add(topPanel, BorderLayout.NORTH);

  return panel;
}


private void addPayment() {

    JTextField memberId = new JTextField();
    JTextField amount = new JTextField();

    JComboBox<String> status = new JComboBox<>(
        new String[]{"Paid", "Unpaid"}
    );

    Object[] fields = {
        "Member ID:", memberId,
        "Amount:", amount,
        "Payment Status:", status
    };

    int result = JOptionPane.showConfirmDialog(
        this,
        fields,
        "Add Payment Record",
        JOptionPane.OK_CANCEL_OPTION
    );

    if (result == JOptionPane.OK_OPTION) {

        try {

            String id = memberId.getText().trim();

            if (id.isEmpty()) {
                throw new IllegalArgumentException(
                    "Please enter Member ID!"
                );
            }

            Member member = service.searchMember(id);

            if (member == null) {
                throw new IllegalArgumentException(
                    "Member ID not found!"
                );
            }

            double paymentAmount =
                Double.parseDouble(amount.getText().trim());

            if (paymentAmount < 0) {
                throw new IllegalArgumentException(
                    "Amount cannot be negative!"
                );
            }

            String paymentStatus =
                status.getSelectedItem().toString();

            if (paymentStatus.equals("Unpaid")) {
                paymentAmount = 0;
            }

            Payment payment = new Payment(
                id,
                paymentAmount,
                LocalDate.now().toString(),
                paymentStatus
            );

            payments.add(payment);

            FileHandler.savePayments(payments);

            refreshTables();

            JOptionPane.showMessageDialog(
                this,
                "Payment Record Added Successfully!"
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid amount!"
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage()
            );
        }
    }
}


    // Add Trainer
    private void addTrainer() {

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField age = new JTextField();
        JTextField phone = new JTextField();
        JTextField specialization = new JTextField();
        JTextField salary = new JTextField();

        Object[] fields = {
            "Trainer ID:", id,
            "Name:", name,
            "Age:", age,
            "Phone:", phone,
            "Specialization:", specialization,
            "Salary:", salary
        };

        int result = JOptionPane.showConfirmDialog(
                this,
                fields,
                "Add New Trainer",
                JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {

            try {

                if (id.getText().trim().isEmpty()
                        || name.getText().trim().isEmpty()
                        || phone.getText().trim().isEmpty()
                        || specialization.getText().trim().isEmpty()) {

                    throw new IllegalArgumentException(
                            "Please fill all fields.");
                }

                for (Trainer t : service.getTrainers()) {
                    if (t.getId().equalsIgnoreCase(
                            id.getText().trim())) {

                        throw new IllegalArgumentException(
                                "Trainer ID already exists.");
                    }
                }

                int trainerAge = Integer.parseInt(age.getText());
                double trainerSalary =
                        Double.parseDouble(salary.getText());

                if (trainerAge <= 0 || trainerSalary < 0) {
                    throw new IllegalArgumentException(
                            "Invalid age or salary.");
                }

                Trainer trainer = new Trainer(
                    id.getText().trim(),
                    name.getText().trim(),
                    trainerAge,
                    phone.getText().trim(),
                    specialization.getText().trim(),
                    trainerSalary
                );

                service.addTrainer(trainer);

                FileHandler.saveTrainers(service.getTrainers());

                refreshTables();
                refreshDashboard();

                JOptionPane.showMessageDialog(
                        this, "Trainer Added Successfully!");

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this, "Enter valid Age and Salary!");

            } catch (IllegalArgumentException ex) {

                JOptionPane.showMessageDialog(
                        this, ex.getMessage());
            }
        }
    }

    // Delete Trainer
    private void deleteTrainer() {

        int row = trainerTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a trainer!");
            return;
        }

        String id = trainerModel.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this trainer?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {

            service.getTrainers().removeIf(
                    t -> t.getId().equalsIgnoreCase(id));

            FileHandler.saveTrainers(service.getTrainers());

            refreshTables();
            refreshDashboard();

            JOptionPane.showMessageDialog(
                    this, "Trainer Deleted Successfully!");
        }
    }

    // Refresh Tables
    private void refreshTables() {

        memberModel.setRowCount(0);

        for (Member m : service.getMembers()) {

            memberModel.addRow(new Object[] {
                m.getId(),
                m.getName(),
                m.getAge(),
                m.getPhone(),
                m.getMembershipType(),
                m.getJoinDate(),
                m.getFee(),
                m.getExpiryDate(),
                m.getMembershipStatus()
            });
        }

        trainerModel.setRowCount(0);

        for (Trainer t : service.getTrainers()) {

            trainerModel.addRow(new Object[] {
                t.getId(),
                t.getName(),
                t.getAge(),
                t.getPhone(),
                t.getSpecialization(),
                t.getSalary()
            });
        }
        paymentModel.setRowCount(0);

        for (Payment p : payments) {

            paymentModel.addRow(new Object[]{
                p.getMemberId(),
                p.getAmount(),
                p.getPaymentDate(),
                p.getStatus()
            });
        }

    }

    
    
    // Refresh Dashboard

private void refreshDashboard() {

    double revenue = 0;

    for (Member m : service.getMembers()) {
        revenue += m.getFee();
    }

    totalMembers.setText(
        String.valueOf(service.getMembers().size())
    );

    totalTrainers.setText(
        String.valueOf(service.getTrainers().size())
    );

    totalRevenue.setText(
        String.format("%.2f BDT", revenue)
    );
}
}