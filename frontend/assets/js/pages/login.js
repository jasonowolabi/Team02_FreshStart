// Login page: POST /api/v1/auth/login, then store the JWT and redirect.
(function () {
  'use strict';
  var FS = window.FreshStart;
  var form = document.getElementById('login-form');
  var alertBox = document.getElementById('form-alert');
  var submit = form.querySelector('button[type="submit"]');

  function destinationFor(user) {
    // Students go to their checklist; admins have no dashboard page yet.
    return FS.util.safeNextPage(user.role === 'STUDENT' ? 'checklist.html' : 'index.html');
  }

  // Already logged in? Skip the form.
  var existing = FS.session.get();
  if (existing && existing.token) {
    location.replace(destinationFor(existing));
    return;
  }

  FS.util.addPasswordToggles(form);

  if (new URLSearchParams(location.search).get('next')) {
    alertBox.className = 'fs-alert';
    alertBox.textContent = 'Please log in to continue.';
    alertBox.hidden = false;
  }

  form.addEventListener('submit', function (event) {
    event.preventDefault();
    alertBox.hidden = true;
    FS.util.applyFieldErrors(form, null);

    var body = {
      email: form.elements.email.value.trim(),
      password: form.elements.password.value
    };

    FS.util.setButtonLoading(submit, true, 'Logging in…');

    FS.api.post('/auth/login', body).then(function (auth) {
      FS.session.save(auth);
      location.href = destinationFor(auth);
    }).catch(function (error) {
      FS.util.applyFieldErrors(form, error.fieldErrors);
      FS.util.showError(alertBox, error.status === 400 ? { message: 'Please check the highlighted fields.' } : error);
      FS.util.setButtonLoading(submit, false);
      FS.motion.shake(form.closest('.fs-card'));
      var firstInvalid = form.querySelector('[aria-invalid="true"]');
      (firstInvalid || form.elements.password).focus();
    });
  });
})();
