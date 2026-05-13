<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<ul class="flex space-x-4">
    <li>
        <a
                href="${pageContext.request.contextPath}/store/StoreStaffMain.jsp"
                class="hover:text-blue-200 transition-colors duration-200"
        >
            <i class="fas fa-store mr-1"></i>Dashboard
        </a>
    </li>
    <li>
        <a href="${pageContext.request.contextPath}/stock" class="hover:text-blue-200 transition-colors duration-200">
            <i class="fas fa-boxes mr-1"></i>Stock Levels
        </a>
    </li>
    <li>
        <a
                href="${pageContext.request.contextPath}/requests/createReservation.jsp"
                class="hover:text-blue-200 transition-colors duration-200"
        >
            <i class="fas fa-calendar-check mr-1"></i>Create Reservation
        </a>
    </li>
    <li>
        <a
                href="${pageContext.request.contextPath}/reserve"
                class="hover:text-blue-200 transition-colors duration-200"
        >
            <i class="fas fa-list-alt mr-1"></i>View Reservations
        </a>
    </li>
    <li>
        <a
                href="${pageContext.request.contextPath}/viewOtherShopStocks"
                class="hover:text-blue-200 transition-colors duration-200"
        >
            <i class="fas fa-store-alt mr-1"></i>Other Shop Stocks
        </a>
    </li>
    <li>
        <a
                href="${pageContext.request.contextPath}/viewAllBorrowRequests"
                class="hover:text-blue-200 transition-colors duration-200"
        >
            <i class="fas fa-exchange-alt mr-1"></i>Borrow Requests
        </a>
    </li>
</ul>
