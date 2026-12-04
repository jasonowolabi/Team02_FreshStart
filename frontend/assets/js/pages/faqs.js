// FAQs page: searchable, category-filtered list from GET /api/v1/faqs
(function () {
  'use strict';
  var api = window.FreshStart.api;
  var util = window.FreshStart.util;
  var esc = util.escapeHtml;

  window.FreshStart.createListing({
    endpoint: '/faqs',
    filterParam: 'categoryId',
    loadFilters: function () {
      return api.get('/categories').then(function (categories) {
        return (categories || []).map(function (c) { return { value: c.categoryId, label: c.categoryName }; });
      });
    },
    emptyMessage: 'No questions match your search. Try a different word, or pick another topic.',
    noun: ['question', 'questions'],
    skeleton: 'rows',
    renderItems: function (faqs) {
      return '<div class="fs-faq">' + faqs.map(function (faq) {
        var tags = (faq.tags || []).map(function (tag) { return '<span class="fs-badge">#' + esc(tag) + '</span>'; }).join('');
        return '<details>' +
          '<summary>' + esc(faq.question) + '</summary>' +
          '<p class="fs-faq__answer">' + esc(faq.answer) + '</p>' +
          '<div class="fs-meta">' +
            (faq.categoryName ? '<span class="fs-badge fs-badge--primary">' + esc(faq.categoryName) + '</span>' : '') +
            util.verifiedBadge(faq.verified) + tags +
          '</div>' +
        '</details>';
      }).join('') + '</div>';
    }
  });
})();
