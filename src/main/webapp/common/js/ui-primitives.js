(function (window, document) {
  "use strict";

  var ComponentRegistry = {
    routes: {
      country: "/country",
      city: "/city",
      shop: "/shop",
      warehouse: "/warehouse",
    },
    breadcrumbs: {
      "cityManagement.jsp": [
        { label: "Countries", routeKey: "country" },
        { label: "Cities" },
      ],
      "countryManagement.jsp": [{ label: "Countries" }],
      "addCity.jsp": [
        { label: "Countries", routeKey: "country" },
        { label: "Cities", routeKey: "city" },
        { label: "Add City" },
      ],
      "editCity.jsp": [
        { label: "Countries", routeKey: "country" },
        { label: "Cities", routeKey: "city" },
        { label: "Edit City" },
      ],
      "addCountry.jsp": [
        { label: "Countries", routeKey: "country" },
        { label: "Add Country" },
      ],
      "editCountry.jsp": [
        { label: "Countries", routeKey: "country" },
        { label: "Edit Country" },
      ],
      "adminFruit.jsp": [{ label: "Fruit Management" }],
      "shopManagement.jsp": [{ label: "Shop Management" }],
      "addShop.jsp": [
        { label: "Shops", routeKey: "shop" },
        { label: "Add Shop" },
      ],
      "editShop.jsp": [
        { label: "Shops", routeKey: "shop" },
        { label: "Edit Shop" },
      ],
      "warehouseManagement.jsp": [{ label: "Warehouse Management" }],
      "addWarehouse.jsp": [
        { label: "Warehouses", routeKey: "warehouse" },
        { label: "Add Warehouse" },
      ],
      "editWarehouse.jsp": [
        { label: "Warehouses", routeKey: "warehouse" },
        { label: "Edit Warehouse" },
      ],
    },
    components: {
      alert: "alert",
      statCard: "statCard",
      breadcrumb: "breadcrumb",
    },
  };

  function escapeHtml(value) {
    if (value === null || value === undefined) {
      return "";
    }

    return String(value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/\"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function setSafeText(element, value) {
    if (!element) {
      return;
    }

    element.textContent = value === null || value === undefined ? "" : String(value);
  }

  function resolveRoute(routeKey, contextPath) {
    if (!routeKey || !ComponentRegistry.routes[routeKey]) {
      return null;
    }
    return (contextPath || "") + ComponentRegistry.routes[routeKey];
  }

  function initSafeTextPlaceholders() {
    var nodes = document.querySelectorAll("[data-safe-text]");
    nodes.forEach(function (node) {
      setSafeText(node, node.getAttribute("data-safe-text"));
    });
  }

  function initDateText(elementId, locale) {
    var dateElement = document.getElementById(elementId);
    if (!dateElement) {
      return;
    }

    var now = new Date();
    var options = {
      weekday: "long",
      year: "numeric",
      month: "long",
      day: "numeric",
    };

    setSafeText(dateElement, now.toLocaleDateString(locale || "en-US", options));
  }

  function renderBreadcrumbs() {
    var container = document.querySelector("[data-ui-breadcrumb]");
    if (!container) {
      return;
    }

    var pageName = container.getAttribute("data-page-name") || "";
    if (pageName.indexOf("/") !== -1) {
      var parts = pageName.split("/");
      pageName = parts[parts.length - 1];
    }
    var contextPath = container.getAttribute("data-context-path") || "";
    var crumbs = ComponentRegistry.breadcrumbs[pageName];

    if (!crumbs || !crumbs.length) {
      container.innerHTML = "";
      return;
    }

    var html = [];
    crumbs.forEach(function (crumb, index) {
      if (index > 0) {
        html.push('<span class="text-gray-300 mx-2">/</span>');
      }

      if (crumb.routeKey) {
        var route = resolveRoute(crumb.routeKey, contextPath);
        if (route) {
          html.push(
            '<a href="' +
              escapeHtml(route) +
              '" class="text-gray-300 hover:text-white">' +
              escapeHtml(crumb.label) +
              "</a>"
          );
          return;
        }
      }

      html.push('<span class="text-white">' + escapeHtml(crumb.label) + "</span>");
    });

    container.innerHTML = html.join("");
  }

  function toggleHidden(target) {
    if (!target) {
      return;
    }
    target.classList.toggle("hidden");
  }

  function hideElement(target) {
    if (!target) {
      return;
    }
    target.classList.add("hidden");
  }

  function initNavDropdowns() {
    var userBtn = document.querySelector("[data-ui-user-dropdown-btn]");
    var userMenu = document.querySelector("[data-ui-user-dropdown-menu]");
    var notificationBtn = document.querySelector("[data-ui-notifications-btn]");
    var notificationMenu = document.querySelector("[data-ui-notifications-menu]");

    if (userBtn && userMenu) {
      userBtn.addEventListener("click", function (event) {
        event.preventDefault();
        toggleHidden(userMenu);
        hideElement(notificationMenu);
      });
    }

    if (notificationBtn && notificationMenu) {
      notificationBtn.addEventListener("click", function (event) {
        event.preventDefault();
        toggleHidden(notificationMenu);
        hideElement(userMenu);
      });
    }

    document.addEventListener("click", function (event) {
      if (userBtn && userMenu) {
        var inUser = event.target.closest("[data-ui-dropdown-container]");
        if (!inUser && event.target !== userBtn) {
          hideElement(userMenu);
        }
      }

      if (notificationBtn && notificationMenu) {
        var inNotifications = event.target.closest("[data-ui-notifications-menu]");
        if (!inNotifications && event.target !== notificationBtn) {
          hideElement(notificationMenu);
        }
      }
    });
  }

  function initMobileNav() {
    var sidebar = document.querySelector("[data-ui-mobile-sidebar]");
    var overlay = document.querySelector("[data-ui-mobile-overlay]");
    var openBtn = document.querySelector("[data-ui-mobile-open]");
    var closeBtn = document.querySelector("[data-ui-mobile-close]");

    if (!sidebar || !overlay) {
      return;
    }

    function openSidebar() {
      sidebar.classList.remove("-translate-x-full");
      sidebar.classList.add("translate-x-0");
      overlay.classList.remove("hidden");
    }

    function closeSidebar() {
      sidebar.classList.remove("translate-x-0");
      sidebar.classList.add("-translate-x-full");
      overlay.classList.add("hidden");
    }

    if (openBtn) {
      openBtn.addEventListener("click", function () {
        if (sidebar.classList.contains("-translate-x-full")) {
          openSidebar();
        } else {
          closeSidebar();
        }
      });
    }

    if (closeBtn) {
      closeBtn.addEventListener("click", closeSidebar);
    }

    overlay.addEventListener("click", closeSidebar);
  }

  function renderAlert(container, options) {
    if (!container || !options) {
      return;
    }

    var tone = options.tone || "info";
    var toneClass = {
      info: "bg-blue-50 border-blue-300 text-blue-800",
      success: "bg-green-50 border-green-300 text-green-800",
      warning: "bg-yellow-50 border-yellow-300 text-yellow-800",
      danger: "bg-red-50 border-red-300 text-red-800",
    }[tone] || "bg-blue-50 border-blue-300 text-blue-800";

    var title = escapeHtml(options.title || "Notice");
    var message = escapeHtml(options.message || "");

    container.innerHTML =
      '<div class="border rounded-lg px-4 py-3 text-sm ' +
      toneClass +
      '">' +
      '<p class="font-semibold">' +
      title +
      "</p>" +
      '<p class="mt-1">' +
      message +
      "</p>" +
      "</div>";
  }

  function renderStatCard(container, options) {
    if (!container || !options) {
      return;
    }

    var label = escapeHtml(options.label || "Metric");
    var value = escapeHtml(options.value || "-");
    var accent = escapeHtml(options.accent || "text-indigo-700");

    container.innerHTML =
      '<div class="rounded-lg border border-gray-200 bg-white px-4 py-3 shadow-sm">' +
      '<p class="text-xs uppercase tracking-wide text-gray-500">' +
      label +
      "</p>" +
      '<p class="mt-1 text-2xl font-bold ' +
      accent +
      '">' +
      value +
      "</p>" +
      "</div>";
  }

  function initRegisteredComponents() {
    var alertNodes = document.querySelectorAll('[data-ui-component=\"alert\"]');
    alertNodes.forEach(function (node) {
      renderAlert(node, {
        tone: node.getAttribute("data-ui-tone") || "info",
        title: node.getAttribute("data-ui-title") || "Notice",
        message: node.getAttribute("data-ui-message") || "",
      });
    });

    var statNodes = document.querySelectorAll('[data-ui-component=\"stat-card\"]');
    statNodes.forEach(function (node) {
      renderStatCard(node, {
        label: node.getAttribute("data-ui-label") || "Metric",
        value: node.getAttribute("data-ui-value") || "-",
        accent: node.getAttribute("data-ui-accent") || "text-indigo-700",
      });
    });
  }

  function initAuto() {
    initSafeTextPlaceholders();
    initDateText("currentDate", "en-US");
    renderBreadcrumbs();
    initNavDropdowns();
    initMobileNav();
    initRegisteredComponents();
  }

  window.FreshChainUI = {
    componentRegistry: ComponentRegistry,
    escapeHtml: escapeHtml,
    setSafeText: setSafeText,
    resolveRoute: resolveRoute,
    initSafeTextPlaceholders: initSafeTextPlaceholders,
    initDateText: initDateText,
    renderBreadcrumbs: renderBreadcrumbs,
    initNavDropdowns: initNavDropdowns,
    initMobileNav: initMobileNav,
    renderAlert: renderAlert,
    renderStatCard: renderStatCard,
    initRegisteredComponents: initRegisteredComponents,
    initAuto: initAuto,
  };

  document.addEventListener("DOMContentLoaded", initAuto);
})(window, document);
