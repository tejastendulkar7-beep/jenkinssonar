package com.example;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

@SpringBootApplication
@RestController
public class WebProjectApplication {

    private static final Set<String> ALLOWED_REDIRECT_HOSTS = Set.of("localhost", "127.0.0.1", "3.231.165.20");

    @Value("${app.auth.password:}")
    private String configuredPassword;

    @Value("${spring.datasource.url:jdbc:mysql://localhost:3306/users}")
    private String dbUrl;

    @Value("${spring.datasource.username:}")
    private String dbUser;

    @Value("${spring.datasource.password:}")
    private String dbPassword;

    public static void main(String[] args) {
        SpringApplication.run(WebProjectApplication.class, args);
    }

    @GetMapping("/")
    public String home() {
        return "<html>" +
                "<head>" +
                "    <title>CloudFolks HUB</title>" +
                "</head>" +
                "<body style='text-align:center; background-color:#f0f8ff;'>" +
                "    <h1 style='color: #4CAF50;'>Welcome to <span style='color: #00008B;'>CloudFolks HUB</span>!</h1>" +
                "    <p style='font-size:20px; color: #555;'>Empowering Your DevOps Journey</p>" +
                "    <form id='form' method='post' action='/submit' style='margin-top:20px;'>" +
                "        <label for='name'>Name:</label><br>" +
                "        <input type='text' id='name' name='name' required><br><br>" +
                "        <label for='email'>Email:</label><br>" +
                "        <input type='email' id='email' name='email' required><br><br>" +
                "        <button type='submit'>Submit</button>" +
                "    </form>" +
                "</body>" +
                "</html>";
    }

    @PostMapping("/submit")
    public String submit(@RequestParam String name, @RequestParam String email) {
        String safeName = HtmlUtils.htmlEscape(name);
        String safeEmail = HtmlUtils.htmlEscape(email);
        return "<html>" +
                "<head><title>Form Submitted</title></head>" +
                "<body style='text-align:center; background-color:#f0f8ff;'>" +
                "    <h1 style='color: #4CAF50;'>Thank You, " + safeName + "!</h1>" +
                "    <p style='font-size:20px; color: #555;'>Your email (" + safeEmail + ") has been submitted successfully.</p>" +
                "</body>" +
                "</html>";
    }

    @GetMapping("/redirect")
    public ResponseEntity<Void> redirect(@RequestParam String url) {
        try {
            URI target = URI.create(url);
            String host = target.getHost();
            if (target.isAbsolute() && host != null && ALLOWED_REDIRECT_HOSTS.contains(host)) {
                return ResponseEntity.status(HttpStatus.FOUND).location(target).build();
            }
            if (!target.isAbsolute() && url.startsWith("/") && !url.startsWith("//")) {
                return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(url)).build();
            }
        } catch (IllegalArgumentException ignored) {
            // Fall through to bad request response
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String username, @RequestParam String password) {
        if (username == null || username.isBlank() || configuredPassword == null || configuredPassword.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Credentials!");
        }
        if (configuredPassword.equals(password)) {
            return ResponseEntity.ok("Login Successful!");
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Credentials!");
    }

    @GetMapping("/fetchUser")
    public String fetchUser(@RequestParam String username) {
        String sql = "SELECT username FROM users WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return "User found: " + HtmlUtils.htmlEscape(rs.getString("username"));
                }
            }
        } catch (SQLException e) {
            return "Database Error!";
        }
        return "User not found";
    }
}
