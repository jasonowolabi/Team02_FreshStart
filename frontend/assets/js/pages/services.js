// Student Services page: office directory from GET /api/v1/services
(function () {
  'use strict';
  var util = window.FreshStart.util;
  var esc = util.escapeHtml;

  window.FreshStart.createListing({
    endpoint: '/services',
    emptyMessage: 'No offices match your search. Try words like hostel, ID card or portal.',
    noun: ['office', 'offices'],
    skeleton: 'grid-2',
    renderItems: function (services) {
      return '<div class="fs-grid fs-grid--2">' + services.map(function (office) {
        var contacts = '';
        if (office.officeLocation) contacts += '<li><span>Office:</span> ' + esc(office.officeLocation) + '</li>';
        if (office.contactEmail) contacts += '<li><span>Email:</span> <a href="mailto:' + esc(office.contactEmail) + '">' + esc(office.contactEmail) + '</a></li>';
        if (office.contactPhone) contacts += '<li><span>Phone:</span> <a href="tel:' + esc(office.contactPhone.replace(/[^\d+]/g, '')) + '">' + esc(office.contactPhone) + '</a></li>';
        return '<article class="fs-card fs-card--interactive">' +
          '<div class="fs-meta" style="margin:0 0 .75rem">' + util.verifiedBadge(office.verified) + '</div>' +
          '<h2>' + esc(office.serviceName) + '</h2>' +
          '<p style="margin-top:.5rem">' + esc(office.description) + '</p>' +
          (contacts ? '<ul class="fs-contact-list">' + contacts + '</ul>' : '') +
        '</article>';
      }).join('') + '</div>';
    }
  });
})();
