<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>The Culinary Canvas | Create Account</title>
    
    <link href="https://fonts.googleapis.com/css2?family=Epilogue:wght@400;700;800;900&family=Manrope:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css">
</head>
<body>
    <div class="auth-container">
        <div class="hero-section">
            <img class="hero-bg-image" alt="Chef preparing dish" 
                 src="${pageContext.request.contextPath}/images/C:\Users\user\webapp\image\suggest.jpeg"">
            <div class="hero-overlay"></div>
            
            <div class="hero-content">
                <div class="brand-name">The Culinary Canvas</div>
            </div>
            
            <div class="hero-text">
                <h1 class="hero-title">Start your<br/>culinary journey.</h1>
                <p class="hero-description">
                    Join thousands of chefs and restaurateurs who trust The Culinary Canvas.
                </p>
                <div class="hero-indicators">
                    <div class="indicator-inactive"></div>
                    <div class="indicator-active"></div>
                    <div class="indicator-inactive"></div>
                </div>
            </div>
        </div>
        
        <div class="form-section">
            <div class="form-wrapper">
                <div class="form-header">
                    <h2 class="form-title">Create Account</h2>
                    <p class="form-subtitle">Join our culinary community today</p>
                </div>
                
                <!-- JSTL Error and Success Messages -->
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
                
                <form action="${pageContext.request.contextPath}/register" method="post">
                    <div class="form-group">
                        <label class="form-label" for="fullName">Full Name</label>
                        <input type="text" id="fullName" name="fullName" class="form-input" 
                               placeholder="Chef Julia Child" 
                               value="${submittedName}" required>
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="email">Email Address</label>
                        <input type="email" id="email" name="email" class="form-input" 
                               placeholder="chef@yourbistro.com" 
                               value="${submittedEmail}" required>
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="password">Password</label>
                        <input type="password" id="password" name="password" class="form-input" 
                               placeholder="Create a strong password" required>
                        <div class="strength-meter">
                            <div class="strength-bar" id="strengthBar"></div>
                        </div>
                        <div class="password-hint">
                            Minimum 8 characters with uppercase, lowercase, number & special character
                        </div>
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="confirmPassword">Confirm Password</label>
                        <input type="password" id="confirmPassword" name="confirmPassword" class="form-input" 
                               placeholder="Confirm your password" required>
                    </div>
                    
                    <div class="checkbox-wrapper">
                        <input type="checkbox" id="termsAgree" name="termsAgree" class="checkbox-custom" required>
                        <label class="checkbox-label" for="termsAgree">
                            I agree to the <a href="#" style="color: #154212;">Terms of Service</a>
                        </label>
                    </div>
                    
                    <button type="submit" class="submit-btn">Create Account</button>
                </form>
                
                <div class="login-prompt">
                    <span class="form-subtitle">Already have an account?</span>
                    <a class="login-link" href="${pageContext.request.contextPath}/login">Sign In</a>
                </div>
                
                <div class="footer-links">
                    <a class="footer-link" href="#">Privacy Policy</a>
                    <a class="footer-link" href="#">Terms of Service</a>
                    <a class="footer-link" href="#">Support</a>
                </div>
            </div>
        </div>
    </div>
    
    <script>
        const passwordInput = document.getElementById('password');
        const strengthBar = document.getElementById('strengthBar');
        
        function checkPasswordStrength(password) {
            let strength = 0;
            if (password.length >= 8) strength++;
            if (password.match(/[a-z]/)) strength++;
            if (password.match(/[A-Z]/)) strength++;
            if (password.match(/[0-9]/)) strength++;
            if (password.match(/[@#$%^&+=!*()]/)) strength++;
            
            strengthBar.className = 'strength-bar';
            if (strength <= 2) {
                strengthBar.classList.add('strength-weak');
            } else if (strength <= 4) {
                strengthBar.classList.add('strength-medium');
            } else {
                strengthBar.classList.add('strength-strong');
            }
        }
        
        if (passwordInput) {
            passwordInput.addEventListener('input', function() {
                checkPasswordStrength(this.value);
            });
        }
    </script>
</body>
</html>