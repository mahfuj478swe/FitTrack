
package ui;

import javax.swing.*;
import java.time.LocalDate;
import java.util.ArrayList;
import model.Payment;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

import model.Member;
import model.Trainer;
import service.GymService;
import service.FileHandler;

public class GymManagementGUI extends JFrame {

    private GymService service;
    
    private ArrayList<Payment> payments = new ArrayList<>();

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
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // Header
        JLabel heading = new JLabel(
                "FITTRACK - GYM MANAGEMENT SYSTEM",
                JLabel.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setOpaque(true);
        heading.setBackground(new Color(30, 45, 65));
        heading.setForeground(Color.WHITE);
        heading.setPreferredSize(new Dimension(950, 65));

        add(heading, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Dashboard", createDashboard());
        tabs.addTab("Members", createMemberPanel());
        tabs.addTab("Trainers", createTrainerPanel());
        tabs.addTab("Payments", createPaymentPanel());
        
        add(tabs, BorderLayout.CENTER);

        refreshTables();
        refreshDashboard();

        setVisible(true);
    }

    // Dashboard Panel
    private JPanel createDashboard() {

        JPanel panel = new JPanel(new GridLayout(1, 3, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(
                40, 30, 40, 30));

        totalMembers = new JLabel("Total Members: 0");
        totalTrainers = new JLabel("Total Trainers: 0");
        totalRevenue = new JLabel("Total Revenue: 0");

        Font font = new Font("Arial", Font.BOLD, 18);

        totalMembers.setFont(font);
        totalTrainers.setFont(font);
        totalRevenue.setFont(font);

        panel.add(totalMembers);
        panel.add(totalTrainers);
        panel.add(totalRevenue);

        return panel;
    }

    // Member Panel
    private JPanel createMemberPanel() {

        JPanel panel = new JPanel(new BorderLayout());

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

        panel.add(new JScrollPane(memberTable),
                BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        JButton addButton = new JButton("Add Member");
        JButton searchButton = new JButton("Search Member");
        JButton updateButton = new JButton("Update Member");
        JButton deleteButton = new JButton("Delete Member");
        JButton refreshButton = new JButton("Refresh");
        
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

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    // Trainer Panel
    private JPanel createTrainerPanel() {

        JPanel panel = new JPanel(new BorderLayout());

        String[] columns = {
            "ID", "Name", "Age", "Phone",
            "Specialization", "Salary"
        };

        trainerModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        trainerTable = new JTable(trainerModel);

        panel.add(new JScrollPane(trainerTable),
                BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        JButton addButton = new JButton("Add Trainer");
        JButton deleteButton = new JButton("Delete Trainer");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> addTrainer());

        deleteButton.addActionListener(e -> deleteTrainer());

        refreshButton.addActionListener(e -> refreshTables());

        buttons.add(addButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }
    

private JPanel createPaymentPanel() {

    JPanel panel = new JPanel(new BorderLayout(8, 8));

    paymentModel = new DefaultTableModel(
        new String[]{"Member ID", "Amount", "Payment Date", "Status"}, 0
    );

    paymentTable = new JTable(paymentModel);

    JPanel buttons = new JPanel();

    JButton addPaymentButton = new JButton("Add Payment");
    JButton refreshButton = new JButton("Refresh");

    addPaymentButton.addActionListener(e -> addPayment());
    refreshButton.addActionListener(e -> refreshTables());

    buttons.add(addPaymentButton);
    buttons.add(refreshButton);

    panel.add(new JScrollPane(paymentTable), BorderLayout.CENTER);
    panel.add(buttons, BorderLayout.SOUTH);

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
                "Total Members: " + service.getMembers().size());

        totalTrainers.setText(
                "Total Trainers: " + service.getTrainers().size());

        totalRevenue.setText(
                "Total Revenue: " + revenue + " BDT");
    }
}
