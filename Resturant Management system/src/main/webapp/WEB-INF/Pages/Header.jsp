<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!-- Header Component -->
<header class="top-app-bar">
    <div class="app-bar-content">
        <div class="logo-section">
            <h1 class="brand-title">The Culinary Canvas</h1>
        </div>
        
        <div class="user-section">
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <span class="user-name">${sessionScope.userName}</span>
                    <div class="avatar">
                        <img alt="Profile" src="https://images.unsplash.com/photo-1560250097-0b93528c311a?w=100&h=100&fit=crop">
                    </div>
                    <a href="${pageContext.request.contextPath}/logout" class="logout-btn">Logout</a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/login" class="login-btn">Login</a>
                    <a href="${pageContext.request.contextPath}/register" class="register-btn">Register</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>