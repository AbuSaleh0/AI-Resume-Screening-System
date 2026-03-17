package com.resumescreener.db;

import com.resumescreener.model.Candidate;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * DatabaseManager handles all SQLite database operations.
 * Creates tables, inserts data, and queries results.
 */
public class DatabaseManager {

    /** Path to the SQLite database file */
    private static final String DB_URL = "jdbc:sqlite:resume_screener.db";

    /** Active database connection */
    private Connection connection;

    /**
     * Initializes the database connection and creates tables if they don't exist.
     */
    public void initialize() {
        try {
            // Load SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");

            // Connect to database (creates file if not exists)
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("[Database] Connected to SQLite database.");

            // Create tables
            createTables();

        } catch (ClassNotFoundException e) {
            System.err.println("[Database] SQLite JDBC driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("[Database] Connection error: " + e.getMessage());
        }
    }

    /**
     * Creates the database tables if they don't already exist.
     */
    private void createTables() throws SQLException {
        Statement stmt = connection.createStatement();

        // Candidates table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS candidates (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                resume_text TEXT
            )
        """);

        // Jobs table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS jobs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT,
                description TEXT NOT NULL
            )
        """);

        // Results table
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS results (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                candidate_id INTEGER NOT NULL,
                job_id INTEGER NOT NULL,
                score REAL DEFAULT 0.0,
                matched_keywords TEXT,
                FOREIGN KEY (candidate_id) REFERENCES candidates(id),
                FOREIGN KEY (job_id) REFERENCES jobs(id)
            )
        """);

        stmt.close();
        System.out.println("[Database] Tables created/verified successfully.");
    }

    /**
     * Inserts a candidate into the database and sets the generated ID.
     *
     * @param candidate the candidate to insert
     * @return the generated ID
     */
    public int insertCandidate(Candidate candidate) throws SQLException {
        String sql = "INSERT INTO candidates (name, resume_text) VALUES (?, ?)";
        PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pstmt.setString(1, candidate.getName());
        pstmt.setString(2, candidate.getResumeText());
        pstmt.executeUpdate();

        ResultSet keys = pstmt.getGeneratedKeys();
        int id = -1;
        if (keys.next()) {
            id = keys.getInt(1);
            candidate.setId(id);
        }

        pstmt.close();
        System.out.println("[Database] Inserted candidate: " + candidate.getName() + " (ID: " + id + ")");
        return id;
    }

    /**
     * Inserts a job description into the database.
     *
     * @param title       job title (can be null)
     * @param description job description text
     * @return the generated job ID
     */
    public int insertJob(String title, String description) throws SQLException {
        String sql = "INSERT INTO jobs (title, description) VALUES (?, ?)";
        PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pstmt.setString(1, title);
        pstmt.setString(2, description);
        pstmt.executeUpdate();

        ResultSet keys = pstmt.getGeneratedKeys();
        int id = -1;
        if (keys.next()) {
            id = keys.getInt(1);
        }

        pstmt.close();
        System.out.println("[Database] Inserted job (ID: " + id + ")");
        return id;
    }

    /**
     * Saves the matching result for a candidate and job.
     *
     * @param candidateId    the candidate's database ID
     * @param jobId          the job's database ID
     * @param score          the matching score
     * @param matchedKeywords list of matched keywords
     */
    public void saveResult(int candidateId, int jobId, double score,
                           List<String> matchedKeywords) throws SQLException {
        String sql = "INSERT INTO results (candidate_id, job_id, score, matched_keywords) VALUES (?, ?, ?, ?)";
        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, candidateId);
        pstmt.setInt(2, jobId);
        pstmt.setDouble(3, score);
        pstmt.setString(4, String.join(", ", matchedKeywords));
        pstmt.executeUpdate();
        pstmt.close();
    }

    /**
     * Retrieves all candidates from the database.
     */
    public List<Candidate> getAllCandidates() throws SQLException {
        List<Candidate> candidates = new ArrayList<>();
        String sql = "SELECT * FROM candidates";
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        while (rs.next()) {
            Candidate c = new Candidate(rs.getString("name"), rs.getString("resume_text"));
            c.setId(rs.getInt("id"));
            candidates.add(c);
        }

        rs.close();
        stmt.close();
        return candidates;
    }

    /**
     * Retrieves ranked results for a specific job.
     */
    public List<Candidate> getResultsByJob(int jobId) throws SQLException {
        List<Candidate> results = new ArrayList<>();
        String sql = """
            SELECT c.id, c.name, c.resume_text, r.score, r.matched_keywords
            FROM results r
            JOIN candidates c ON r.candidate_id = c.id
            WHERE r.job_id = ?
            ORDER BY r.score DESC
        """;

        PreparedStatement pstmt = connection.prepareStatement(sql);
        pstmt.setInt(1, jobId);
        ResultSet rs = pstmt.executeQuery();

        while (rs.next()) {
            Candidate c = new Candidate(rs.getString("name"), rs.getString("resume_text"));
            c.setId(rs.getInt("id"));
            c.setScore(rs.getDouble("score"));

            // Parse matched keywords from comma-separated string
            String keywords = rs.getString("matched_keywords");
            if (keywords != null && !keywords.isEmpty()) {
                c.setMatchedKeywords(Arrays.asList(keywords.split(", ")));
            }
            results.add(c);
        }

        rs.close();
        pstmt.close();
        return results;
    }

    /**
     * Clears all data from all tables (for fresh analysis).
     */
    public void clearAllData() throws SQLException {
        Statement stmt = connection.createStatement();
        stmt.execute("DELETE FROM results");
        stmt.execute("DELETE FROM candidates");
        stmt.execute("DELETE FROM jobs");
        stmt.close();
        System.out.println("[Database] All data cleared.");
    }

    /**
     * Closes the database connection.
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[Database] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[Database] Error closing connection: " + e.getMessage());
        }
    }
}
