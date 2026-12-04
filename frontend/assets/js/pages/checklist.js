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
  var guides = [];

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
    checklists = checklists.map(function (c) { return c.checklistId === updated.checklistId ? updated : c; });
    render();
  }

  function guideTitle(guideId) {
    var guide = guides.filter(function (g) { return g.guideId === guideId; })[0];
    return guide ? guide.title : '';
  }

  // ---------- Rendering ----------
  function renderItem(checklist, item) {
    var inputId = 'item-' + checklist.checklistId + '-' + item.itemId;
    return '<li class="fs-item' + (item.isCompleted ? ' is-done' : '') + '">' +
      '<input type="checkbox" id="' + inputId + '" data-toggle="' + item.itemId + '"' + (item.isCompleted ? ' checked' : '') + '>' +
      '<label for="' + inputId + '">' + esc(item.description) + '</label>' +
      '<button type="button" class="fs-icon-btn" data-remove-item="' + item.itemId + '" aria-label="Remove &quot;' + esc(item.description) + '&quot;" title="Remove item">&times;</button>' +
    '</li>';
  }

  function renderChecklist(checklist) {
    var items = checklist.items || [];
    var done = items.filter(function (i) { return i.isCompleted; }).length;
    var percent = Math.round(checklist.progressPercentage || 0);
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
        '<div class="fs-progress__bar" style="width:' + percent + '%"></div></div>' +
      '<div class="fs-progress-label"><span>' + done + ' of ' + items.length + ' done</span><span>' + percent + '%</span></div>' +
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
      removeButton.disabled = true;
      api.del('/checklists/' + checklistId + '/items/' + removeButton.getAttribute('data-remove-item'))
        .then(replaceChecklist)
        .catch(function (error) { removeButton.disabled = false; handleError(error); });
      return;
    }

    var deleteButton = event.target.closest('[data-delete-checklist]');
    if (deleteButton) {
      if (!confirm('Delete this checklist and all its items? This cannot be undone.')) return;
      deleteButton.disabled = true;
      api.del('/checklists/' + checklistId).then(function () {
        checklists = checklists.filter(function (c) { return String(c.checklistId) !== checklistId; });
        render();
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
    button.disabled = true;
    api.post('/checklists/' + checklistId + '/items', { description: description }).then(function (updated) {
      replaceChecklist(updated);
      var input = document.getElementById('new-item-' + checklistId);
      if (input) input.focus();
    }).catch(function (error) { button.disabled = false; handleError(error); });
  });

  guideSelect.addEventListener('change', updateGuidePreview);
  titleInput.addEventListener('input', function () { titleInput.dataset.edited = titleInput.value ? '1' : ''; });

  createForm.addEventListener('submit', function (event) {
    event.preventDefault();
    var title = titleInput.value.trim();
    if (!title) { titleInput.focus(); return; }
    var button = createForm.querySelector('button[type="submit"]');
    button.disabled = true;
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
      showPageMessage('“' + created.title + '” has been added.', true);
      var card = listBox.querySelector('[data-checklist="' + created.checklistId + '"]');
      if (card) card.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }).catch(handleError).then(function () { button.disabled = false; });
  });

  // ---------- Initial load ----------
  status.hidden = false;
  status.className = 'fs-loading';
  status.textContent = 'Loading your checklists…';

  Promise.all([
    api.get('/checklists'),
    api.get('/onboarding-guides').catch(function () { return []; })
  ]).then(function (results) {
    checklists = results[0] || [];
    guides = results[1] || [];
    renderGuideOptions();
    render();
  }).catch(function (error) {
    status.hidden = true;
    handleError(error);
  });
})();
