<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>The Culinary Canvas | Login</title>
    
    <link href="https://fonts.googleapis.com/css2?family=Epilogue:wght@400;700;800;900&family=Manrope:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body>
    <div class="auth-container">
        <div class="hero-section">
            <img class="hero-bg-image" alt="Restaurant table setting" 
                 src="https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=600&h=800&fit=crop">
            <div class="hero-overlay"></div>
            <div class="hero-content">
                <div class="brand-name">The Culinary Canvas</div>
            </div>
            <div class="hero-text">
                <h1 class="hero-title">Where artistry meets <br/>the dining table.</h1>
                <p class="hero-description">Manage your culinary vision with a platform designed for the modern bistro.</p>
                <div class="hero-indicators">
                    <div class="indicator-active"></div>
                    <div class="indicator-inactive"></div>
                    <div class="indicator-inactive"></div>
                </div>
            </div>
        </div>
        
        <div class="form-section">
            <div class="form-wrapper">
                <div class="form-header">
                    <h2 class="form-title">Welcome Back</h2>
                    <p class="form-subtitle">Please enter your details to access the dashboard.</p>
                </div>
                
                <!-- JSTL Error Message Display -->
                <c:if test="${not empty errorMsg}">
                    <div class="alert alert-error">
                        <span class="material-symbols-outlined" style="font-size: 1rem; vertical-align: middle;">error</span>
                        ${errorMsg}
                    </div>
                </c:if>
                
                <c:if test="${not empty successMsg}">
                    <div class="alert alert-success">
                        <span class="material-symbols-outlined" style="font-size: 1rem; vertical-align: middle;">check_circle</span>
                        ${successMsg}
                    </div>
                </c:if>
                
                <button class="google-btn" onclick="window.location.href='https://accounts.google.com/o/oauth2/auth'">
                    <img class="google-icon" alt="Google" src="https://www.google.com/favicon.ico">
                    Continue with Google
                </button>
                
                <div class="divider">
                    <div class="divider-line"></div>
                    <span class="divider-text">Or use email</span>
                    <div class="divider-line"></div>
                </div>
                
                <form action="${pageContext.request.contextPath}/login" method="post">
                    <div class="form-group">
                        <label class="form-label" for="email">Email Address</label>
                        <input type="email" id="email" name="email" class="form-input" 
                               placeholder="chef@culinarycanvas.com" 
                               value="${cookie.savedEmail.value}" required>
                    </div>
                    
                    <div class="form-group">
                        <div class="password-row">
                            <label class="form-label" for="password">Password</label>
                            <a class="forgot-link" href="${pageContext.request.contextPath}/forgot-password">Forgot?</a>
                        </div>
                        <input type="password" id="password" name="password" class="form-input" 
                               placeholder="••••••••" required>
                    </div>
                    
                    <div class="checkbox-wrapper">
                        <input type="checkbox" id="remember" name="remember" class="checkbox-custom">
                        <label class="checkbox-label" for="remember">Remember me for 30 days</label>
                    </div>
                    
                    <button type="submit" class="submit-btn">Sign In</button>
                </form>
                
                <div class="auth-footer">
                    <p class="register-prompt">New here? <a class="register-link" href="${pageContext.request.contextPath}/register">Register your bistro</a></p>
                    <div class="footer-links">
                        <a class="footer-link" href="#">Privacy Policy</a>
                        <a class="footer-link" href="#">Terms of Service</a>
                        <a class="footer-link" href="#">Support</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>