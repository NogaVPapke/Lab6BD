import java.sql.*;
import javax.swing.*;
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:library.db";
    private Connection connection;



    public DatabaseManager() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTables();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        // Таблица авторов (было drivers)
        String authorsTable = "CREATE TABLE IF NOT EXISTS authors (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "first_name TEXT NOT NULL," +
                "last_name TEXT NOT NULL)";

        // Таблица произведений (было buses)
        String booksTable = "CREATE TABLE IF NOT EXISTS books (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "title TEXT NOT NULL," +
                "author_id INTEGER," +
                "FOREIGN KEY (author_id) REFERENCES authors(id))";

        // Таблица читателей (было trips)
        String readersTable = "CREATE TABLE IF NOT EXISTS readers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "book_id INTEGER," +
                "author_id INTEGER," +
                "full_name TEXT NOT NULL," +
                "phone TEXT," +
                "FOREIGN KEY (book_id) REFERENCES books(id)," +
                "FOREIGN KEY (author_id) REFERENCES authors(id))";

        stmt.execute(authorsTable);
        stmt.execute(booksTable);
        stmt.execute(readersTable);

        // Тестовые данные
        stmt.execute("INSERT OR IGNORE INTO authors (id, first_name, last_name) VALUES (1, 'Лев', 'Толстой')");
        stmt.execute("INSERT OR IGNORE INTO authors (id, first_name, last_name) VALUES (2, 'Фёдор', 'Достоевский')");
        stmt.execute("INSERT OR IGNORE INTO books (id, title, author_id) VALUES (1, 'Война и мир', 1)");
        stmt.execute("INSERT OR IGNORE INTO books (id, title, author_id) VALUES (2, 'Преступление и наказание', 2)");
        stmt.execute("INSERT OR IGNORE INTO readers (id, full_name, phone) VALUES (1, 'Иванова Анна Петровна', '+79161234567')");
        stmt.execute("INSERT OR IGNORE INTO readers (id, full_name, phone) VALUES (2, 'Петров Сергей Иванович', '+79991234567')");
    }

    // === Авторы (бывшие водители) ===
    public ResultSet getAuthors() throws SQLException {
        return connection.createStatement().executeQuery("SELECT id, first_name, last_name FROM authors");
    }
    public void addAuthor(String firstName, String lastName) throws SQLException {
        String sql = "INSERT INTO authors (first_name, last_name) VALUES (?, ?)";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setString(1, firstName);
        pstmt.setString(2, lastName);
        pstmt.executeUpdate();
    }
    public void updateAuthor(int id, String firstName, String lastName) throws SQLException {
        String sql = "UPDATE authors SET first_name = ?, last_name = ? WHERE id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setString(1, firstName);
        pstmt.setString(2, lastName);
        pstmt.setInt(3, id);
        pstmt.executeUpdate();
    }
    public void deleteAuthor(int id) throws SQLException {
        String sql = "DELETE FROM authors WHERE id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, id);
        pstmt.executeUpdate();
    }

    // === Произведения (бывшие автобусы) ===
    public ResultSet getBooks() throws SQLException {
        return connection.createStatement().executeQuery("SELECT id, title FROM books");
    }
    public void addBook(String title, Integer authorId) throws SQLException {
        String sql = "INSERT INTO books (title, author_id) VALUES (?, ?)";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setString(1, title);
        if (authorId != null) pstmt.setInt(2, authorId); else pstmt.setNull(2, java.sql.Types.INTEGER);
        pstmt.executeUpdate();
    }
    public void updateBook(int id, String title, Integer authorId) throws SQLException {
        String sql = "UPDATE books SET title = ?, author_id = ? WHERE id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setString(1, title);
        if (authorId != null) pstmt.setInt(2, authorId); else pstmt.setNull(2, java.sql.Types.INTEGER);
        pstmt.setInt(3, id);
        pstmt.executeUpdate();
    }
    public void deleteBook(int id) throws SQLException {
        String sql = "DELETE FROM books WHERE id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, id);
        pstmt.executeUpdate();
    }

    // === Читатели (бывшие рейсы) ===
    public ResultSet getReaders() throws SQLException {
        String query = "SELECT r.id, b.title, a.first_name || ' ' || a.last_name as author, " +
                "r.full_name, r.phone " +
                "FROM readers r " +
                "LEFT JOIN books b ON r.book_id = b.id " +
                "LEFT JOIN authors a ON b.author_id = a.id";
        return connection.createStatement().executeQuery(query);
    }
    public void addReader(Integer bookId, Integer authorId, String fullName, String phone) throws SQLException {
        String sql = "INSERT INTO readers (book_id, author_id, full_name, phone) VALUES (?, ?, ?, ?)";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        if (bookId != null) pstmt.setInt(1, bookId); else pstmt.setNull(1, java.sql.Types.INTEGER);
        if (authorId != null) pstmt.setInt(2, authorId); else pstmt.setNull(2, java.sql.Types.INTEGER);
        pstmt.setString(3, fullName);
        pstmt.setString(4, phone);
        pstmt.executeUpdate();
    }
    public void updateReader(int id, Integer bookId, Integer authorId, String fullName, String phone) throws SQLException {
        String sql = "UPDATE readers SET book_id = ?, author_id = ?, full_name = ?, phone = ? WHERE id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        if (bookId != null) pstmt.setInt(1, bookId); else pstmt.setNull(1, java.sql.Types.INTEGER);
        if (authorId != null) pstmt.setInt(2, authorId); else pstmt.setNull(2, java.sql.Types.INTEGER);
        pstmt.setString(3, fullName);
        pstmt.setString(4, phone);
        pstmt.setInt(5, id);
        pstmt.executeUpdate();
    }
    public void deleteReader(int id) throws SQLException {
        String sql = "DELETE FROM readers WHERE id = ?";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, id);
        pstmt.executeUpdate();
    }
}
