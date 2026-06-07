package com.moodcast.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.moodcast.service.SentimentService;
import com.moodcast.util.DBConnection;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.sql.*;
import java.util.*;

@WebServlet("/api/analyze")
public class MoodServlet extends HttpServlet {

    private final SentimentService sentiment = new SentimentService();
    private final ObjectMapper     mapper    = new ObjectMapper();

    private static final Map<String, String> EMOJIS = Map.of(
            "very_positive", "🌟",
            "positive",      "😊",
            "neutral",       "😐",
            "negative",      "😔",
            "very_negative", "💔"
    );

    private static final Map<String, String> MESSAGES = Map.of(
            "very_positive", "You're radiating amazing energy! Here's something to celebrate your vibe!",
            "positive",      "Great headspace! Here's music and wisdom to match your mood.",
            "neutral",       "Feeling balanced? Here's something calm and reflective for you.",
            "negative",      "Tough day? We've got some comfort tunes and words for you.",
            "very_negative", "Hang in there. Here's something healing, just for you."
    );

    // Allow frontend (HTML file) to call this API
    private void setCORSHeaders(HttpServletResponse res) {
        res.setHeader("Access-Control-Allow-Origin",  "*");
        res.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res) {
        setCORSHeaders(res);
        res.setStatus(200);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        setCORSHeaders(res);

        String userText = req.getParameter("text");

        // Validate input
        if (userText == null || userText.trim().isEmpty()) {
            res.setStatus(400);
            res.getWriter().write("{\"error\": \"Please enter some text.\"}");
            return;
        }

        // Run sentiment analysis
        String mood = sentiment.analyze(userText.trim());

        // Fetch quotes and music from MySQL
        List<Map<String, String>> quotes = fetchQuotes(mood);
        List<Map<String, String>> music  = fetchMusic(mood);

        // Build response map
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("mood",    mood);
        response.put("emoji",   EMOJIS.getOrDefault(mood, "😐"));
        response.put("message", MESSAGES.getOrDefault(mood, ""));
        response.put("quotes",  quotes);
        response.put("music",   music);

        res.getWriter().write(mapper.writeValueAsString(response));
    }

    private List<Map<String, String>> fetchQuotes(String mood) {
        List<Map<String, String>> list = new ArrayList<>();
        String sql = "SELECT text, author FROM quotes WHERE mood_category = ? ORDER BY RAND() LIMIT 3";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mood);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, String> q = new LinkedHashMap<>();
                q.put("text",   rs.getString("text"));
                q.put("author", rs.getString("author"));
                list.add(q);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private List<Map<String, String>> fetchMusic(String mood) {
        List<Map<String, String>> list = new ArrayList<>();
        String sql = "SELECT title, artist, genre FROM music WHERE mood_category = ? ORDER BY RAND() LIMIT 3";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mood);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, String> m = new LinkedHashMap<>();
                m.put("title",  rs.getString("title"));
                m.put("artist", rs.getString("artist"));
                m.put("genre",  rs.getString("genre"));
                list.add(m);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}