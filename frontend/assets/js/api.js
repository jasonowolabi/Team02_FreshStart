/*
 * FreshStart API client.
 * Wraps fetch() for the backend, keeps the JWT from /auth/login in
 * localStorage, and turns the backend's ApiErrorResponse into readable errors.
 */
(function () {
  'use strict';

  var SESSION_KEY = 'freshstart.session';

  function baseUrl() {
    return (window.FRESHSTART_CONFIG && window.FRESHSTART_CONFIG.apiBaseUrl) || 'http://localhost:8080/api/v1';
  }

  // ---------- Session (login state) ----------
  var session = {
    get: function () {
      try { return JSON.parse(localStorage.getItem(SESSION_KEY)); } catch (e) { return null; }
    },
    // Saves the AuthResponse: { token, userId, fullName, email, role }
    save: function (auth) { localStorage.setItem(SESSION_KEY, JSON.stringify(auth)); },
    clear: function () { localStorage.removeItem(SESSION_KEY); },
    isLoggedIn: function () { return !!(session.get() && session.get().token); },
    hasRole: function (role) { var s = session.get(); return !!(s && s.role === role); }
  };

  // ---------- Errors ----------
  function ApiError(message, status, fieldErrors) {
    this.name = 'ApiError';
    this.message = message;
    this.status = status;                 // HTTP status, or 0 if the backend could not be reached
    this.fieldErrors = fieldErrors || {}; // { fieldName: "message" } from validation failures
  }
  ApiError.prototype = Object.create(Error.prototype);

  function unreachableError() {
    var hint = location.protocol === 'file:'
      ? ' This page was opened as a file. Open the frontend through a local web server instead (see frontend/README.md).'
      : ' Make sure the backend is running (cd backend && mvn spring-boot:run).';
    return new ApiError('Could not connect to the FreshStart server.' + hint, 0);
  }

  // ---------- Requests ----------
  // request('GET', '/faqs', { query: { query: 'hostel' } })
  // request('POST', '/auth/login', { body: { email, password } })
  function request(method, path, options) {
    options = options || {};
    var url = baseUrl() + path;
    if (options.query) {
      var params = new URLSearchParams();
      Object.keys(options.query).forEach(function (key) {
        var value = options.query[key];
        if (value !== undefined && value !== null && value !== '') params.append(key, value);
      });
      var qs = params.toString();
      if (qs) url += (url.indexOf('?') === -1 ? '?' : '&') + qs;
    }

    var headers = { 'Accept': 'application/json' };
    if (options.body !== undefined) headers['Content-Type'] = 'application/json';
    var current = session.get();
    if (current && current.token) headers['Authorization'] = 'Bearer ' + current.token;

    return fetch(url, {
      method: method,
      headers: headers,
      body: options.body !== undefined ? JSON.stringify(options.body) : undefined
    }).catch(function () {
      throw unreachableError();
    }).then(function (response) {
      if (response.status === 204) return null;
      return response.text().then(function (text) {
        var data = null;
        if (text) { try { data = JSON.parse(text); } catch (e) { data = null; } }
        if (response.ok) return data;

        // The token has expired or is invalid: log out so the user can sign in again.
        if (response.status === 401 && current && current.token) session.clear();
        var message = (data && data.message) || defaultMessage(response.status);
        throw new ApiError(message, response.status, data && data.validationErrors);
      });
    });
  }

  function defaultMessage(status) {
    if (status === 401) return 'Please log in to continue.';
    if (status === 403) return 'You do not have permission to do that.';
    if (status === 404) return 'We could not find what you were looking for.';
    if (status >= 500) return 'Something went wrong on the server. Please try again.';
    return 'Request failed (' + status + ').';
  }

  // ---------- Small helpers shared by the page scripts ----------
  function escapeHtml(value) {
    return String(value === undefined || value === null ? '' : value)
      .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
  }

  // "HEALTH_CENTRE" -> "Health Centre"
  function humanize(enumValue) {
    return String(enumValue || '').toLowerCase().split('_').map(function (word) {
      return word.charAt(0).toUpperCase() + word.slice(1);
    }).join(' ');
  }

  function formatDate(value) {
    if (!value) return '';
    var date = new Date(value);
    if (isNaN(date.getTime())) return '';
    return date.toLocaleDateString(undefined, { day: 'numeric', month: 'short', year: 'numeric' });
  }

  function verifiedBadge(verified) {
    return verified ? '<span class="fs-badge fs-badge--verified" title="Checked by a FreshStart administrator">&#10003; Verified</span>' : '';
  }

  // Shows an ApiError (or any error) inside an alert element.
  function showError(element, error) {
    element.className = 'fs-alert fs-alert--error';
    element.textContent = (error && error.message) || 'Something went wrong.';
    element.hidden = false;
  }

  // Calls fn() at most once every `wait` ms while the user is typing.
  function debounce(fn, wait) {
    var timer;
    return function () {
      var args = arguments, self = this;
      clearTimeout(timer);
      timer = setTimeout(function () { fn.apply(self, args); }, wait);
    };
  }

  // Puts backend validation messages ({ email: "..." }) under the matching inputs.
  // Each input needs a sibling <p class="fs-field-error" data-error-for="email">.
  function applyFieldErrors(form, fieldErrors) {
    form.querySelectorAll('[data-error-for]').forEach(function (slot) {
      var name = slot.getAttribute('data-error-for');
      var message = fieldErrors && fieldErrors[name];
      var input = form.elements[name];
      slot.textContent = message || '';
      slot.hidden = !message;
      if (input) {
        if (message) {
          input.setAttribute('aria-invalid', 'true');
        } else {
          input.removeAttribute('aria-invalid');
        }
      }
    });
  }

  // Adds a "Show"/"Hide" button inside every password input in `root`.
  function addPasswordToggles(root) {
    root.querySelectorAll('input[type="password"]').forEach(function (input) {
      var wrapper = document.createElement('div');
      wrapper.className = 'fs-password';
      input.parentNode.insertBefore(wrapper, input);
      wrapper.appendChild(input);
      var button = document.createElement('button');
      button.type = 'button';
      button.className = 'fs-password__toggle';
      button.textContent = 'Show';
      button.setAttribute('aria-label', 'Show password');
      button.setAttribute('aria-pressed', 'false');
      button.addEventListener('click', function () {
        var showing = input.type === 'text';
        input.type = showing ? 'password' : 'text';
        button.textContent = showing ? 'Show' : 'Hide';
        button.setAttribute('aria-label', showing ? 'Show password' : 'Hide password');
        button.setAttribute('aria-pressed', String(!showing));
      });
      wrapper.appendChild(button);
    });
  }

  // Puts a button into (or out of) its "working…" state with a spinner.
  function setButtonLoading(button, loading, label) {
    if (!button.dataset.label) button.dataset.label = button.textContent;
    button.disabled = loading;
    button.classList.toggle('is-loading', loading);
    button.setAttribute('aria-busy', String(loading));
    button.textContent = loading ? (label || 'Please wait…') : button.dataset.label;
  }

  // Only allow redirects to pages of this site (e.g. "checklist.html?x=1").
  function safeNextPage(fallback) {
    var next = new URLSearchParams(location.search).get('next') || '';
    return /^[a-z0-9-]+\.html(\?[^#]*)?$/i.test(next) ? next : fallback;
  }

  // Sends the user to the login page, remembering where to come back to.
  function redirectToLogin() {
    var here = location.pathname.split('/').pop() || 'index.html';
    location.href = 'login.html?next=' + encodeURIComponent(here + location.search);
  }

  window.FreshStart = {
    api: {
      get: function (path, query) { return request('GET', path, { query: query }); },
      post: function (path, body, query) { return request('POST', path, { body: body, query: query }); },
      patch: function (path, query) { return request('PATCH', path, { query: query }); },
      del: function (path) { return request('DELETE', path); }
    },
    session: session,
    ApiError: ApiError,
    util: {
      escapeHtml: escapeHtml,
      humanize: humanize,
      formatDate: formatDate,
      verifiedBadge: verifiedBadge,
      showError: showError,
      debounce: debounce,
      applyFieldErrors: applyFieldErrors,
      addPasswordToggles: addPasswordToggles,
      setButtonLoading: setButtonLoading,
      safeNextPage: safeNextPage,
      redirectToLogin: redirectToLogin
    }
  };
})();
