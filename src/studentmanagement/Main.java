
package studentmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class Main extends JFrame {

    private JTextField idField;
    private JTextField nameField;
    private JTextField ageField;
    private JTextField scoreField;

    private JTable table;
    private DefaultTableModel model;

    private static final String FILE_NAME = "students.txt";

    public Main() {

        setTitle("Student Management System");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        idField = new JTextField();
        nameField = new JTextField();
        ageField = new JTextField();
        scoreField = new JTextField();

        inputPanel.add(new JLabel("Student ID:"));
        inputPanel.add(idField);

        inputPanel.add(new JLabel("Student Name:"));
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Age:"));
        inputPanel.add(ageField);

        inputPanel.add(new JLabel("Score:"));
        inputPanel.add(scoreField);

        model = new DefaultTableModel(
            new String[]{"ID", "Name", "Age", "Score"}, 0
        );

        table = new JTable(model);

        JButton addButton = new JButton("Add");
        JButton deleteButton = new JButton("Delete");
        JButton editButton = new JButton("Update");
        JButton searchButton = new JButton("Search");
        JButton statsButton = new JButton("Statistics");
        JButton clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(editButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(statsButton);
        buttonPanel.add(clearButton);

        add(inputPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loadStudents();

        addButton.addActionListener(e -> addStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        editButton.addActionListener(e -> editStudent());
        searchButton.addActionListener(e -> searchStudent());
        statsButton.addActionListener(e -> showStatistics());
        clearButton.addActionListener(e -> clearFields());

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();

                if (row >= 0) {
                    idField.setText(model.getValueAt(row, 0).toString());
                    nameField.setText(model.getValueAt(row, 1).toString());
                    ageField.setText(model.getValueAt(row, 2).toString());
                    scoreField.setText(model.getValueAt(row, 3).toString());
                }
            }
        });

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                saveStudents();
            }
        });

        setVisible(true);
    }

    private boolean validInput() {

        String id = idField.getText().trim();
        String name = nameField.getText().trim();

        if (id.isEmpty() || name.isEmpty()
                || ageField.getText().trim().isEmpty()
                || scoreField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                "Please fill in all fields.");
            return false;
        }

        if (id.contains("|") || name.contains("|")) {
            JOptionPane.showMessageDialog(this,
                "ID and name cannot contain |.");
            return false;
        }

        try {
            int age = Integer.parseInt(ageField.getText().trim());
            double score = Double.parseDouble(scoreField.getText().trim());

            if (age <= 0 || score < 0 || score > 100) {
                JOptionPane.showMessageDialog(this,
                    "Please enter valid age and score.");
                return false;
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Age and score must be numbers.");
            return false;
        }

        return true;
    }

    private boolean duplicateID(String id, int exceptRow) {

        for (int i = 0; i < model.getRowCount(); i++) {

            if (i != exceptRow &&
                model.getValueAt(i, 0).toString().equals(id)) {
                return true;
            }
        }

        return false;
    }

    private void addStudent() {

        if (!validInput()) return;

        String id = idField.getText().trim();

        if (duplicateID(id, -1)) {
            JOptionPane.showMessageDialog(this,
                "Student ID already exists.");
            return;
        }

        model.addRow(new Object[]{
            id,
            nameField.getText().trim(),
            ageField.getText().trim(),
            scoreField.getText().trim()
        });

        saveStudents();
        clearFields();
    }

    private void deleteStudent() {

        int row = table.getSelectedRow();

        if (row >= 0) {
            model.removeRow(row);
            saveStudents();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this,
                "Please select a student.");
        }
    }

    private void editStudent() {

        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a student.");
            return;
        }

        if (!validInput()) return;

        String id = idField.getText().trim();

        if (duplicateID(id, row)) {
            JOptionPane.showMessageDialog(this,
                "Student ID already exists.");
            return;
        }

        model.setValueAt(id, row, 0);
        model.setValueAt(nameField.getText().trim(), row, 1);
        model.setValueAt(ageField.getText().trim(), row, 2);
        model.setValueAt(scoreField.getText().trim(), row, 3);

        saveStudents();
        clearFields();
    }

    private void searchStudent() {

        String id = JOptionPane.showInputDialog(this,
            "Enter Student ID:");

        if (id == null || id.trim().isEmpty()) return;

        for (int i = 0; i < model.getRowCount(); i++) {

            if (model.getValueAt(i, 0).toString()
                    .equals(id.trim())) {

                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(
                    table.getCellRect(i, 0, true)
                );

                return;
            }
        }

        JOptionPane.showMessageDialog(this,
            "Student not found.");
    }

    private void showStatistics() {

        int count = model.getRowCount();

        if (count == 0) {
            JOptionPane.showMessageDialog(this,
                "No student data available.");
            return;
        }

        double total = 0;
        double highest = -1;
        double lowest = 101;

        for (int i = 0; i < count; i++) {

            double score = Double.parseDouble(
                model.getValueAt(i, 3).toString()
            );

            total += score;
            highest = Math.max(highest, score);
            lowest = Math.min(lowest, score);
        }

        double average = total / count;

        JOptionPane.showMessageDialog(this,
            "Total Students: " + count +
            "\nAverage Score: " + String.format("%.2f", average) +
            "\nHighest Score: " + highest +
            "\nLowest Score: " + lowest,
            "Student Statistics",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void clearFields() {

        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        scoreField.setText("");

        table.clearSelection();
    }

    private void saveStudents() {

        try (BufferedWriter writer =
                new BufferedWriter(new FileWriter(FILE_NAME))) {

            for (int i = 0; i < model.getRowCount(); i++) {

                for (int j = 0; j < 4; j++) {

                    if (j > 0) writer.write("|");

                    writer.write(
                        model.getValueAt(i, j).toString()
                    );
                }

                writer.newLine();
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Error saving data.");
        }
    }

    private void loadStudents() {

        File file = new File(FILE_NAME);

        if (!file.exists()) return;

        try (BufferedReader reader =
                new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|", -1);

                if (data.length == 4) {
                    try {
                        int age = Integer.parseInt(data[2]);
                        double score = Double.parseDouble(data[3]);

                        if (!duplicateID(data[0], -1)
                                && !data[0].isEmpty()
                                && age > 0
                                && score >= 0
                                && score <= 100) {

                            model.addRow(new Object[]{
                                data[0], data[1], age, score
                            });
                        }

                    } catch (NumberFormatException ex) {
                        // Skip invalid data
                    }
                }
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Error loading data.");
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Main();
        });
    }
}
