/*
 * My Checklist page (students only).
 *   GET    /checklists                         list my checklists
 *   POST   /checklists                         start one (optionally from an onboarding guide)
 *   PATCH  /checklists/{id}/items/{itemId}?completed=true|false
 *   POST   /checklists/{id}/items              add my own item
 *   DELETE /checklists/{id}/items/{itemId}     remove an item
 *   DELETE /checklists/{id}                    delete a checklist
 *   GET    /onboarding-guides                  official guides to start from
 */
(function () {
  'use strict';
  var FS = window.FreshStart;
  var api = FS.api;
  var util = FS.util;
  var esc = util.escapeHtml;

  var listBox = document.getElementById('checklists');
  var status = document.getElementById('checklist-status');
  var pageAlert = document.getElementById('page-alert');
  var createForm = document.getElementById('create-form');
  var guideSelect = document.getElementById('guide-select');
  var guidePreview = document.getElementById('guide-preview');
  var titleInput = document.getElementById('checklist-title');
  var greeting = document.getElementById('greeting');

  var checklists = [];
  var renderedOnce = false;
  var justToggled = null; // itemId the user just ticked, so only that box animates
  var guides = [];
  var motion = FS.motion;
  var lastPercent = {};   // checklistId -> % shown last time (so the bar animates from there)
  var knownItems = {};    // itemId -> true for items already on screen (new ones slide in)

  // ---------- Access checks ----------
  var user = FS.session.get();
  if (!user || !user.token) { util.redirectToLogin(); return; }

  greeting.textContent = 'Welcome, ' + String(user.fullName || '').split(' ')[0] + '!';

  if (user.role !== 'STUDENT') {
    document.getElementById('student-area').hidden = true;
    showPageMessage('Checklists are only available to student accounts. You are logged in as an administrator.', false);
    return;
  }

  if (new URLSearchParams(location.search).get('welcome')) {
    showPageMessage('Your account is ready. Start your first checklist below to track everything you need before resumption.', true);
  }

  // ---------- Helpers ----------
  function showPageMessage(message, success) {
    pageAlert.className = success ? 'fs-alert fs-alert--success' : 'fs-alert';
    pageAlert.textContent = message;
    pageAlert.hidden = false;
  }

  // A 403 for a logged-in student means the token expired (it lasts 24 hours).
  function handleError(error) {
    if (error.status === 401 || error.status === 403) {
      FS.session.clear();
      util.redirectToLogin();
      return;
    }
    util.showError(pageAlert, error);
    pageAlert.scrollIntoView({ behavior: 'smooth', block: 'center' });
  }

  function replaceChecklist(updated) {
    var before = lastPercent[updated.checklistId] || 0;
    checklists = checklists.map(function (c) { return c.checklistId === updated.checklistId ? updated : c; });
    render();
    if (before < 100 && Math.round(updated.progressPercentage) === 100 && (updated.items || []).length) {
      motion.toast('Checklist complete. Well done!');
    }
  }

  function guideTitle(guideId) {
    var guide = guides.filter(function (g) { return g.guideId === guideId; })[0];
    return guide ? guide.title : '';
  }

  // ---------- Rendering ----------
  function renderItem(checklist, item) {
    var inputId = 'item-' + checklist.checklistId + '-' + item.itemId;
    var isNew = !knownItems[item.itemId] && renderedOnce;
    return '<li class="fs-item' + (item.isCompleted ? ' is-done' : '') + (isNew ? ' is-new' : '') + (item.itemId === justToggled ? ' is-toggled' : '') + '" data-item="' + item.itemId + '">' +
      '<input type="checkbox" id="' + inputId + '" data-toggle="' + item.itemId + '"' + (item.isCompleted ? ' checked' : '') + '>' +
      '<label for="' + inputId + '">' + esc(item.description) + '</label>' +
      '<button type="button" class="fs-icon-btn" data-remove-item="' + item.itemId + '" aria-label="Remove &quot;' + esc(item.description) + '&quot;" title="Remove item">&times;</button>' +
    '</li>';
  }

  function renderChecklist(checklist) {
    var items = checklist.items || [];
    var done = items.filter(function (i) { return i.isCompleted; }).length;
    var percent = Math.round(checklist.progressPercentage || 0);
    var from = lastPercent.hasOwnProperty(checklist.checklistId) ? lastPercent[checklist.checklistId] : 0;
    var source = checklist.onboardingGuideId ? guideTitle(checklist.onboardingGuideId) : '';
    return '<article class="fs-card" data-checklist="' + checklist.checklistId + '">' +
      '<div class="fs-checklist-head">' +
        '<div><h2>' + esc(checklist.title) + '</h2>' +
          '<div class="fs-meta" style="margin-top:.4rem">' +
            (source ? '<span class="fs-badge fs-badge--primary">From: ' + esc(source) + '</span>' : '') +
            (checklist.createdDate ? '<span class="fs-badge">Started ' + esc(util.formatDate(checklist.createdDate)) + '</span>' : '') +
          '</div></div>' +
        '<button type="button" class="fs-btn fs-btn--danger fs-btn--sm" data-delete-checklist>Delete checklist</button>' +
      '</div>' +
      '<div class="fs-progress" role="progressbar" aria-label="Progress" aria-valuemin="0" aria-valuemax="100" aria-valuenow="' + percent + '">' +
        '<div class="fs-progress__bar" style="width:' + from + '%" data-to="' + percent + '"></div></div>' +
      '<div class="fs-progress-label"><span>' + done + ' of ' + items.length + ' done</span><span data-percent data-from="' + from + '" data-to="' + percent + '">' + from + '%</span></div>' +
      (percent === 100 && items.length ? '<p class="fs-complete">&#127881; All done. You are ready for resumption!</p>' : '') +
      (items.length ? '<ul class="fs-items">' + items.map(function (item) { return renderItem(checklist, item); }).join('') + '</ul>'
                    : '<p class="fs-empty" style="padding:1.5rem 0 .5rem">No items yet. Add your first one below.</p>') +
      '<form class="fs-add-item" data-add-item>' +
        '<label class="sr-only" for="new-item-' + checklist.checklistId + '">New item</label>' +
        '<input class="fs-input" id="new-item-' + checklist.checklistId + '" name="description" maxlength="255" placeholder="Add your own item, e.g. Buy a reading lamp" required>' +
        '<button type="submit" class="fs-btn fs-btn--sm">Add item</button>' +
      '</form>' +
    '</article>';
  }

  function render() {
    status.hidden = true;
    if (!checklists.length) {
      listBox.innerHTML = '';
      status.hidden = false;
      status.className = 'fs-empty';
      status.textContent = 'You have no checklists yet. Pick an official guide below to start one.';
      return;
    }
    listBox.innerHTML = checklists.map(renderChecklist).join('');
    if (!renderedOnce) motion.stagger(listBox);

    // Move each progress bar and percentage from its old value to the new one.
    requestAnimationFrame(function () {
      listBox.querySelectorAll('.fs-progress__bar').forEach(function (bar) { bar.style.width = bar.getAttribute('data-to') + '%'; });
      listBox.querySelectorAll('[data-percent]').forEach(function (label) {
        motion.countUp(label, Number(label.getAttribute('data-from')), Number(label.getAttribute('data-to')), '%');
      });
    });

    checklists.forEach(function (c) {
      lastPercent[c.checklistId] = Math.round(c.progressPercentage || 0);
      (c.items || []).forEach(function (item) { knownItems[item.itemId] = true; });
    });
    renderedOnce = true;
  }

  function renderGuideOptions() {
    guideSelect.innerHTML = '<option value="">Blank checklist (add your own items)</option>' +
      guides.map(function (g) {
        return '<option value="' + g.guideId + '">' + esc(g.title) + ' (' + esc(util.humanize(g.stage)) + ')</option>';
      }).join('');
    updateGuidePreview();
  }

  function updateGuidePreview() {
    var guide = guides.filter(function (g) { return String(g.guideId) === guideSelect.value; })[0];
    if (!guide) { guidePreview.innerHTML = ''; return; }
    if (!titleInput.dataset.edited) titleInput.value = guide.title;
    var tasks = guide.defaultTasks || [];
    guidePreview.innerHTML = '<p style="margin-top:.75rem">' + esc(guide.description) + '</p>' +
      (tasks.length ? '<p style="margin-top:.75rem;font-weight:700">Includes ' + tasks.length + ' tasks:</p><ul class="fs-task-preview">' +
        tasks.map(function (t) { return '<li>' + esc(t) + '</li>'; }).join('') + '</ul>' : '');
  }

  // ---------- Events ----------
  listBox.addEventListener('change', function (event) {
    var box = event.target.closest('[data-toggle]');
    if (!box) return;
    var checklistId = box.closest('[data-checklist]').getAttribute('data-checklist');
    justToggled = Number(box.getAttribute('data-toggle'));
    box.disabled = true;
    api.patch('/checklists/' + checklistId + '/items/' + box.getAttribute('data-toggle'), { completed: box.checked })
      .then(replaceChecklist)
      .catch(function (error) { box.checked = !box.checked; box.disabled = false; handleError(error); });
  });

  listBox.addEventListener('click', function (event) {
    var card = event.target.closest('[data-checklist]');
    if (!card) return;
    var checklistId = card.getAttribute('data-checklist');

    var removeButton = event.target.closest('[data-remove-item]');
    if (removeButton) {
      var row = removeButton.closest('.fs-item');
      removeButton.disabled = true;
      row.classList.add('is-leaving'); // slides out while the backend deletes it
      var started = Date.now();
      api.del('/checklists/' + checklistId + '/items/' + removeButton.getAttribute('data-remove-item'))
        .then(function (updated) {
          setTimeout(function () { replaceChecklist(updated); }, Math.max(0, 240 - (Date.now() - started)));
        })
        .catch(function (error) { row.classList.remove('is-leaving'); removeButton.disabled = false; handleError(error); });
      return;
    }

    var deleteButton = event.target.closest('[data-delete-checklist]');
    if (deleteButton) {
      if (!confirm('Delete this checklist and all its items? This cannot be undone.')) return;
      deleteButton.disabled = true;
      api.del('/checklists/' + checklistId).then(function () {
        motion.afterExit(card, 'is-leaving', function () {
          checklists = checklists.filter(function (c) { return String(c.checklistId) !== checklistId; });
          render();
          motion.toast('Checklist deleted.');
        });
      }).catch(function (error) { deleteButton.disabled = false; handleError(error); });
    }
  });

  listBox.addEventListener('submit', function (event) {
    var form = event.target.closest('[data-add-item]');
    if (!form) return;
    event.preventDefault();
    var checklistId = form.closest('[data-checklist]').getAttribute('data-checklist');
    var description = form.elements.description.value.trim();
    if (!description) return;
    var button = form.querySelector('button');
    util.setButtonLoading(button, true, 'Adding…');
    api.post('/checklists/' + checklistId + '/items', { description: description }).then(function (updated) {
      replaceChecklist(updated);
      var input = document.getElementById('new-item-' + checklistId);
      if (input) input.focus();
    }).catch(function (error) { util.setButtonLoading(button, false); handleError(error); });
  });

  guideSelect.addEventListener('change', updateGuidePreview);
  titleInput.addEventListener('input', function () { titleInput.dataset.edited = titleInput.value ? '1' : ''; });

  createForm.addEventListener('submit', function (event) {
    event.preventDefault();
    var title = titleInput.value.trim();
    if (!title) { titleInput.focus(); return; }
    var button = createForm.querySelector('button[type="submit"]');
    util.setButtonLoading(button, true, 'Creating…');
    api.post('/checklists', {
      title: title,
      onboardingGuideId: guideSelect.value ? Number(guideSelect.value) : null,
      customItems: []
    }).then(function (created) {
      checklists.push(created);
      render();
      createForm.reset();
      delete titleInput.dataset.edited;
      updateGuidePreview();
      motion.toast('“' + created.title + '” added.');
      var card = listBox.querySelector('[data-checklist="' + created.checklistId + '"]');
      if (card) {
        card.classList.add('fs-enter');
        card.scrollIntoView({ behavior: motion.reduceMotion ? 'auto' : 'smooth', block: 'start' });
      }
    }).catch(handleError).then(function () { util.setButtonLoading(button, false); });
  });

  // ---------- Initial load ----------
  listBox.innerHTML = '<div class="fs-skeleton" aria-hidden="true"><div class="fs-skeleton__block" style="min-height:22rem"></div></div>';
  listBox.setAttribute('aria-busy', 'true');

  Promise.all([
    api.get('/checklists'),
    api.get('/onboarding-guides').catch(function () { return []; })
  ]).then(function (results) {
    checklists = results[0] || [];
    guides = results[1] || [];
    listBox.removeAttribute('aria-busy');
    renderGuideOptions();
    render();
  }).catch(function (error) {
    listBox.innerHTML = '';
    listBox.removeAttribute('aria-busy');
    handleError(error);
  });
})();
