<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!-- Footer Component -->
<footer class="main-footer">
    <div class="footer-content">
        <div class="footer-section">
            <h3>The Culinary Canvas</h3>
            <p>Where artistry meets the dining table.</p>
        </div>
        
        <div class="footer-section">
            <h4>Quick Links</h4>
            <ul>
                <li><a href="${pageContext.request.contextPath}/menu">Menu</a></li>
                <li><a href="${pageContext.request.contextPath}/about">About Us</a></li>
                <li><a href="${pageContext.request.contextPath}/contact">Contact</a></li>
            </ul>
        </div>
        
        <div class="footer-section">
            <h4>Contact</h4>
            <p>Email: info@culinarycanvas.com</p>
            <p>Phone: (01) 123-4567</p>
        </div>
        
        <div class="footer-bottom">
            <p>&copy; <fmt:formatDate value="<%= new java.util.Date() %>" pattern="yyyy"/> The Culinary Canvas. All rights reserved.</p>
        </div>
    </div>
</footer>