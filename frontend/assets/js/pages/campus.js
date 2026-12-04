// Campus Map page: points of interest from GET /api/v1/locations
(function () {
  'use strict';
  var util = window.FreshStart.util;
  var esc = util.escapeHtml;

  // Matches the backend's BuildingType enum.
  var BUILDING_TYPES = ['LECTURE_HALL', 'HOSTEL', 'LIBRARY', 'HEALTH_CENTRE', 'ADMINISTRATIVE', 'CAFETERIA', 'SPORTS_COMPLEX', 'OTHER'];

  // mapCoordinates look like "6.6718, 3.1581" (latitude, longitude).
  function mapLink(coordinates) {
    var match = /^\s*(-?\d+(?:\.\d+)?)\s*,\s*(-?\d+(?:\.\d+)?)\s*$/.exec(coordinates || '');
    if (!match) return '';
    return '<a class="fs-btn fs-btn--ghost fs-btn--sm" target="_blank" rel="noopener" ' +
      'href="https://www.google.com/maps/search/?api=1&query=' + match[1] + ',' + match[2] + '">Open in Google Maps &#8599;</a>';
  }

  window.FreshStart.createListing({
    endpoint: '/locations',
    filterParam: 'buildingType',
    loadFilters: function () {
      return BUILDING_TYPES.map(function (type) { return { value: type, label: util.humanize(type) }; });
    },
    emptyMessage: 'No campus locations match your search. Try another name or building type.',
    noun: ['place', 'places'],
    skeleton: 'grid-3',
    renderItems: function (locations) {
      return '<div class="fs-grid fs-grid--3">' + locations.map(function (place) {
        return '<article class="fs-card fs-card--interactive">' +
          '<div class="fs-meta" style="margin:0 0 .75rem"><span class="fs-badge fs-badge--primary">' + esc(util.humanize(place.buildingType)) + '</span>' + util.verifiedBadge(place.verified) + '</div>' +
          '<h2>' + esc(place.locationName) + '</h2>' +
          '<p style="margin-top:.5rem">' + esc(place.description) + '</p>' +
          '<div class="fs-meta">' + mapLink(place.mapCoordinates) + '</div>' +
        '</article>';
      }).join('') + '</div>';
    }
  });
})();
