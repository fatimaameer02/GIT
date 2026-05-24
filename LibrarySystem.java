import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

// ─────────────────────────────────────────────
// Custom Exception Classes
// ─────────────────────────────────────────────

class EmptyFieldException extends Exception {
    public EmptyFieldException(String message) {
        super(message);
    }
}

class InvalidRollNumberException extends Exception {
    public InvalidRollNumberException(String message) {
        super(message);
    }
}

class InvalidDateException extends Exception {
    public InvalidDateException(String message) {
        super(message);
    }
}

class NullSelectionException extends Exception {
    public NullSelectionException(String message) {
        super(message);
    }
}

// Custom user-defined exception (Mandatory)
class BookAlreadyIssuedException extends Exception {
    private String bookTitle;
    public BookAlreadyIssuedException(String bookTitle) {
        super("The book \"" + bookTitle + "\" is already issued. Please choose another book.");
        this.bookTitle = bookTitle;
    }
    public String getBookTitle() {
        return bookTitle;
    }
}

// ─────────────────────────────────────────────
// Main GUI Class
// ─────────────────────────────────────────────

public class LibrarySystem extends JFrame implements ActionListener {

    // Labels
    JLabel nameLabel, rollLabel, categoryLabel, typeLabel,
           issueDateLabel, returnDateLabel, remarksLabel, titleLabel;

    // TextFields
    JTextField nameField, rollField, issueDateField, returnDateField;

    // TextArea
    JTextArea remarksArea;

    // ComboBox
    JComboBox<String> categoryBox;

    // Radio Buttons
    JRadioButton newBook, oldBook;
    ButtonGroup group;

    // Buttons
    JButton submitBtn, resetBtn, exitBtn;

    // Simulated list of already-issued books (for custom exception demo)
    String[] issuedBooks = {"AI", "Networking"};

    public LibrarySystem() {

        setTitle("Library Book Issue System");
        setSize(560, 600);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(240, 248, 255));

