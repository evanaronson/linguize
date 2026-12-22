'use strict';
const part = (app, show, more = {}) => ({ app: `components-${app}`, board: 'ComponentParts', ...more, query: `show=${encodeURIComponent(show)}${more.query ?? ''}`, bars: true });

module.exports = [
  { app: 'components', board: 'Components', bars: true, ignore: [
    { box: [132, 2492, 26, 26], why: 'the spinner, caught at another moment' },
    { box: [180, 1930, 46, 20], why: 'Cancel, two thirds of a dp to the side' },
    { box: [36, 2858, 288, 6], why: 'the progress bar, caught at another moment' },
  ] },
  part('parts', 'parts'),
  part('parts-rtl', 'parts', { query: '&rightToLeft=true', ignore: [{ box: [250, 404, 50, 16], why: 'two arrows turn around a point 2 dp away, and no prototype is right to left' }] }),
  part('choice-page', 'one choice'),
  part('choice-page-multiple', 'several choices'),
  part('filter', 'filters'),
  part('filter-open', 'open filter', { ignore: [{ box: [14, 204, 136, 10], why: "the menu's shadow, which the app's test drawing leaves out" }] }),
];
