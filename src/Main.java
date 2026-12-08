import java.sql.*;
import java.util.Scanner;

public class Main {
    static final String URL = "jdbc:mysql://localhost:3306/lab_borrowing";
    static final String USER = "root";
    static final String PASSWORD = ""; // Change if your MySQL root account has a password.

    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            Connection test = DriverManager.getConnection(URL, USER, PASSWORD);
            test.close();
            System.out.println("Connected to MySQL successfully!");
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return;
        }

        int choice;
        do {
            System.out.println("\n===== LAB EQUIPMENT BORROWING SYSTEM =====");
            System.out.println("1. Add Borrower");
            System.out.println("2. View Borrowers");
            System.out.println("3. Update Borrower");
            System.out.println("4. Delete Borrower");
            System.out.println("5. Add Equipment Loan");
            System.out.println("6. View Equipment Loans");
            System.out.println("7. Update Equipment Loan");
            System.out.println("8. Delete Equipment Loan");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            choice = readInt();

            try {
                switch (choice) {
                    case 1: addBorrower(); break;
                    case 2: viewBorrowers(); break;
                    case 3: updateBorrower(); break;
                    case 4: deleteBorrower(); break;
                    case 5: addLoan(); break;
                    case 6: viewLoans(); break;
                    case 7: updateLoan(); break;
                    case 8: deleteLoan(); break;
                    case 0: System.out.println("Goodbye."); break;
                    default: System.out.println("Invalid option.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
                if (e.getErrorCode() == 1451) {
                    System.out.println("Delete the borrower's loan records first.");
                }
            }
        } while (choice != 0);
    }

    static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    static int readInt() {
        while (!input.hasNextInt()) {
            System.out.print("Enter a valid whole number: ");
            input.nextLine();
        }
        int value = input.nextInt();
        input.nextLine();
        return value;
    }

    static String readText(String message) {
        System.out.print(message);
        return input.nextLine().trim();
    }

    static void addBorrower() throws SQLException {
        String sql = "INSERT INTO borrowers (full_name, department, contact_number) VALUES (?, ?, ?)";
        String name = readText("Full name: ");
        String department = readText("Department/Course: ");
        String contact = readText("Contact number: ");

        if (name.isEmpty() || department.isEmpty() || contact.isEmpty()) {
            System.out.println("All fields are required.");
            return;
        }

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, department);
            ps.setString(3, contact);
            ps.executeUpdate();
            System.out.println("Borrower added.");
        }
    }

    static void viewBorrowers() throws SQLException {
        String sql = "SELECT * FROM borrowers";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\nID | NAME | DEPARTMENT | CONTACT");
            while (rs.next()) {
                System.out.println(rs.getInt("borrower_id") + " | "
                        + rs.getString("full_name") + " | "
                        + rs.getString("department") + " | "
                        + rs.getString("contact_number"));
            }
        }
    }

    static void updateBorrower() throws SQLException {
        System.out.print("Borrower ID: ");
        int id = readInt();
        String name = readText("New full name: ");
        String department = readText("New department/course: ");
        String contact = readText("New contact number: ");

        String sql = "UPDATE borrowers SET full_name=?, department=?, contact_number=? WHERE borrower_id=?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, department);
            ps.setString(3, contact);
            ps.setInt(4, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Borrower updated." : "Borrower ID not found.");
        }
    }

    static void deleteBorrower() throws SQLException {
        System.out.print("Borrower ID: ");
        int id = readInt();
        String sql = "DELETE FROM borrowers WHERE borrower_id=?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Borrower deleted." : "Borrower ID not found.");
        }
    }

    static void addLoan() throws SQLException {
        System.out.print("Borrower ID: ");
        int borrowerId = readInt();

        if (!borrowerExists(borrowerId)) {
            System.out.println("Borrower ID does not exist. Add the borrower first.");
            return;
        }

        String equipment = readText("Equipment name: ");
        System.out.print("Quantity: ");
        int quantity = readInt();
        System.out.print("Daily rate: ");
        double rate = input.nextDouble();
        System.out.print("Number of days: ");
        int days = input.nextInt();
        input.nextLine();

        if (quantity <= 0 || rate < 0 || days <= 0 || equipment.isEmpty()) {
            System.out.println("Enter a valid equipment name, positive quantity/days, and non-negative rate.");
            return;
        }

        double total = quantity * rate * days;
        String sql = "INSERT INTO equipment_loans "
                + "(borrower_id, equipment_name, quantity, daily_rate, days_borrowed, total_charge) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, borrowerId);
            ps.setString(2, equipment);
            ps.setInt(3, quantity);
            ps.setDouble(4, rate);
            ps.setInt(5, days);
            ps.setDouble(6, total);
            ps.executeUpdate();
            System.out.printf("Loan saved. Total charge: PHP %.2f%n", total);
        }
    }

    static void viewLoans() throws SQLException {
        String sql = "SELECT l.loan_id, b.full_name, l.equipment_name, l.quantity, "
                + "l.daily_rate, l.days_borrowed, l.total_charge "
                + "FROM equipment_loans l JOIN borrowers b ON l.borrower_id=b.borrower_id";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\nLOAN ID | BORROWER | EQUIPMENT | QTY | RATE | DAYS | TOTAL");
            while (rs.next()) {
                System.out.printf("%d | %s | %s | %d | %.2f | %d | %.2f%n",
                        rs.getInt("loan_id"), rs.getString("full_name"),
                        rs.getString("equipment_name"), rs.getInt("quantity"),
                        rs.getDouble("daily_rate"), rs.getInt("days_borrowed"),
                        rs.getDouble("total_charge"));
            }
        }
    }

    static void updateLoan() throws SQLException {
        System.out.print("Loan ID: ");
        int loanId = readInt();
        System.out.print("Borrower ID: ");
        int borrowerId = readInt();

        if (!borrowerExists(borrowerId)) {
            System.out.println("Borrower ID does not exist.");
            return;
        }

        String equipment = readText("New equipment name: ");
        System.out.print("New quantity: ");
        int quantity = readInt();
        System.out.print("New daily rate: ");
        double rate = input.nextDouble();
        System.out.print("New number of days: ");
        int days = input.nextInt();
        input.nextLine();

        if (quantity <= 0 || rate < 0 || days <= 0 || equipment.isEmpty()) {
            System.out.println("Invalid loan details.");
            return;
        }

        double total = quantity * rate * days;
        String sql = "UPDATE equipment_loans SET borrower_id=?, equipment_name=?, quantity=?, "
                + "daily_rate=?, days_borrowed=?, total_charge=? WHERE loan_id=?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, borrowerId);
            ps.setString(2, equipment);
            ps.setInt(3, quantity);
            ps.setDouble(4, rate);
            ps.setInt(5, days);
            ps.setDouble(6, total);
            ps.setInt(7, loanId);
            int rows = ps.executeUpdate();
            System.out.printf(rows > 0 ? "Loan updated. New total: PHP %.2f%n" : "Loan ID not found.%n", total);
        }
    }

    static void deleteLoan() throws SQLException {
        System.out.print("Loan ID: ");
        int id = readInt();
        String sql = "DELETE FROM equipment_loans WHERE loan_id=?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Loan deleted." : "Loan ID not found.");
        }
    }

    static boolean borrowerExists(int id) throws SQLException {
        String sql = "SELECT borrower_id FROM borrowers WHERE borrower_id=?";
        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
