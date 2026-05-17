package com.Resturant.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Cookie;

@WebServlet("/login")
public class logincontroller extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// Database connection parameters
	private static final String DB_URL = "jdbc:mysql://localhost:3306/culinary_canvas_db?useSSL=false&serverTimezone=Asia/Kathmandu";
	private static final String DB_USER = "root";
	private static final String DB_PASSWORD = ""; // Your MySQL password (empty for XAMPP)

	public logincontroller() {
		super();
	}

	// ========== DO GET - Show Login Page ==========
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// Check if user is already logged in
		HttpSession session = request.getSession(false);
		if (session != null && session.getAttribute("userEmail") != null) {
			// User already logged in, redirect to menu
			response.sendRedirect(request.getContextPath() + "/menu");
			return;
		}

		// Check for remember me cookie
		Cookie[] cookies = request.getCookies();
		if (cookies != null) {
			for (Cookie cookie : cookies) {
				if ("savedEmail".equals(cookie.getName())) {
					request.setAttribute("savedEmail", cookie.getValue());
					break;
				}
			}
		}

		// Forward to login page
		request.getRequestDispatcher("/WEB-INF/Pages/login.jsp").forward(request, response);
	}

	// ========== DO POST - Process Login ==========
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// Get form parameters
		String email = request.getParameter("email");
		String password = request.getParameter("password");
		String rememberMe = request.getParameter("remember");

		// Validation
		if (email == null || email.trim().isEmpty()) {
			request.setAttribute("errorMsg", "Please enter your email address.");
			request.getRequestDispatcher("/WEB-INF/Pages/login.jsp").forward(request, response);
			return;
		}

		if (password == null || password.trim().isEmpty()) {
			request.setAttribute("errorMsg", "Please enter your password.");
			request.setAttribute("savedEmail", email);
			request.getRequestDispatcher("/WEB-INF/Pages/login.jsp").forward(request, response);
			return;
		}

		email = email.trim();

		// Authenticate user
		User user = authenticateUser(email, password);

		if (user != null) {
			// Login successful - Create session
			HttpSession session = request.getSession();
			session.setAttribute("userId", user.getUserId());
			session.setAttribute("userEmail", user.getEmail());
			session.setAttribute("userName", user.getFullName());
			session.setAttribute("userRole", user.getRole());
			session.setMaxInactiveInterval(30 * 60); // 30 minutes

			// Remember me functionality
			if (rememberMe != null && rememberMe.equals("on")) {
				Cookie emailCookie = new Cookie("savedEmail", email);
				emailCookie.setMaxAge(30 * 24 * 60 * 60); // 30 days
				emailCookie.setPath(request.getContextPath());
				response.addCookie(emailCookie);
			}

			// Redirect based on role
			if ("admin".equals(user.getRole())) {
				response.sendRedirect(request.getContextPath() + "/admin/dashboard");
			} else {
				response.sendRedirect(request.getContextPath() + "/menu");
			}
		} else {
			// Login failed
			request.setAttribute("errorMsg", "Invalid email or password. Please try again.");
			request.setAttribute("savedEmail", email);
			request.getRequestDispatcher("/WEB-INF/Pages/login.jsp").forward(request, response);
		}
	}

	// ========== Authenticate User from Database ==========
	private User authenticateUser(String email, String password) {
		User user = null;
		String sql = "SELECT user_id, full_name, email, password, role, account_locked FROM users WHERE email = ?";

		try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
				PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, email);
			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				// Check if account is locked
				boolean isLocked = rs.getBoolean("account_locked");
				if (isLocked) {
					return null; // Account is locked
				}

				String dbPassword = rs.getString("password");

				// Compare passwords (plain text for now, add hashing later)
				if (dbPassword.equals(password)) {
					user = new User();
					user.setUserId(rs.getInt("user_id"));
					user.setFullName(rs.getString("full_name"));
					user.setEmail(rs.getString("email"));
					user.setRole(rs.getString("role"));
					user.setAccountLocked(rs.getBoolean("account_locked"));
				}
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return user;
	}

	// ========== Inner User Class ==========
	private class User {
		private int userId;
		private String fullName;
		private String email;
		private String role;
		private boolean accountLocked;

		public int getUserId() {
			return userId;
		}

		public void setUserId(int userId) {
			this.userId = userId;
		}

		public String getFullName() {
			return fullName;
		}

		public void setFullName(String fullName) {
			this.fullName = fullName;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

		public String getRole() {
			return role;
		}

		public void setRole(String role) {
			this.role = role;
		}

		public boolean isAccountLocked() {
			return accountLocked;
		}

		public void setAccountLocked(boolean accountLocked) {
			this.accountLocked = accountLocked;
		}
	}
}