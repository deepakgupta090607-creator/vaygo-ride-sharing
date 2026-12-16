package com.vaygo.service;

import com.vaygo.dao.UserDAO;
import com.vaygo.exceptions.VaygoAuthException;
import com.vaygo.model.Admin;
import com.vaygo.model.Driver;
import com.vaygo.model.Passenger;
import com.vaygo.model.User;

import java.sql.SQLException;

/**
 * AuthService for student registration, login, and campus credentials verification.
 */
public class AuthService {
    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User login(String email, String password) throws VaygoAuthException {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new VaygoAuthException("Email and password cannot be empty.");
        }

        try {
            User user = userDAO.authenticate(email, password);
            if (user == null) {
                throw new VaygoAuthException("Invalid email or password. Please try again.");
            }
            return user;
        } catch (SQLException e) {
            throw new VaygoAuthException("Database connection error during login: " + e.getMessage(), e);
        }
    }

    public User register(String name, String email, String phone, String password,
                         String role, String collegeName, String studentId) throws VaygoAuthException {
        if (name == null || name.trim().length() < 2) {
            throw new VaygoAuthException("Please enter a valid full name.");
        }
        if (email == null || !email.contains("@") || !email.contains(".")) {
            throw new VaygoAuthException("Please enter a valid email address.");
        }
        if (password == null || password.length() < 4) {
            throw new VaygoAuthException("Password must be at least 4 characters long.");
        }

        try {
            if (userDAO.getByEmail(email) != null) {
                throw new VaygoAuthException("An account with this email already exists.");
            }

            User user;
            if ("DRIVER".equalsIgnoreCase(role)) {
                user = new Driver();
            } else if ("ADMIN".equalsIgnoreCase(role)) {
                user = new Admin();
            } else {
                user = new Passenger();
            }

            user.setName(name);
            user.setEmail(email);
            user.setPhone(phone != null ? phone : "");
            user.setPasswordHash(password);
            user.setRole(role != null ? role.toUpperCase() : "PASSENGER");
            user.setCollegeName(collegeName != null && !collegeName.trim().isEmpty() ? collegeName : "Chitkara University");
            user.setStudentId(studentId != null ? studentId : "");
            
            // Auto-verify if using university domain
            if (email.toLowerCase().endsWith("@chitkara.edu.in")) {
                user.setVerified(true);
            } else {
                user.setVerified(false);
            }

            int id = userDAO.createUser(user);
            if (id > 0) {
                user.setUserId(id);
                return user;
            } else {
                throw new VaygoAuthException("Failed to create user account.");
            }
        } catch (SQLException e) {
            throw new VaygoAuthException("Database error during registration: " + e.getMessage(), e);
        }
    }
}
