<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>The Culinary Canvas - Home</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/home.css">
</head>
<body>

<!-- Header Section -->
<div class="header">
    <div class="logo">
        <h1>The Culinary Canvas</h1>
        <p>Where artistry meets the dining table</p>
    </div>
    <div class="user-info">
        <c:choose>
            <c:when test="${not empty sessionScope.userName}">
                <span>Welcome, ${sessionScope.userName}</span>
                <a href="${pageContext.request.contextPath}/menu">Menu</a>
                <a href="${pageContext.request.contextPath}/booking">Book a Table</a>
                <a href="${pageContext.request.contextPath}/orders">My Orders</a>
                <c:if test="${sessionScope.userRole == 'admin'}">
                    <a href="${pageContext.request.contextPath}/admin/dashboard">Admin Panel</a>
                </c:if>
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
    <a href="${pageContext.request.contextPath}/home" class="active">Home</a>
    <a href="${pageContext.request.contextPath}/menu">Menu</a>
    <a href="${pageContext.request.contextPath}/offers">Offers</a>
    <a href="${pageContext.request.contextPath}/booking">Book a Table</a>
    <a href="#contact">Contact</a>
</div>

<!-- Hero Section -->
<div class="hero">
    <div class="hero-content">
        <h1>Experience Fine Dining</h1>
        <p>Discover a world of exquisite flavors crafted by our master chefs using the finest ingredients.</p>
        <div class="hero-buttons">
            <a href="${pageContext.request.contextPath}/menu" class="btn-primary">View Menu</a>
            <a href="${pageContext.request.contextPath}/booking" class="btn-secondary">Book a Table</a>
        </div>
    </div>
</div>

<!-- Error Message -->
<c:if test="${not empty errorMsg}">
    <div class="alert alert-error">${errorMsg}</div>
</c:if>

<!-- Stats Section -->
<div class="stats-section">
    <div class="stats-grid">
        <div class="stat-item">
            <div class="stat-number">${totalMenuItems}+</div>
            <div class="stat-label">Dishes</div>
        </div>
        <div class="stat-item">
            <div class="stat-number">${happyCustomers}+</div>
            <div class="stat-label">Happy Customers</div>
        </div>
        <div class="stat-item">
            <div class="stat-number">${yearsExperience}+</div>
            <div class="stat-label">Years of Excellence</div>
        </div>
        <div class="stat-item">
            <div class="stat-number">${chefSpecialty}</div>
            <div class="stat-label">Chef's Specialty</div>
        </div>
    </div>
</div>

<!-- Featured Dishes Section -->
<c:if test="${not empty featuredItems}">
    <div class="section">
        <div class="section-title">
            <h2>Featured Dishes</h2>
            <p>Chef's special selections for this season</p>
        </div>
        
        <div class="featured-grid">
            <c:forEach items="${featuredItems}" var="item">
                <div class="featured-card">
                    <div class="featured-image">
                        <img src="${item.imageUrl != null ? item.imageUrl : 'https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=400&h=300&fit=crop'}" alt="${item.name}">
                        <c:if test="${not empty item.badgeText}">
                            <div class="featured-badge">${item.badgeText}</div>
                        </c:if>
                    </div>
                    <div class="featured-content">
                        <h3>${item.name}</h3>
                        <p>${fn:substring(item.description, 0, 100)}${fn:length(item.description) > 100 ? '...' : ''}</p>
                        <div class="featured-footer">
                            <span class="price">${item.formattedPrice}</span>
                            <a href="${pageContext.request.contextPath}/menu" class="btn-order">Order Now</a>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
</c:if>

