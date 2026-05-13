(function () {
  function initSearchHooks() {
    var stockSearch = document.getElementById('stockSearch');
    var stockTable = document.getElementById('stockTable');
    if (stockSearch && stockTable) {
      stockSearch.addEventListener('keyup', function () {
        var query = stockSearch.value.toLowerCase();
        var rows = stockTable.getElementsByTagName('tr');
        for (var i = 1; i < rows.length; i++) {
          var row = rows[i];
          row.style.display = row.textContent.toLowerCase().indexOf(query) > -1 ? '' : 'none';
        }
      });
    }

    var shopSearch = document.getElementById('shopSearch');
    var shopSections = document.querySelectorAll('.shop-section');
    if (shopSearch && shopSections.length > 0) {
      shopSearch.addEventListener('keyup', function () {
        var query = shopSearch.value.toLowerCase();
        shopSections.forEach(function (shop) {
          var shopId = (shop.getAttribute('data-shop-id') || '').toLowerCase();
          var rows = shop.querySelectorAll('tbody tr');
          var shopVisible = false;

          rows.forEach(function (row) {
            var matched = row.textContent.toLowerCase().indexOf(query) > -1 || shopId.indexOf(query) > -1;
            row.style.display = matched ? '' : 'none';
            if (matched) {
              shopVisible = true;
            }
          });

          shop.style.display = shopVisible ? '' : 'none';
        });
      });
    }
  }

  function initDeleteHooks() {
    document.querySelectorAll('[data-delete-url]').forEach(function (link) {
      link.addEventListener('click', function (event) {
        event.preventDefault();
        var label = link.getAttribute('data-delete-label') || 'this item';
        if (window.confirm('Are you sure you want to delete ' + label + '?')) {
          window.location.href = link.getAttribute('data-delete-url');
        }
      });
    });

    document.querySelectorAll('form[data-confirm-delete]').forEach(function (form) {
      form.addEventListener('submit', function (event) {
        var message = form.getAttribute('data-confirm-delete') || 'Are you sure?';
        if (!window.confirm(message)) {
          event.preventDefault();
        }
      });
    });
  }

  function initFocusHooks() {
    document.querySelectorAll('[data-focus-target]').forEach(function (link) {
      link.addEventListener('click', function (event) {
        event.preventDefault();
        var id = link.getAttribute('data-focus-target');
        var target = document.getElementById(id);
        if (target) {
          target.focus();
        }
      });
    });
  }

  document.addEventListener('DOMContentLoaded', function () {
    initSearchHooks();
    initDeleteHooks();
    initFocusHooks();
  });
})();
