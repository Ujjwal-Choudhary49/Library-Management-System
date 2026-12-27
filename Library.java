import java.sql.*;
import java.util.Scanner;

public class Library {
    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) throws SQLException {
        String url = "jdbc:mysql://localhost:3306/library";
        try (Connection db = DriverManager.getConnection(url, "root", System.getenv("DB_PASSWORD"))) {
            while (true) {
                System.out.println("\n1 Add book  2 Add user  3 List books  4 Issue  5 Return  6 Records  0 Exit");
                String choice = ask("Choice");
                try {
                    switch (choice) {
                        case "1" -> run(db, "INSERT INTO books(title, author) VALUES (?, ?)", ask("Title"), ask("Author"));
                        case "2" -> run(db, "INSERT INTO users(name, email) VALUES (?, ?)", ask("Name"), ask("Email"));
                        case "3" -> show(db, "SELECT id, title, author, IF(available,'available','issued') FROM books");
                        case "4" -> issue(db, ask("Book ID"), ask("User ID"));
                        case "5" -> giveBack(db, ask("Book ID"));
                        case "6" -> show(db, "SELECT i.id, b.title, u.name, i.issued_on, i.returned_on FROM issues i "
                                + "JOIN books b ON b.id = i.book_id JOIN users u ON u.id = i.user_id");
                        case "0" -> { return; }
                        default -> System.out.println("Enter a number from the menu.");
                    }
                } catch (SQLException e) {
                    System.out.println("Database error: " + e.getMessage());
                }
            }
        }
    }

    static String ask(String label) {
        System.out.print(label + ": ");
        return in.nextLine().trim();
    }

    // PreparedStatement keeps user input separate from SQL (prevents SQL injection)
    static int run(Connection db, String sql, String... values) throws SQLException {
        try (PreparedStatement st = db.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) st.setString(i + 1, values[i]);
            int rows = st.executeUpdate();
            System.out.println("Rows changed: " + rows);
            return rows;
        }
    }

    static void show(Connection db, String sql) throws SQLException {
        try (Statement st = db.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            int columns = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                for (int i = 1; i <= columns; i++) System.out.print(rs.getString(i) + " | ");
                System.out.println();
            }
        }
    }

    // Transaction: the book status and the issue record change together or not at all
    static void issue(Connection db, String bookId, String userId) throws SQLException {
        db.setAutoCommit(false);
        try {
            if (run(db, "UPDATE books SET available = FALSE WHERE id = ? AND available", bookId) == 0) {
                System.out.println("Book not available.");
                db.rollback();
                return;
            }
            run(db, "INSERT INTO issues(book_id, user_id, issued_on) VALUES (?, ?, CURDATE())", bookId, userId);
            db.commit();
        } catch (SQLException e) {
            db.rollback();
            throw e;
        } finally {
            db.setAutoCommit(true);
        }
    }

    static void giveBack(Connection db, String bookId) throws SQLException {
        db.setAutoCommit(false);
        try {
            if (run(db, "UPDATE issues SET returned_on = CURDATE() WHERE book_id = ? AND returned_on IS NULL", bookId) > 0)
                run(db, "UPDATE books SET available = TRUE WHERE id = ?", bookId);
            else System.out.println("That book is not issued.");
            db.commit();
        } catch (SQLException e) {
            db.rollback();
            throw e;
        } finally {
            db.setAutoCommit(true);
        }
    }
}
