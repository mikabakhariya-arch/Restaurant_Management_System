<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - The Culinary Canvas</title>
</head>
<body>

<!-- Header -->
<div class="header">
    <h1>Admin Dashboard</h1>
    <div class="user-info">
        <span>Welcome, ${sessionScope.userName}</span>
        <a href="${pageContext.request.contextPath}/logout">Logout</a>
    </div>
</div>

<!-- Navigation Links -->
<div class="nav-links">
    <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
    <a href="${pageContext.request.contextPath}/admin/users">Users</a>
    <a href="${pageContext.request.contextPath}/admin/menu">Menu Items</a>
    <a href="${pageContext.request.contextPath}/admin/orders">Orders</a>
</div>

<hr/>

<!-- Success/Error Messages -->
<c:if test="${not empty param.msg}">
    <div class="success-message">
        <c:choose>
            <c:when test="${param.msg == 'added'}">✓ Item added successfully!</c:when>
            <c:when test="${param.msg == 'deleted'}">✓ Item deleted successfully!</c:when>
            <c:when test="${param.msg == 'updated'}">✓ Item updated successfully!</c:when>
        </c:choose>
    </div>
</c:if>

<c:if test="${not empty errorMsg}">
    <div class="error-message">${errorMsg}</div>
</c:if>

<!-- Statistics Cards -->
<table border="1" cellpadding="10" cellspacing="0" width="100%">
    <tr align="center">
        <td>
            <h3>Total Users</h3>
            <h2>${totalUsers}</h2>
        </td>
        <td>
            <h3>Menu Items</h3>
            <h2>${totalMenuItems}</h2>
        </td>
        <td>
            <h3>Total Orders</h3>
            <h2>${totalOrders}</h2>
        </td>
        <td>
            <h3>Pending Orders</h3>
            <h2>${pendingOrders}</h2>
        </td>
        <td>
            <h3>Total Revenue</h3>
            <h2>$<fmt:formatNumber value="${totalRevenue}" pattern="#,##0.00"/></h2>
        </td>
    </tr>
</table>

<br/><br/>

<!-- Recent Users Section -->
<h2>Recent Users</h2>
<table border="1" cellpadding="8" cellspacing="0" width="100%">
    <thead>
        <tr bgcolor="#f0f0f0">
            <th>ID</th>
            <th>Full Name</th>
            <th>Email</th>
            <th>Role</th>
            <th>Registered Date</th>
        </tr>
    </thead>
    <tbody>
        <c:choose>
            <c:when test="${empty recentUsers}">
                <tr>
                    <td colspan="5" align="center">No users found</td>
                </tr>
            </c:when>
            <c:otherwise>
                <c:forEach items="${recentUsers}" var="user">
                    <tr>
                        <td>${user.userId}</td>
                        <td>${user.fullName}</td>
                        <td>${user.email}</td>
                        <td>
                            <c:choose>
                                <c:when test="${user.role == 'admin'}">
                                    <strong style="color: green;">Admin</strong>
                                </c:when>
                                <c:otherwise>
                                    Customer
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td><fmt:formatDate value="${user.createdAt}" pattern="MMM dd, yyyy"/></td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </tbody>
</table>

<br/><br/>

<!-- Recent Menu Items Section -->
<h2>Recent Menu Items 
    <a href="${pageContext.request.contextPath}/admin/add-menu-item">[+ Add New]</a>
</h2>
<table border="1" cellpadding="8" cellspacing="0" width="100%">
    <thead>
        <tr bgcolor="#f0f0f0">
            <th>ID</th>
            <th>Name</th>
            <th>Price</th>
            <th>Category</th>
            <th>Type</th>
            <th>Status</th>
            <th>Actions</th>
        </tr>
    </thead>
    <tbody>
        <c:choose>
            <c:when test="${empty recentMenuItems}">
                <tr>
                    <td colspan="7" align="center">No menu items found</td>
                </tr>
            </c:when>
            <c:otherwise>
                <c:forEach items="${recentMenuItems}" var="item">
                    <tr>
                        <td>${item.id}</td>
                        <td>${item.name}</td>
                        <td><fmt:formatNumber value="${item.price}" type="currency" currencySymbol="$"/></td>
                        <td>${item.category}</td>
                        <td>
                            <c:choose>
                                <c:when test="${item.type == 'featured'}">
                                    <strong style="color: orange;">Featured</strong>
                                </c:when>
                                <c:otherwise>
                                    Standard
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${item.isAvailable}">
                                    <span style="color: green;">Available</span>
                                </c:when>
                                <c:otherwise>
                                    <span style="color: red;">Unavailable</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/admin/edit-menu-item?id=${item.id}">Edit</a> |
                            <a href="${pageContext.request.contextPath}/admin/delete-menu-item?id=${item.id}" 
                               onclick="return confirm('Are you sure you want to delete this item?')">Delete</a>
                        </td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </tbody>
</table>

<br/><br/>

<!-- Recent Orders Section -->
<h2>Recent Orders</h2>
<table border="1" cellpadding="8" cellspacing="0" width="100%">
    <thead>
        <tr bgcolor="#f0f0f0">
            <th>Order ID</th>
            <th>Customer Name</th>
            <th>Order Date</th>
            <th>Total Amount</th>
            <th>Status</th>
        </tr>
    </thead>
    <tbody>
        <c:choose>
            <c:when test="${empty recentOrders}">
                <tr>
                    <td colspan="5" align="center">No orders found</td>
                </tr>
            </c:when>
            <c:otherwise>
                <c:forEach items="${recentOrders}" var="order">
                    <tr>
                        <td>#${order.orderId}</td>
                        <td>${order.customerName}</td>
                        <td><fmt:formatDate value="${order.orderDate}" pattern="MMM dd, yyyy HH:mm"/></td>
                        <td><fmt:formatNumber value="${order.totalAmount}" type="currency" currencySymbol="$"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${order.status == 'pending'}">
                                    <span style="color: orange;">Pending</span>
                                </c:when>
                                <c:when test="${order.status == 'confirmed'}">
                                    <span style="color: blue;">Confirmed</span>
                                </c:when>
                                <c:when test="${order.status == 'preparing'}">
                                    <span style="color: purple;">Preparing</span>
                                </c:when>
                                <c:when test="${order.status == 'ready'}">
                                    <span style="color: teal;">Ready</span>
                                </c:when>
                                <c:when test="${order.status == 'completed'}">
                                    <span style="color: green;">Completed</span>
                                </c:when>
                                <c:when test="${order.status == 'cancelled'}">
                                    <span style="color: red;">Cancelled</span>
                                </c:when>
                                <c:otherwise>
                                    ${order.status}
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </tbody>
</table>

<br/><br/>

<!-- Footer -->
<hr/>
<p align="center">&copy; <fmt:formatDate value="<%= new java.util.Date() %>" pattern="yyyy"/> The Culinary Canvas. All rights reserved.</p>

</body>
</html>