// The writer the prototypes show, shared by every screen. Each area's own content is in data-<area>.js.
(() => {
  const LZ = (window.LZ ??= {});
  LZ.data = {
    /** The writer's languages in the selector's order, and the variety they write. */
    languages: ['ca', 'es'],
    varieties: { ca: 'Central', es: 'Mexican' },
  };
})();