<!-- Special Offers Section -->
<c:if test="${not empty activeOffers}">
    <div class="section offers-section">
        <div class="section-title">
            <h2>Special Offers</h2>
            <p>Limited time deals you won't want to miss</p>
        </div>
        
        <div class="offers-grid">
            <c:forEach items="${activeOffers}" var="offer">
                <div class="offer-card">
                    <div class="offer-discount">${offer.formattedDiscount}</div>
                    <h3>${offer.title}</h3>
                    <p>${offer.description}</p>
                    <div class="offer-code">
                        <span>Use Code:</span>
                        <strong>${offer.code}</strong>
                    </div>
                    <div class="offer-date">
                        Valid until: ${offer.formattedEndDate}
                    </div>
                    <a href="${pageContext.request.contextPath}/booking" class="btn-offer">Book Now</a>
                </div>
            </c:forEach>
        </div>
    </div>
</c:if>

<!-- Latest Menu Items Section -->
<c:if test="${not empty latestItems}">
    <div class="section">
        <div class="section-title">
            <h2>Latest from Our Menu</h2>
            <p>New additions to delight your palate</p>
        </div>
        
        <div class="menu-grid">
            <c:forEach items="${latestItems}" var="item">
                <div class="menu-item">
                    <div class="menu-item-image">
                        <img src="${item.imageUrl != null ? item.imageUrl : 'https://images.unsplash.com/photo-1414235077428-338989a2e8c0?w=200&h=200&fit=crop'}" alt="${item.name}">
                    </div>
                    <div class="menu-item-info">
                        <h4>${item.name}</h4>
                        <p>${fn:substring(item.description, 0, 60)}${fn:length(item.description) > 60 ? '...' : ''}</p>
                        <div class="menu-item-footer">
                            <span class="price">${item.formattedPrice}</span>
                            <a href="${pageContext.request.contextPath}/menu" class="btn-view">View Details</a>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
        
        <div class="view-all">
            <a href="${pageContext.request.contextPath}/menu" class="btn-view-all">View Full Menu →</a>
        </div>
    </div>
</c:if>

<!-- About Section -->
<div class="about-section" id="about">
    <div class="about-content">
        <h2>About The Culinary Canvas</h2>
        <p>Founded with a passion for culinary excellence, The Culinary Canvas brings together the finest ingredients, masterful techniques, and artistic presentation to create unforgettable dining experiences.</p>
        <p>Our chefs blend traditional recipes with modern innovation, ensuring every dish tells a story of flavor and creativity.</p>
        <div class="about-features">
            <div class="feature">
                <span>🍽️</span>
                <span>Fine Dining</span>
            </div>
            <div class="feature">
                <span>🥗</span>
                <span>Fresh Ingredients</span>
            </div>
            <div class="feature">
                <span>👨‍🍳</span>
                <span>Expert Chefs</span>
            </div>
            <div class="feature">
                <span>🏆</span>
                <span>Award Winning</span>
            </div>
        </div>
    </div>
</div>

<!-- Contact Section -->
<div class="contact-section" id="contact">
    <h2>Contact Us</h2>
    <div class="contact-grid">
        <div class="contact-info">
            <h3>📍 Location</h3>
            <p>123 Gourmet Street<br>Kathmandu, Nepal</p>
            
            <h3>📞 Phone</h3>
            <p>+977 1-2345678<br>+977 9800000000</p>
            
            <h3>✉️ Email</h3>
            <p>info@culinarycanvas.com<br>reservations@culinarycanvas.com</p>
        </div>
        <div class="contact-hours">
            <h3>🕒 Opening Hours</h3>
            <p><strong>Monday - Friday:</strong> 11:00 AM - 10:00 PM</p>
            <p><strong>Saturday - Sunday:</strong> 10:00 AM - 11:00 PM</p>
            <p><strong>Holidays:</strong> 12:00 PM - 9:00 PM</p>
        </div>
    </div>
</div>

<!-- Footer -->
<div class="footer">
    <p>&copy; <fmt:formatDate value="<%= new java.util.Date() %>" pattern="yyyy"/> The Culinary Canvas. All rights reserved.</p>
    <p>Designed with ❤️ for food lovers</p>
</div>

</body>
</html>