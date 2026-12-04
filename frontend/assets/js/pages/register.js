// Register page: POST /api/v1/auth/register (new students), then log them in.
(function () {
  'use strict';
  var FS = window.FreshStart;
  var form = document.getElementById('register-form');
  var alertBox = document.getElementById('form-alert');
  var submit = form.querySelector('button[type="submit"]');

  if (FS.session.isLoggedIn()) {
    location.replace('checklist.html');
    return;
  }

  FS.util.addPasswordToggles(form);

  function fail(fieldErrors, message) {
    FS.util.applyFieldErrors(form, fieldErrors);
    if (message) FS.util.showError(alertBox, { message: message });
    FS.motion.shake(form.closest('.fs-card'));
    var firstInvalid = form.querySelector('[aria-invalid="true"]');
    if (firstInvalid) firstInvalid.focus();
    else alertBox.scrollIntoView({ behavior: FS.motion.reduceMotion ? 'auto' : 'smooth', block: 'center' });
  }

  form.addEventListener('submit', function (event) {
    event.preventDefault();
    alertBox.hidden = true;

    var values = {
      fullName: form.elements.fullName.value.trim(),
      email: form.elements.email.value.trim(),
      password: form.elements.password.value,
      matricNumber: form.elements.matricNumber.value.trim(),
      department: form.elements.department.value.trim(),
      level: form.elements.level.value ? Number(form.elements.level.value) : null
    };

    // Checked here only; the backend does not receive the confirmation.
    if (values.password && values.password !== form.elements.confirmPassword.value) {
      fail({ confirmPassword: 'Passwords do not match.' });
      return;
    }
    FS.util.applyFieldErrors(form, null);
    FS.util.setButtonLoading(submit, true, 'Creating your account…');

    FS.api.post('/auth/register', values).then(function (auth) {
      FS.session.save(auth);
      location.href = 'checklist.html?welcome=1';
    }).catch(function (error) {
      FS.util.setButtonLoading(submit, false);
      fail(error.fieldErrors, error.status === 400 && error.fieldErrors ? 'Please fix the highlighted fields.' : error.message);
    });
  });
})();