        // ── Title Banner ──
        titleLabel = new JLabel("📚 Library Book Issue System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(25, 75, 140));
        titleLabel.setBounds(50, 15, 460, 35);
        add(titleLabel);

        JSeparator sep = new JSeparator();
        sep.setBounds(30, 55, 500, 5);
        add(sep);

        // ── Student Name ──
        nameLabel = new JLabel("Student Name:");
        nameLabel.setBounds(50, 70, 130, 30);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(200, 70, 230, 30);
        add(nameField);

        // ── Roll Number ──
        rollLabel = new JLabel("Roll Number:");
        rollLabel.setBounds(50, 115, 130, 30);
        add(rollLabel);

        rollField = new JTextField();
        rollField.setBounds(200, 115, 230, 30);
        add(rollField);

        // ── Book Category ──
        categoryLabel = new JLabel("Book Category:");
        categoryLabel.setBounds(50, 160, 130, 30);
        add(categoryLabel);

        String[] categories = {"-- Select --", "Programming", "AI", "Database", "Networking"};
        categoryBox = new JComboBox<>(categories);
        categoryBox.setBounds(200, 160, 230, 30);
        add(categoryBox);

        // ── Book Type ──
        typeLabel = new JLabel("Book Type:");
        typeLabel.setBounds(50, 205, 130, 30);
        add(typeLabel);

        newBook = new JRadioButton("New Edition");
        newBook.setBounds(200, 205, 110, 30);
        newBook.setBackground(new Color(240, 248, 255));

        oldBook = new JRadioButton("Old Edition");
        oldBook.setBounds(320, 205, 110, 30);
        oldBook.setBackground(new Color(240, 248, 255));

        group = new ButtonGroup();
        group.add(newBook);
        group.add(oldBook);
        add(newBook);
        add(oldBook);

        // ── Issue Date ──
        issueDateLabel = new JLabel("Issue Date (dd/MM/yyyy):");
        issueDateLabel.setBounds(50, 250, 170, 30);
        add(issueDateLabel);

        issueDateField = new JTextField();
        issueDateField.setBounds(230, 250, 200, 30);
        add(issueDateField);

        // ── Return Date ──
        returnDateLabel = new JLabel("Return Date (dd/MM/yyyy):");
        returnDateLabel.setBounds(50, 295, 175, 30);
        add(returnDateLabel);

        returnDateField = new JTextField();
        returnDateField.setBounds(230, 295, 200, 30);
        add(returnDateField);

        // ── Remarks ──
        remarksLabel = new JLabel("Remarks (optional):");
        remarksLabel.setBounds(50, 340, 140, 30);
        add(remarksLabel);

        remarksArea = new JTextArea();
        remarksArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scroll = new JScrollPane(remarksArea);
        scroll.setBounds(200, 340, 230, 70);
        add(scroll);

        // ── Buttons ──
        submitBtn = new JButton("Issue Book");
        submitBtn.setBounds(60, 445, 130, 38);
        submitBtn.setBackground(new Color(34, 139, 34));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFont(new Font("Arial", Font.BOLD, 13));

        resetBtn = new JButton("Reset");
        resetBtn.setBounds(210, 445, 110, 38);
        resetBtn.setBackground(new Color(255, 165, 0));
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setFont(new Font("Arial", Font.BOLD, 13));

        exitBtn = new JButton("Exit");
        exitBtn.setBounds(340, 445, 110, 38);
        exitBtn.setBackground(new Color(178, 34, 34));
        exitBtn.setForeground(Color.WHITE);
        exitBtn.setFont(new Font("Arial", Font.BOLD, 13));

        add(submitBtn);
        add(resetBtn);
        add(exitBtn);

        submitBtn.addActionListener(this);
        resetBtn.addActionListener(this);
        exitBtn.addActionListener(this);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ─────────────────────────────────────────
    // Validation Methods with Exception Handling
    // ─────────────────────────────────────────

    private void validateFields() throws EmptyFieldException, InvalidRollNumberException,
            NullSelectionException, InvalidDateException, BookAlreadyIssuedException {

        String name = nameField.getText().trim();
        String roll = rollField.getText().trim();
        String issueDate = issueDateField.getText().trim();
        String returnDate = returnDateField.getText().trim();

        // 1. EmptyFieldException
        if (name.isEmpty() || roll.isEmpty() || issueDate.isEmpty() || returnDate.isEmpty()) {
            throw new EmptyFieldException("All required fields must be filled in.\nPlease complete: Name, Roll Number, Issue Date, Return Date.");
        }

        // 2. InvalidRollNumberException
        try {
            if (!roll.matches("\\d+")) {
                throw new InvalidRollNumberException("Roll Number must contain digits only.\nExample: 12345\nYou entered: \"" + roll + "\"");
            }
        } catch (InvalidRollNumberException e) {
            throw e;
        }

        // 3. NumberFormatException (converting roll number to int)
        try {
            int rollInt = Integer.parseInt(roll);
            if (rollInt <= 0) {
                throw new NumberFormatException("Roll number must be a positive number.");
            }
        } catch (NumberFormatException e) {
            throw new InvalidRollNumberException("Invalid Roll Number format: " + e.getMessage());
        }

        // 4. NullSelectionException
        if (categoryBox.getSelectedIndex() == 0) {
            throw new NullSelectionException("Please select a Book Category from the dropdown.");
        }
        if (!newBook.isSelected() && !oldBook.isSelected()) {
            throw new NullSelectionException("Please select a Book Type: New Edition or Old Edition.");
        }

        // 5. InvalidDateException
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        try {
            Date issue = sdf.parse(issueDate);
            Date returnD = sdf.parse(returnDate);
            if (returnD.before(issue) || returnD.equals(issue)) {
                throw new InvalidDateException("Return Date must be after the Issue Date.\nIssue Date: " + issueDate + "\nReturn Date: " + returnDate);
            }
        } catch (ParseException e) {
            throw new InvalidDateException("Invalid date format. Please use dd/MM/yyyy.\nExample: 24/05/2025");
        }

        // 6. Custom Exception — BookAlreadyIssuedException
        String selectedCategory = (String) categoryBox.getSelectedItem();
        for (String issued : issuedBooks) {
            if (issued.equalsIgnoreCase(selectedCategory)) {
                throw new BookAlreadyIssuedException(selectedCategory);
            }
        }
    }

    // ─────────────────────────────────────────
    // Action Performed
    // ─────────────────────────────────────────

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == submitBtn) {
            try {
                // Run all validations
                validateFields();

                // If all validations pass — show success
                String name     = nameField.getText().trim();
                String roll     = rollField.getText().trim();
                String category = (String) categoryBox.getSelectedItem();
                String type     = newBook.isSelected() ? "New Edition" : "Old Edition";
                String issue    = issueDateField.getText().trim();
                String ret      = returnDateField.getText().trim();
                String remarks  = remarksArea.getText().trim();

                JOptionPane.showMessageDialog(this,
                    "✅ Book Issued Successfully!\n\n"
                    + "Student Name : " + name + "\n"
                    + "Roll Number  : " + roll + "\n"
                    + "Book Category: " + category + "\n"
                    + "Book Type    : " + type + "\n"
                    + "Issue Date   : " + issue + "\n"
                    + "Return Date  : " + ret + "\n"
                    + (remarks.isEmpty() ? "" : "Remarks      : " + remarks),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            } catch (EmptyFieldException ex) {
                JOptionPane.showMessageDialog(this,
                    "⚠️ Empty Field Error:\n" + ex.getMessage(),
                    "Empty Field", JOptionPane.WARNING_MESSAGE);

            } catch (InvalidRollNumberException ex) {
                JOptionPane.showMessageDialog(this,
                    "⚠️ Invalid Roll Number:\n" + ex.getMessage(),
                    "Invalid Roll Number", JOptionPane.ERROR_MESSAGE);

            } catch (NullSelectionException ex) {
                JOptionPane.showMessageDialog(this,
                    "⚠️ Selection Required:\n" + ex.getMessage(),
                    "No Selection", JOptionPane.WARNING_MESSAGE);

            } catch (InvalidDateException ex) {
                JOptionPane.showMessageDialog(this,
                    "⚠️ Date Error:\n" + ex.getMessage(),
                    "Invalid Date", JOptionPane.ERROR_MESSAGE);

            } catch (BookAlreadyIssuedException ex) {
                JOptionPane.showMessageDialog(this,
                    "🚫 Book Not Available:\n" + ex.getMessage(),
                    "Already Issued", JOptionPane.ERROR_MESSAGE);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "❌ Unexpected Error:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);

            } finally {
                // finally block always runs
                JOptionPane.showMessageDialog(this,
                    "ℹ️ Operation Completed.",
                    "System Message", JOptionPane.INFORMATION_MESSAGE);
            }
        }

        // ── Reset ──
        else if (e.getSource() == resetBtn) {
            try {
                nameField.setText("");
                rollField.setText("");
                issueDateField.setText("");
                returnDateField.setText("");
                remarksArea.setText("");
                categoryBox.setSelectedIndex(0);
                group.clearSelection();
            } finally {
                JOptionPane.showMessageDialog(this,
                    "ℹ️ Operation Completed. Form has been reset.",
                    "System Message", JOptionPane.INFORMATION_MESSAGE);
            }
        }

        // ── Exit ──
        else if (e.getSource() == exitBtn) {
            try {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to exit?",
                    "Exit", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            } finally {
                // finally runs even if exit is cancelled
                System.out.println("Operation Completed - Exit attempted.");
            }
        }
    }

    // ─────────────────────────────────────────
    // Main Method
    // ─────────────────────────────────────────

    public static void main(String[] args) {
        new LibrarySystem();
    }
}