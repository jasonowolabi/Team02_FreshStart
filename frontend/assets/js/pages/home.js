// Home page: replace the built-in FAQ answers with the latest ones from
// GET /api/v1/faqs. If the backend is offline the original questions stay.
(function () {
  'use strict';
  var FS = window.FreshStart;
  var esc = FS.util.escapeHtml;
  var list = document.getElementById('home-faq-list');
  if (!list) return;

  var chevron = '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-chevron-down size-5 flex-none text-muted-foreground transition group-open:rotate-180" aria-hidden="true"><path d="m6 9 6 6 6-6"></path></svg>';

  FS.api.get('/faqs', { size: 6 }).then(function (page) {
    var faqs = (page && page.content) || [];
    if (!faqs.length) return;
    list.innerHTML = faqs.map(function (faq) {
      return '<details class="group py-5">' +
        '<summary class="flex cursor-pointer items-center justify-between gap-4 text-lg font-semibold">' + esc(faq.question) + chevron + '</summary>' +
        '<p class="mt-3 text-base leading-relaxed text-muted-foreground">' + esc(faq.answer) + '</p>' +
      '</details>';
    }).join('');
  }).catch(function () { /* keep the static questions */ });
})();

// Contact form and newsletter: the backend has no endpoint for them yet, so
// instead of pretending to send, explain where to get help right now.
(function () {
  'use strict';

  function showNote(form, html) {
    var note = form.parentNode.querySelector('.fs-form-note');
    if (!note) {
      note = document.createElement('div');
      note.className = 'fs-form-note';
      note.setAttribute('role', 'status');
      form.insertAdjacentElement('afterend', note);
    }
    note.innerHTML = html;
  }

  var contact = document.getElementById('contact-form');
  if (contact) {
    contact.addEventListener('submit', function (event) {
      event.preventDefault();
      if (!contact.reportValidity()) return;
      showNote(contact,
        '<strong>Online messages are not available yet.</strong> For a quick answer, ' +
        'search the <a href="faqs.html">FAQs</a> or contact the right office in ' +
        '<a href="services.html">Student Services</a>. Your question is still here if you want to copy it.');
    });
  }

  var newsletter = document.getElementById('newsletter-form');
  if (newsletter) {
    newsletter.addEventListener('submit', function (event) {
      event.preventDefault();
      if (!newsletter.reportValidity()) return;
      showNote(newsletter,
        '<strong>Email updates are coming soon.</strong> Until then, ' +
        '<a href="register.html">create an account</a> and your checklist will keep track of every deadline.');
    });
  }
})();
