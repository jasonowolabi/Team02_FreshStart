/*
 * Shared header, footer and mobile action bar for every page.
 * Each page has <div data-site-header></div> and <div data-site-footer></div>;
 * this script fills them in, so the navigation only has to be edited here.
 */
(function () {
  'use strict';

  var NAV_LINKS = [
    { href: 'index.html', label: 'Home' },
    { href: 'checklist.html', label: 'My Checklist' },
    { href: 'campus.html', label: 'Campus Map' },
    { href: 'academics.html', label: 'Academics' },
    { href: 'services.html', label: 'Student Services' },
    { href: 'faqs.html', label: 'FAQs' }
  ];

  var session = window.FreshStart.session;
  var escapeHtml = window.FreshStart.util.escapeHtml;
  var currentPage = location.pathname.split('/').pop() || 'index.html';

  function isActive(href) { return href === currentPage; }

  function navLinks(className) {
    return NAV_LINKS.map(function (link) {
      var active = isActive(link.href);
      return '<a class="' + className + (active ? ' is-active' : '') + '" href="' + link.href + '"' +
        (active ? ' aria-current="page"' : '') + '>' + link.label + '</a>';
    }).join('');
  }

  function accountArea() {
    var user = session.get();
    if (user && user.token) {
      var firstName = String(user.fullName || user.email || '').split(' ')[0];
      return '<span class="fs-account"><span class="fs-account__name" title="' + escapeHtml(user.email) + '">Hi, ' + escapeHtml(firstName) + '</span>' +
        '<button type="button" class="fs-btn fs-btn--ghost fs-btn--sm" data-logout>Log out</button></span>';
    }
    return '<span class="fs-account"><a class="fs-btn fs-btn--ghost fs-btn--sm" href="login.html">Log in</a>' +
      '<a class="fs-btn fs-btn--sm" href="register.html">Get Started</a></span>';
  }

  function mobileAccountLinks() {
    if (session.isLoggedIn()) return '<button type="button" data-logout>Log out</button>';
    return '<a href="login.html">Log in</a><a href="register.html">Create an account</a>';
  }

  function renderHeader(target) {
    target.outerHTML =
      '<a href="#main" class="flash-skip">Skip to main content</a>' +
      '<header class="flash-header">' +
        '<div class="fs-container fs-header-bar">' +
          '<a class="flex items-center gap-3 text-xl font-bold tracking-tight" href="index.html">' +
            '<span class="font-display grid size-9 place-items-center rounded-btn bg-primary text-base text-primary-foreground" aria-hidden="true">F</span>' +
            '<span class="font-display">FreshStart</span>' +
          '</a>' +
          '<nav class="fs-desktop-nav" aria-label="Main">' + navLinks('fs-nav-link') + '</nav>' +
          '<div class="fs-header-actions">' + accountArea() +
            '<button type="button" class="fs-menu-btn" aria-expanded="false" aria-controls="fs-mobile-menu" aria-label="Menu" data-menu-toggle>' +
              '<svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 12h16"></path><path d="M4 18h16"></path><path d="M4 6h16"></path></svg>' +
            '</button>' +
          '</div>' +
        '</div>' +
        '<nav id="fs-mobile-menu" class="fs-mobile-menu" aria-label="Mobile">' + navLinks('') + mobileAccountLinks() + '</nav>' +
      '</header>';
  }

  function renderFooter(target) {
    var year = new Date().getFullYear();
    target.outerHTML =
      '<footer class="flash-footer">' +
        '<div class="fs-container fs-footer-grid">' +
          '<div><strong class="font-display ft-strong text-2xl">FreshStart</strong>' +
            '<p class="ft-muted mt-3 max-w-sm">Your friendly guide from admission letter to campus life.</p></div>' +
          '<nav aria-label="Explore"><h2>Explore</h2>' +
            '<a class="ft-link w-fit" href="index.html">Home</a>' +
            '<a class="ft-link w-fit" href="campus.html">Campus Map</a>' +
            '<a class="ft-link w-fit" href="academics.html">Academics</a>' +
            '<a class="ft-link w-fit" href="services.html">Student Services</a>' +
          '</nav>' +
          '<nav aria-label="Get help"><h2>Get started</h2>' +
            '<a class="ft-link w-fit" href="checklist.html">My Checklist</a>' +
            '<a class="ft-link w-fit" href="faqs.html">FAQs</a>' +
            '<a class="ft-link w-fit" href="index.html#contact">Contact us</a>' +
            (session.isLoggedIn() ? '' : '<a class="ft-link w-fit" href="login.html">Log in</a>') +
          '</nav>' +
        '</div>' +
        '<div class="ft-line ft-muted border-t py-5 text-center text-sm">&copy; ' + year + ' FreshStart</div>' +
      '</footer>' +
      // Sticky call-to-action bar on phones (not needed on the checklist page itself)
      (currentPage === 'checklist.html' ? '' :
      '<div class="fixed inset-x-0 bottom-0 z-50 flex items-center gap-2 border-t border-border bg-background/95 p-3 shadow-lift backdrop-blur md:hidden">' +
        '<a href="checklist.html" class="fs-btn fs-btn--block">' + (session.isLoggedIn() ? 'Open My Checklist' : 'Begin Your Checklist') + '</a>' +
      '</div>');
  }

  function wireUpInteractions() {
    var toggle = document.querySelector('[data-menu-toggle]');
    var menu = document.getElementById('fs-mobile-menu');
    if (toggle && menu) {
      toggle.addEventListener('click', function () {
        var open = menu.classList.toggle('is-open');
        toggle.setAttribute('aria-expanded', String(open));
      });
      document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape' && menu.classList.contains('is-open')) {
          menu.classList.remove('is-open');
          toggle.setAttribute('aria-expanded', 'false');
          toggle.focus();
        }
      });
    }
    document.querySelectorAll('[data-logout]').forEach(function (button) {
      button.addEventListener('click', function () {
        session.clear();
        location.href = 'index.html';
      });
    });
  }

  var header = document.querySelector('[data-site-header]');
  var footer = document.querySelector('[data-site-footer]');
  if (header) renderHeader(header);
  if (footer) renderFooter(footer);
  wireUpInteractions();
})();
