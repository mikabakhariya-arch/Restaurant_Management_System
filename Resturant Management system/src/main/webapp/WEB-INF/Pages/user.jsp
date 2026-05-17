<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>User Management - Admin Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin-users.css">
</head>
<body>

<!-- Header -->
<div class="header">
    <h1>User Management</h1>
    <div class="user-info">
        <span>Welcome, ${sessionScope.userName}</span>
        <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </div>
</div>

<!-- Navigation -->
<div class="nav-links">
    <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
    <a href="${pageContext.request.contextPath}/admin/users" class="active">Users</a>
    <a href="${pageContext.request.contextPath}/admin/menu">Menu Items</a>
    <a href="${pageContext.request.contextPath}/admin/orders">Orders</a>
</div>

<!-- Main Content -->
<div class="main-container">
    <div class="page-title">
        <h2>Manage Users</h2>
    </div>
    
    <!-- Success/Error Messages -->
    <c:if test="${not empty param.msg}">
        <div class="alert alert-success">
            <c:choose>
                <c:when test="${param.msg == 'updated'}">✓ User updated successfully!</c:when>
                <c:when test="${param.msg == 'deleted'}">✓ User deleted successfully!</c:when>
                <c:when test="${param.msg == 'toggled'}">✓ User lock status changed!</c:when>
            </c:choose>
        </div>
    </c:if>
    
    <!-- Statistics Cards -->
    <div class="stats-grid">
        <div class="stat-card">
            <div class="stat-title">Total Users</div>
            <div class="stat-value">${totalUsers}</div>
        </div>
        <div class="stat-card">
            <div class="stat-title">Admins</div>
            <div class="stat-value">${adminCount}</div>
        </div>
        <div class="stat-card">
            <div class="stat-title">Customers</div>
            <div class="stat-value">${customerCount}</div>
        </div>
        <div class="stat-card">
            <div class="stat-title">Locked Accounts</div>
            <div class="stat-value">${lockedCount}</div>
        </div>
    </div>
    
    <!-- Users Table -->
    <div class="section">
        <div class="section-title">
            All Users
        </div>
        
        <table class="data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Full Name</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Status</th>
                    <th>Registered Date</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty users}">
                        <tr>
                            <td colspan="7" class="empty-state">No users found</td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach items="${users}" var="user">
                            <tr>
                                <td>${user.userId}</td>
                                <td>${user.fullName}</td>
                                <td>${user.email}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${user.role == 'admin'}">
                                            <span class="badge badge-admin">Admin</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-customer">Customer</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${user.accountLocked}">
                                            <span class="badge badge-locked">Locked</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-active">Active</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td><fmt:formatDate value="${user.createdAt}" pattern="MMM dd, yyyy"/></td>
                                <td class="action-buttons">
                                    <a href="${pageContext.request.contextPath}/admin/users?action=edit&id=${user.userId}" class="btn-edit">Edit</a>
                                    <c:if test="${user.userId != sessionScope.userId}">
                                        <a href="${pageContext.request.contextPath}/admin/users?action=delete&id=${user.userId}" 
                                           class="btn-delete" 
                                           onclick="return confirm('Are you sure you want to delete this user?')">Delete</a>
                                    </c:if>
                                    <c:choose>
                                        <c:when test="${user.accountLocked}">
                                            <a href="${pageContext.request.contextPath}/admin/users?action=toggleLock&id=${user.userId}&type=unlock" 
                                               class="btn-unlock">Unlock</a>
                                        </c:when>
                                        <c:otherwise>
                                            <c:if test="${user.userId != sessionScope.userId}">
                                                <a href="${pageContext.request.contextPath}/admin/users?action=toggleLock&id=${user.userId}&type=lock" 
                                                   class="btn-lock">Lock</a>
                                            </c:if>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<!-- Footer -->
<div class="footer">
    <p>&copy; <fmt:formatDate value="<%= new java.util.Date() %>" pattern="yyyy"/> The Culinary Canvas. All rights reserved.</p>
</div>

</body>
</html>