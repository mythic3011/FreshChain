(function () {
  function onReady(cb) {
    if (document.readyState === "loading") {
      document.addEventListener("DOMContentLoaded", cb);
    } else {
      cb();
    }
  }

  function filterTable(tableId, searchValue, statusValue) {
    var table = document.getElementById(tableId);
    if (!table) {
      return;
    }

    var rows = table.querySelectorAll("tbody tr");
    rows.forEach(function (row) {
      if (row.querySelector(".empty-state")) {
        return;
      }

      var rowText = row.textContent.toLowerCase();
      var badge = row.querySelector(".status-badge");
      var statusText = badge ? badge.textContent.toLowerCase() : "";
      var matchesSearch = searchValue === "" || rowText.includes(searchValue);
      var matchesStatus = statusValue === "all" || statusText === statusValue;

      row.style.display = matchesSearch && matchesStatus ? "" : "none";
    });
  }

  onReady(function () {
    var tabSent = document.getElementById("tab-sent");
    var tabReceived = document.getElementById("tab-received");
    var sentContent = document.getElementById("sent-requests-content");
    var receivedContent = document.getElementById("received-requests-content");
    var searchInput = document.getElementById("requestSearch");
    var statusFilter = document.getElementById("statusFilter");
    var resetFilter = document.getElementById("resetFilter");

    if (!tabSent || !tabReceived || !sentContent || !receivedContent || !searchInput || !statusFilter || !resetFilter) {
      return;
    }

    tabSent.addEventListener("click", function () {
      tabSent.classList.add("active");
      tabReceived.classList.remove("active");
      sentContent.classList.remove("hidden");
      receivedContent.classList.add("hidden");
    });

    tabReceived.addEventListener("click", function () {
      tabReceived.classList.add("active");
      tabSent.classList.remove("active");
      receivedContent.classList.remove("hidden");
      sentContent.classList.add("hidden");
    });

    function runFilters() {
      var searchValue = searchInput.value.toLowerCase();
      var statusValue = statusFilter.value.toLowerCase();
      filterTable("sentRequestsTable", searchValue, statusValue);
      filterTable("receivedRequestsTable", searchValue, statusValue);
    }

    searchInput.addEventListener("keyup", runFilters);
    statusFilter.addEventListener("change", runFilters);
    resetFilter.addEventListener("click", function () {
      searchInput.value = "";
      statusFilter.value = "all";
      runFilters();
    });
  });
})();
