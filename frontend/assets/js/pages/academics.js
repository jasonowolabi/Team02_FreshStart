// Academics page: orientation guides from GET /api/v1/academic-guides
(function () {
  'use strict';
  var util = window.FreshStart.util;
  var esc = util.escapeHtml;

  // Matches the backend's GuideType enum.
  var GUIDE_TYPES = ['GRADING_SYSTEM', 'COURSE_REGISTRATION', 'LECTURE_ETIQUETTE', 'LIBRARY_USAGE', 'ACADEMIC_CALENDAR', 'GENERAL'];

  window.FreshStart.createListing({
    endpoint: '/academic-guides',
    filterParam: 'guideType',
    loadFilters: function () {
      return GUIDE_TYPES.map(function (type) { return { value: type, label: util.humanize(type) }; });
    },
    emptyMessage: 'No academic guides match your search. Try another topic.',
    noun: ['guide', 'guides'],
    skeleton: 'grid-2',
    renderItems: function (guides) {
      return '<div class="fs-grid fs-grid--2">' + guides.map(function (guide) {
        return '<article class="fs-card fs-card--interactive">' +
          '<div class="fs-meta" style="margin:0 0 .75rem"><span class="fs-badge fs-badge--primary">' + esc(util.humanize(guide.guideType)) + '</span>' + util.verifiedBadge(guide.verified) + '</div>' +
          '<h2>' + esc(guide.title) + '</h2>' +
          '<p style="margin-top:.5rem">' + esc(guide.description) + '</p>' +
          (guide.content ? '<details><summary>Read the full guide</summary><div class="fs-prose">' + esc(guide.content) + '</div></details>' : '') +
          (guide.lastUpdated ? '<p style="margin-top:1rem;font-size:.85rem">Last updated ' + esc(util.formatDate(guide.lastUpdated)) + '</p>' : '') +
        '</article>';
      }).join('') + '</div>';
    }
  });
})();
