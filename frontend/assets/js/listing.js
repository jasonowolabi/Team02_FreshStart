/*
 * Reusable "search + filter + paginate" list, used by the FAQs, Campus Map,
 * Academics and Student Services pages. All of those backend endpoints take
 * ?query=...&page=... plus one optional filter and return a Spring Page.
 *
 * FreshStart.createListing({
 *   endpoint: '/faqs',
 *   filterParam: 'categoryId',                    // optional
 *   loadFilters: () => Promise<[{value, label}]>, // optional, builds the chips
 *   renderItems: (items) => htmlString,
 *   emptyMessage: 'No FAQs match your search.'
 * });
 *
 * Expected markup on the page:
 *   [data-search] input, [data-filters] div, [data-status] div,
 *   [data-results] div, [data-pagination] div
 */
(function () {
  'use strict';

  var api = window.FreshStart.api;
  var util = window.FreshStart.util;

  window.FreshStart.createListing = function (options) {
    var input = document.querySelector('[data-search]');
    var filtersBox = document.querySelector('[data-filters]');
    var status = document.querySelector('[data-status]');
    var results = document.querySelector('[data-results]');
    var pagination = document.querySelector('[data-pagination]');

    var params = new URLSearchParams(location.search);
    var state = {
      query: params.get('q') || '',
      filter: params.get('filter') || '',
      page: 0
    };
    var requestId = 0;

    if (input) input.value = state.query;

    function setStatus(message, isError) {
      if (!message) { status.hidden = true; return; }
      status.hidden = false;
      status.className = isError ? 'fs-alert fs-alert--error' : 'fs-loading';
      status.textContent = message;
    }

    // Keep the address bar in sync so a search can be bookmarked or shared.
    function updateUrl() {
      var next = new URLSearchParams();
      if (state.query) next.set('q', state.query);
      if (state.filter) next.set('filter', state.filter);
      var qs = next.toString();
      history.replaceState(null, '', location.pathname + (qs ? '?' + qs : ''));
    }

    function load() {
      var thisRequest = ++requestId;
      var query = { query: state.query, page: state.page };
      if (options.filterParam) query[options.filterParam] = state.filter;

      setStatus('Loading…');
      results.setAttribute('aria-busy', 'true');
      updateUrl();

      api.get(options.endpoint, query).then(function (page) {
        if (thisRequest !== requestId) return; // a newer search has started
        var items = (page && page.content) || [];
        results.innerHTML = items.length ? options.renderItems(items) : '';
        setStatus(items.length ? '' : (options.emptyMessage || 'Nothing found.'));
        renderPagination(page);
      }).catch(function (error) {
        if (thisRequest !== requestId) return;
        results.innerHTML = '';
        pagination.innerHTML = '';
        setStatus(error.message, true);
      }).then(function () {
        results.removeAttribute('aria-busy');
      });
    }

    function renderPagination(page) {
      if (!page || page.totalPages <= 1) { pagination.innerHTML = ''; return; }
      pagination.innerHTML =
        '<button type="button" class="fs-btn fs-btn--ghost fs-btn--sm" data-page="prev"' + (page.first ? ' disabled' : '') + '>&larr; Previous</button>' +
        '<span>Page ' + (page.number + 1) + ' of ' + page.totalPages + '</span>' +
        '<button type="button" class="fs-btn fs-btn--ghost fs-btn--sm" data-page="next"' + (page.last ? ' disabled' : '') + '>Next &rarr;</button>';
    }

    pagination.addEventListener('click', function (event) {
      var button = event.target.closest('[data-page]');
      if (!button) return;
      state.page += button.getAttribute('data-page') === 'next' ? 1 : -1;
      load();
      results.scrollIntoView({ behavior: 'smooth', block: 'start' });
    });

    if (input) {
      var search = util.debounce(function () {
        state.query = input.value.trim();
        state.page = 0;
        load();
      }, 300);
      input.addEventListener('input', search);
      // Pressing Enter inside the search form should not reload the page.
      if (input.form) input.form.addEventListener('submit', function (event) { event.preventDefault(); });
    }

    function renderFilters(filters) {
      var all = [{ value: '', label: 'All' }].concat(filters);
      filtersBox.innerHTML = all.map(function (filter) {
        var pressed = String(filter.value) === String(state.filter);
        return '<button type="button" class="fs-chip" aria-pressed="' + pressed + '" data-filter="' +
          util.escapeHtml(filter.value) + '">' + util.escapeHtml(filter.label) + '</button>';
      }).join('');
    }

    if (filtersBox && options.loadFilters) {
      filtersBox.addEventListener('click', function (event) {
        var chip = event.target.closest('[data-filter]');
        if (!chip) return;
        state.filter = chip.getAttribute('data-filter');
        state.page = 0;
        filtersBox.querySelectorAll('[data-filter]').forEach(function (other) {
          other.setAttribute('aria-pressed', String(other === chip));
        });
        load();
      });
      Promise.resolve(options.loadFilters()).then(renderFilters).catch(function () {
        filtersBox.hidden = true; // filters are optional; the list itself reports connection errors
      });
    }

    load();
  };
})();
