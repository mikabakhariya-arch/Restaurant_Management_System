<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>The Culinary Canvas | Menu</title>
    
    <link href="https://fonts.googleapis.com/css2?family=Epilogue:wght@400;700;800;900&family=Manrope:wght@400;500;600;700&display=swap" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/menu.css">
</head>
<body>
    <!-- Top App Bar -->
    <header class="top-app-bar">
        <div class="app-bar-content">
            <div class="flex items-center gap-4">
                <button class="menu-btn md:hidden">
                    <span class="material-symbols-outlined">menu</span>
                </button>
                <h1 class="brand-title">The Culinary Canvas</h1>
            </div>
            <div class="avatar">
                <img alt="Profile" src="https://images.unsplash.com/photo-1560250097-0b93528c311a?w=100&h=100&fit=crop">
            </div>
        </div>
    </header>
    
    <!-- Desktop Sidebar -->
    <aside class="desktop-sidebar">
        <div class="sidebar-logo">The Canvas</div>
        <div class="sidebar-profile">
            <div class="sidebar-avatar">
                <img alt="User" src="https://images.unsplash.com/photo-1560250097-0b93528c311a?w=100&h=100&fit=crop">
            </div>
            <div>
                <div class="sidebar-name">${sessionScope.userName}</div>
                <div class="sidebar-role">${sessionScope.userRole}</div>
            </div>
        </div>
        <nav class="sidebar-nav">
            <a href="#" class="sidebar-link sidebar-active">
                <span class="material-symbols-outlined">menu_book</span>
                <span>Menu</span>
            </a>
            <a href="#" class="sidebar-link">
                <span class="material-symbols-outlined">shopping_bag</span>
                <span>Orders</span>
            </a>
            <a href="#" class="sidebar-link">
                <span class="material-symbols-outlined">person</span>
                <span>Profile</span>
            </a>
            <a href="${pageContext.request.contextPath}/logout" class="sidebar-link" style="margin-top: auto; color: #ba1a1a;">
                <span class="material-symbols-outlined">logout</span>
                <span>Logout</span>
            </a>
        </nav>
    </aside>
    
    <!-- Main Content -->
    <main class="main-content animate-fade-in">
        <!-- Editorial Header -->
        <section class="editorial-header">
            <h2 class="editorial-title">Savor the <br/>Season's Finest</h2>
            <div class="editorial-row">
                <p class="editorial-text">
                    Explore our curated collection of artisanal dishes, crafted with organic ingredients.
                </p>
                <div class="search-section">
                    <div class="search-wrapper">
                        <span class="material-symbols-outlined search-icon">search</span>
                        <input class="search-input" placeholder="Search our menu..." type="text" id="searchInput">
                    </div>
                    <button class="filter-btn" id="filterBtn">
                        <span class="material-symbols-outlined">tune</span>
                        <span>Filters</span>
                    </button>
                </div>
            </div>
        </section>
        
        <!-- Category Navigation using JSTL -->
        <nav class="category-nav" id="categoryNav">
            <button class="category-btn category-active" data-category="all">All</button>
            <button class="category-btn category-inactive" data-category="appetizers">Appetizers</button>
            <button class="category-btn category-inactive" data-category="main">Main Course</button>
            <button class="category-btn category-inactive" data-category="desserts">Desserts</button>
            <button class="category-btn category-inactive" data-category="drinks">Drinks</button>
        </nav>
        
        <!-- Menu Items Grid with JSTL -->
        <div class="bento-grid" id="menuGrid">
            
            <c:choose>
                <c:when test="${empty menuItems}">
                    <div class="no-items">
                        <p>No menu items available.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${menuItems}" var="item">
                        
                        <!-- Featured Items -->
                        <c:if test="${item.type == 'featured'}">
                            <div class="featured-card" data-category="${item.category}" data-title="${fn:toLowerCase(item.name)}">
                                <div class="featured-image">
                                    <img src="${item.imageUrl}" alt="${item.name}">
                                </div>
                                <div class="featured-content">
                                    <div>
                                        <div class="featured-badge">
                                            <c:if test="${not empty item.badgeText}">
                                                <span class="chef-badge">${item.badgeText}</span>
                                            </c:if>
                                            <span class="price">$<fmt:formatNumber value="${item.price}" pattern="#.00"/></span>
                                        </div>
                                        <h3 class="featured-title">${item.name}</h3>
                                        <p class="featured-desc">${item.description}</p>
                                    </div>
                                    <button class="add-btn" onclick="addToCart('${item.name}', ${item.price})">
                                        <span class="material-symbols-outlined">add_shopping_cart</span>
                                        <span>Add to Order</span>
                                    </button>
                                </div>
                            </div>
                        </c:if>
                        
                        <!-- Side/Standard Items -->
                        <c:if test="${item.type == 'standard'}">
                            <div class="standard-card" data-category="${item.category}" data-title="${fn:toLowerCase(item.name)}">
                                <div class="standard-image">
                                    <img src="${item.imageUrl}" alt="${item.name}">
                                </div>
                                <div class="standard-content">
                                    <div class="standard-header">
                                        <h3 class="standard-title">${item.name}</h3>
                                        <span class="standard-price">$<fmt:formatNumber value="${item.price}" pattern="#.00"/></span>
                                    </div>
                                    <p class="standard-desc">${item.description}</p>
                                    <button class="standard-add-btn" onclick="addToCart('${item.name}', ${item.price})">
                                        Add to Order
                                    </button>
                                </div>
                            </div>
                        </c:if>
                        
                    </c:forEach>
                </c:otherwise>
            </c:choose>
            
        </div>
    </main>
    
    <!-- Bottom Navigation -->
    <nav class="bottom-nav">
        <a href="#" class="nav-item">
            <span class="material-symbols-outlined">home</span>
            <span class="nav-label">Home</span>
        </a>
        <a href="#" class="nav-item nav-active">
            <span class="material-symbols-outlined">restaurant_menu</span>
            <span class="nav-label">Menu</span>
        </a>
        <a href="#" class="nav-item">
            <span class="material-symbols-outlined">person</span>
            <span class="nav-label">Profile</span>
        </a>
    </nav>
    
    <!-- FAB Button -->
    <button class="fab" id="cartFab" onclick="viewCart()">
        <span class="material-symbols-outlined">shopping_basket</span>
        <div class="fab-badge" id="cartCount">0</div>
    </button>
    
    <script>
        let cart = [];
        
        function addToCart(itemName, price) {
            cart.push({ name: itemName, price: price });
            document.getElementById('cartCount').innerText = cart.length;
            showNotification(itemName + " added to cart!");
        }
        
        function showNotification(message) {
            const notification = document.createElement('div');
            notification.style.position = 'fixed';
            notification.style.bottom = '7rem';
            notification.style.right = '1.5rem';
            notification.style.backgroundColor = '#154212';
            notification.style.color = 'white';
            notification.style.padding = '0.75rem 1.5rem';
            notification.style.borderRadius = '0.75rem';
            notification.style.zIndex = '100';
            notification.innerText = message;
            document.body.appendChild(notification);
            setTimeout(() => notification.remove(), 2000);
        }
        
        function viewCart() {
            if (cart.length === 0) {
                showNotification("Your cart is empty!");
                return;
            }
            let total = cart.reduce((sum, item) => sum + item.price, 0);
            alert("Cart Items: " + cart.length + "\nTotal: $" + total.toFixed(2));
        }
        
        // Category filter
        const categoryBtns = document.querySelectorAll('.category-btn');
        const menuItems = document.querySelectorAll('.featured-card, .standard-card');
        
        categoryBtns.forEach(btn => {
            btn.addEventListener('click', () => {
                const category = btn.getAttribute('data-category');
                categoryBtns.forEach(b => {
                    b.classList.remove('category-active');
                    b.classList.add('category-inactive');
                });
                btn.classList.add('category-active');
                btn.classList.remove('category-inactive');
                
                menuItems.forEach(item => {
                    if (category === 'all' || item.getAttribute('data-category') === category) {
                        item.style.display = 'block';
                    } else {
                        item.style.display = 'none';
                    }
                });
            });
        });
        
        // Search functionality
        const searchInput = document.getElementById('searchInput');
        searchInput.addEventListener('input', () => {
            const searchTerm = searchInput.value.toLowerCase();
            menuItems.forEach(item => {
                const title = item.getAttribute('data-title') || '';
                if (title.includes(searchTerm) || searchTerm === '') {
                    item.style.display = 'block';
                } else {
                    item.style.display = 'none';
                }
            });
        });
    </script>
</body>
</html>