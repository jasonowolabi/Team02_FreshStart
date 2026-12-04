/*
 * Motion helpers shared by every page.
 *   - Scroll reveal for the home page's original [data-reveal] sections
 *     and for anything marked .fs-reveal on the other pages
 *   - Header shadow once the page has scrolled
 *   - stagger(): rise-in, one after another, for lists rendered from the API
 *   - countUp(): animate a number (checklist percentage)
 *   - toast(): small confirmation message in the corner
 * Respects "reduce motion": the content still appears, it just doesn't move.
 * Load after layout.js (it needs the header to exist).
 */
(function () {
  'use strict';

  var reduceMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

  // ---------- Scroll reveal ----------
  var observer = null;
  if ('IntersectionObserver' in window && !reduceMotion) {
    observer = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) {
          entry.target.classList.add('is-in');
          observer.unobserve(entry.target);
        }
      });
    }, { rootMargin: '0px 0px -8% 0px', threshold: 0.08 });
  }

  function isInViewport(el) {
    var rect = el.getBoundingClientRect();
    return rect.top < window.innerHeight && rect.bottom > 0;
  }

  // Elements already on screen stay visible (no flash); the rest wait to scroll in.
  function reveal(elements) {
    Array.prototype.forEach.call(elements, function (el) {
      if (!observer || isInViewport(el)) { el.classList.add('is-in'); return; }
      el.classList.remove('is-in');
      observer.observe(el);
    });
  }

  reveal(document.querySelectorAll('[data-reveal], .fs-reveal'));

  // ---------- Header shadow ----------
  var header = document.querySelector('.flash-header');
  if (header) {
    var ticking = false;
    var update = function () {
      header.classList.toggle('is-stuck', window.scrollY > 8);
      ticking = false;
    };
    window.addEventListener('scroll', function () {
      if (!ticking) { ticking = true; requestAnimationFrame(update); }
    }, { passive: true });
    update();
  }

  // ---------- Stagger: children of `container` rise in one after another ----------
  function stagger(container, selector) {
    if (!container) return;
    var items = selector ? container.querySelectorAll(selector) : container.children;
    Array.prototype.forEach.call(items, function (el, index) {
      el.style.setProperty('--i', Math.min(index, 8)); // cap the delay for long lists
      el.classList.add('fs-enter');
    });
  }

  // ---------- Count a number up/down inside an element ----------
  function countUp(el, from, to, suffix) {
    suffix = suffix || '';
    if (reduceMotion || from === to) { el.textContent = to + suffix; return; }
    var start = null, duration = 700;
    function frame(time) {
      if (start === null) start = time;
      var t = Math.min((time - start) / duration, 1);
      var eased = 1 - Math.pow(1 - t, 3); // ease-out cubic
      el.textContent = Math.round(from + (to - from) * eased) + suffix;
      if (t < 1) requestAnimationFrame(frame);
    }
    requestAnimationFrame(frame);
  }

  // ---------- Toast ----------
  var toastBox = null;
  function toast(message) {
    if (!toastBox) {
      toastBox = document.createElement('div');
      toastBox.className = 'fs-toasts';
      toastBox.setAttribute('role', 'status');
      toastBox.setAttribute('aria-live', 'polite');
      // Inside the site wrapper, which holds the theme colours and fonts.
      (document.querySelector('.flash-site') || document.body).appendChild(toastBox);
    }
    var item = document.createElement('div');
    item.className = 'fs-toast';
    item.textContent = message;
    toastBox.appendChild(item);
    setTimeout(function () {
      item.classList.add('is-leaving');
      setTimeout(function () { item.remove(); }, 260);
    }, 3200);
  }

  // Wait for an exit animation before removing something (instant with reduced motion).
  function afterExit(el, className, done) {
    if (reduceMotion || !el) { done(); return; }
    el.classList.add(className);
    setTimeout(done, 240);
  }

  // Short shake on a form that failed to submit.
  function shake(el) {
    if (reduceMotion || !el) return;
    el.classList.remove('fs-shake');
    void el.offsetWidth; // restart the animation
    el.classList.add('fs-shake');
  }

  window.FreshStart = window.FreshStart || {};
  window.FreshStart.motion = {
    reduceMotion: reduceMotion,
    reveal: reveal,
    stagger: stagger,
    countUp: countUp,
    toast: toast,
    afterExit: afterExit,
    shake: shake
  };
})();
