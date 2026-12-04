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
    if (values.password !== form.elements.confirmPassword.value) {
      FS.util.applyFieldErrors(form, { confirmPassword: 'Passwords do not match.' });
      form.elements.confirmPassword.focus();
      return;
    }
    FS.util.applyFieldErrors(form, null);

    submit.disabled = true;
    submit.textContent = 'Creating your account…';

    FS.api.post('/auth/register', values).then(function (auth) {
      FS.session.save(auth);
      location.href = 'checklist.html?welcome=1';
    }).catch(function (error) {
      FS.util.applyFieldErrors(form, error.fieldErrors);
      FS.util.showError(alertBox, error.status === 400 && error.fieldErrors ? { message: 'Please fix the highlighted fields.' } : error);
      submit.disabled = false;
      submit.textContent = 'Create account';
      alertBox.scrollIntoView({ behavior: 'smooth', block: 'center' });
    });
  });
})();
