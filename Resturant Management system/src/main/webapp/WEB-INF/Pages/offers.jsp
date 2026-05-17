<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Special Offers - The Culinary Canvas</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/offers.css">
</head>
<body>

<!-- Header -->
<div class="header">
    <h1>The Culinary Canvas</h1>
    <div class="user-info">
        <c:choose>
            <c:when test="${not empty sessionScope.userName}">
                <span>Welcome, ${sessionScope.userName}</span>
                <a href="${pageContext.request.contextPath}/menu">Menu</a>
                <a href="${pageContext.request.contextPath}/booking">Book a Table</a>
                <a href="${pageContext.request.contextPath}/logout">Logout</a>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/login">Login</a>
                <a href="${pageContext.request.contextPath}/register">Register</a>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<!-- Navigation -->
<div class="nav-links">
    <a href="${pageContext.request.contextPath}/menu">Menu</a>
    <a href="${pageContext.request.contextPath}/booking">Book a Table</a>
    <a href="${pageContext.request.contextPath}/offers" class="active">Offers</a>
    <c:if test="${sessionScope.userRole == 'admin'}">
        <a href="${pageContext.request.contextPath}/offers?action=admin">Manage Offers</a>
        <a href="${pageContext.request.contextPath}/admin/dashboard">Admin Dashboard</a>
    </c:if>
</div>

<!-- Main Content -->
<div class="main-container">
    <div class="page-title">
        <h2>Special Offers & Promotions</h2>
        <p>Exclusive deals and discounts for our valued customers</p>
    </div>
    
    <!-- Promo Code Section -->
    <div class="promo-section">
        <div class="promo-box">
            <h3>Have a Promo Code?</h3>
            <div class="promo-input-group">
                <input type="text" id="promoCode" placeholder="Enter your promo code">
                <button id="applyPromoBtn" onclick="validatePromo()">Apply</button>
            </div>
            <div id="promoMessage" class="promo-message"></div>
        </div>
    </div>
    
    <!-- Active Offers Section -->
    <c:if test="${not empty activeOffers}">
        <div class="section">
            <div class="section-title">
                <h3>🔥 Active Offers</h3>
                <span class="offer-count">${fn:length(activeOffers)} offers available</span>
            </div>
            
            <div class="offers-grid">
                <c:forEach items="${activeOffers}" var="offer">
                    <div class="offer-card">
                        <div class="offer-badge">ACTIVE</div>
                        <div class="offer-image">
                            <img src="${offer.imageUrl != null ? offer.imageUrl : 'https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=400&h=250&fit=crop'}" alt="${offer.title}">
                        </div>
                        <div class="offer-content">
                            <div class="offer-discount">${offer.formattedDiscount}</div>
                            <h3 class="offer-title">${offer.title}</h3>
                            <p class="offer-description">${offer.description}</p>
                            <div class="offer-code">
                                <span class="code-label">Promo Code:</span>
                                <span class="code-value" onclick="copyCode('${offer.code}')">${offer.code}</span>
                                <span class="copy-tip">Click to copy</span>
                            </div>
                            <div class="offer-date">
                                Valid until: ${offer.formattedEndDate}
                            </div>
                            <c:if test="${not empty offer.terms}">
                                <div class="offer-terms">
                                    <details>
                                        <summary>Terms & Conditions</summary>
                                        <p>${offer.terms}</p>
                                    </details>
                                </div>
                            </c:if>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </c:if>
    
    <!-- Upcoming Offers Section -->
    <c:if test="${not empty upcomingOffers}">
        <div class="section">
            <div class="section-title">
                <h3>📅 Upcoming Offers</h3>
                <span class="offer-count">Coming soon</span>
            </div>
            
            <div class="offers-grid">
                <c:forEach items="${upcomingOffers}" var="offer">
                    <div class="offer-card upcoming">
                        <div class="offer-badge upcoming-badge">COMING SOON</div>
                        <div class="offer-image">
                            <img src="${offer.imageUrl != null ? offer.imageUrl : 'https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=400&h=250&fit=crop'}" alt="${offer.title}">
                        </div>
                        <div class="offer-content">
                            <div class="offer-discount">${offer.formattedDiscount}</div>
                            <h3 class="offer-title">${offer.title}</h3>
                            <p class="offer-description">${offer.description}</p>
                            <div class="offer-date">
                                Starts: ${offer.formattedStartDate}
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </c:if>
    
    <c:if test="${empty activeOffers and empty upcomingOffers}">
        <div class="empty-state">
            <p>No active offers at the moment. Please check back later!</p>
            <a href="${pageContext.request.contextPath}/menu" class="btn-primary">Browse Our Menu</a>
        </div>
    </c:if>
</div>

<!-- Footer -->
<div class="footer">
    <p>&copy; <fmt:formatDate value="<%= new java.util.Date() %>" pattern="yyyy"/> The Culinary Canvas. All rights reserved.</p>
</div>

<script>
    function validatePromo() {
        const code = document.getElementById('promoCode').value;
        const messageDiv = document.getElementById('promoMessage');
        
        if (!code.trim()) {
            messageDiv.innerHTML = 'Please enter a promo code';
            messageDiv.className = 'promo-message error';
            return;
        }
        
        fetch('${pageContext.request.contextPath}/offers?action=validate-code&code=' + encodeURIComponent(code))
            .then(response => response.json())
            .then(data => {
                if (data.valid) {
                    messageDiv.innerHTML = '✓ Promo code applied! You get ' + data.discount;
                    messageDiv.className = 'promo-message success';
                } else {
                    messageDiv.innerHTML = '✗ Invalid or expired promo code';
                    messageDiv.className = 'promo-message error';
                }
            })
            .catch(error => {
                messageDiv.innerHTML = 'Error validating promo code';
                messageDiv.className = 'promo-message error';
            });
    }
    
    function copyCode(code) {
        navigator.clipboard.writeText(code);
        alert('Promo code ' + code + ' copied to clipboard!');
    }
</script>

</body>
</html>