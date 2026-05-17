<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Make a Reservation - The Culinary Canvas</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/booking.css">
</head>
<body>

<!-- Header -->
<div class="header">
    <h1>The Culinary Canvas</h1>
    <div class="user-info">
        <c:choose>
            <c:when test="${not empty sessionScope.userName}">
                <span>Welcome, ${sessionScope.userName}</span>
                <a href="${pageContext.request.contextPath}/booking?action=my-bookings">My Bookings</a>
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
    <a href="${pageContext.request.contextPath}/booking" class="active">Book a Table</a>
    <c:if test="${not empty sessionScope.userName}">
        <a href="${pageContext.request.contextPath}/booking?action=my-bookings">My Bookings</a>
    </c:if>
    <c:if test="${sessionScope.userRole == 'admin'}">
        <a href="${pageContext.request.contextPath}/booking?action=admin">Manage Bookings</a>
        <a href="${pageContext.request.contextPath}/admin/dashboard">Admin Dashboard</a>
    </c:if>
</div>

<!-- Main Content -->
<div class="main-container">
    <div class="page-title">
        <h2>Make a Reservation</h2>
        <p>Book your table at The Culinary Canvas</p>
    </div>
    
    <!-- Success/Error Messages -->
    <c:if test="${not empty successMsg}">
        <div class="alert alert-success">${successMsg}</div>
    </c:if>
    <c:if test="${not empty errorMsg}">
        <div class="alert alert-error">${errorMsg}</div>
    </c:if>
    
    <!-- Booking Form -->
    <div class="form-container">
        <form action="${pageContext.request.contextPath}/booking" method="post">
            <input type="hidden" name="action" value="create">
            
            <div class="form-row">
                <div class="form-group">
                    <label for="customerName">Full Name *</label>
                    <input type="text" id="customerName" name="customerName" 
                           value="${sessionScope.userName}" required>
                </div>
                
                <div class="form-group">
                    <label for="customerEmail">Email Address *</label>
                    <input type="email" id="customerEmail" name="customerEmail" 
                           value="${sessionScope.userEmail}" required>
                </div>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="customerPhone">Phone Number *</label>
                    <input type="tel" id="customerPhone" name="customerPhone" 
                           placeholder="e.g., 9800000000" required>
                </div>
                
                <div class="form-group">
                    <label for="numberOfGuests">Number of Guests *</label>
                    <select id="numberOfGuests" name="numberOfGuests" required>
                        <option value="">Select</option>
                        <option value="1">1 Guest</option>
                        <option value="2">2 Guests</option>
                        <option value="3">3 Guests</option>
                        <option value="4">4 Guests</option>
                        <option value="5">5 Guests</option>
                        <option value="6">6 Guests</option>
                        <option value="7">7 Guests</option>
                        <option value="8">8 Guests</option>
                        <option value="9">9 Guests</option>
                        <option value="10">10 Guests</option>
                        <option value="11">11 Guests</option>
                        <option value="12">12 Guests</option>
                    </select>
                </div>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="bookingDate">Booking Date *</label>
                    <input type="date" id="bookingDate" name="bookingDate" required>
                </div>
                
                <div class="form-group">
                    <label for="bookingTime">Booking Time *</label>
                    <select id="bookingTime" name="bookingTime" required>
                        <option value="">Select Time</option>
                        <option value="12:00 PM">12:00 PM</option>
                        <option value="12:30 PM">12:30 PM</option>
                        <option value="01:00 PM">01:00 PM</option>
                        <option value="01:30 PM">01:30 PM</option>
                        <option value="02:00 PM">02:00 PM</option>
                        <option value="06:00 PM">06:00 PM</option>
                        <option value="06:30 PM">06:30 PM</option>
                        <option value="07:00 PM">07:00 PM</option>
                        <option value="07:30 PM">07:30 PM</option>
                        <option value="08:00 PM">08:00 PM</option>
                        <option value="08:30 PM">08:30 PM</option>
                        <option value="09:00 PM">09:00 PM</option>
                    </select>
                </div>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="tableNumber">Table Number *</label>
                    <select id="tableNumber" name="tableNumber" required>
                        <option value="">Select Table</option>
                        <option value="1">Table 1 (2 seats)</option>
                        <option value="2">Table 2 (2 seats)</option>
                        <option value="3">Table 3 (2 seats)</option>
                        <option value="4">Table 4 (4 seats)</option>
                        <option value="5">Table 5 (4 seats)</option>
                        <option value="6">Table 6 (4 seats)</option>
                        <option value="7">Table 7 (6 seats)</option>
                        <option value="8">Table 8 (6 seats)</option>
                        <option value="9">Table 9 (8 seats)</option>
                        <option value="10">Table 10 (8 seats)</option>
                    </select>
                </div>
                
                <div class="form-group">
                    <label for="specialRequests">Special Requests</label>
                    <textarea id="specialRequests" name="specialRequests" rows="3" 
                              placeholder="Dietary restrictions, allergies, special occasions..."></textarea>
                </div>
            </div>
            
            <div class="form-buttons">
                <button type="submit" class="btn-submit">Submit Reservation</button>
                <button type="reset" class="btn-reset">Clear Form</button>
            </div>
        </form>
    </div>
    
    <!-- Info Box -->
    <div class="info-box">
        <h3>Booking Information</h3>
        <ul>
            <li>Reservations are confirmed within 24 hours</li>
            <li>Please arrive 10 minutes before your reservation time</li>
            <li>Tables are held for 15 minutes past reservation time</li>
            <li>For groups larger than 12, please call us directly</li>
            <li>Cancellations must be made at least 2 hours in advance</li>
        </ul>
    </div>
</div>

<!-- Footer -->
<div class="footer">
    <p>&copy; <fmt:formatDate value="<%= new java.util.Date() %>" pattern="yyyy"/> The Culinary Canvas. All rights reserved.</p>
</div>

<script>
    // Set min date to today
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('bookingDate').setAttribute('min', today);
</script>

</body>
</html>