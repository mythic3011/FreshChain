<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<head>
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
  <link
    rel="stylesheet"
    href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css"
  />
  <script src="https://ajax.googleapis.com/ajax/libs/jquery/3.6.0/jquery.min.js"></script>
  <script>
    $(document).ready(function () {
      $("#userDropdownBtn").click(function (e) {
        e.preventDefault();
        $("#userDropdownMenu").toggleClass("hidden");
        $("#notificationsDropdown").addClass("hidden");
      });

      $("#notificationsBtn").click(function (e) {
        e.preventDefault();
        $("#notificationsDropdown").toggleClass("hidden");
        $("#userDropdownMenu").addClass("hidden");
      });

      $("#mobileSidebarToggle").click(function () {
        $(".mobile-sidebar").toggleClass("translate-x-0 -translate-x-full");
        $(".mobile-sidebar-overlay").toggleClass("hidden");
      });

      $(".mobile-sidebar-overlay").click(function () {
        $(".mobile-sidebar")
          .removeClass("translate-x-0")
          .addClass("-translate-x-full");
        $(this).addClass("hidden");
      });

      $(document).click(function (e) {
        if (
          !$(e.target).closest(".dropdown-container").length &&
          !$(e.target).is("#userDropdownBtn")
        ) {
          $("#userDropdownMenu").addClass("hidden");
        }
        if (
          !$(e.target).closest("#notificationsDropdown").length &&
          !$(e.target).is("#notificationsBtn")
        ) {
          $("#notificationsDropdown").addClass("hidden");
        }
      });

      function displayDate() {
        const now = new Date();
        const options = {
          weekday: "long",
          year: "numeric",
          month: "long",
          day: "numeric",
        };
        $("#currentDate").text(now.toLocaleDateString("en-US", options));
      }
      displayDate();
    });
  </script>
  <style>
    body {
      display: flex;
      flex-direction: column;
      min-height: 100vh;
    }

    main {
      flex: 1;
    }

    .page-transition {
      animation: fadeIn 0.3s ease-in-out;
    }

    @keyframes fadeIn {
      from {
        opacity: 0;
      }
      to {
        opacity: 1;
      }
    }

    .mobile-sidebar {
      transition: transform 0.3s ease-out;
    }

    .dropdown-animation {
      transform-origin: top right;
      animation: dropdownFade 0.2s ease-out forwards;
    }

    @keyframes dropdownFade {
      from {
        opacity: 0;
        transform: scale(0.95);
      }
      to {
        opacity: 1;
        transform: scale(1);
      }
    }
  </style>
</head>

<% String headerUri = request.getRequestURI(); String headerPageName =
headerUri.substring(headerUri.lastIndexOf("/") + 1); if
(!headerPageName.equals("login.jsp")) { %> <%@ include file="navbar.jsp" %> <% }
%>
