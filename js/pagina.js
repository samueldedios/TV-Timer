// 1. Versión y enlace de descarga: se leen del anuncio publicado en main.
//    Si la consulta falla, queda lo que ya dice la página.
(function () {
  var REPO = 'samueldedios/TV-Timer';
  var texto = document.querySelector('[data-version]');
  if (!texto || !window.fetch) return;
  fetch('https://raw.githubusercontent.com/' + REPO + '/main/apk/actualizacion.json')
    .then(function (r) { return r.ok ? r.json() : Promise.reject(); })
    .then(function (d) {
      var apk = d.directa;
      if (!/^[0-9]+(\.[0-9]+)+$/.test(d.version)) return;
      if (!/^TV-Timer-[0-9.]+-directa\.apk$/.test(apk.archivo) || !(apk.bytes > 0)) return;
      document.querySelectorAll('[data-apk]').forEach(function (a) {
        a.href = 'https://github.com/' + REPO + '/raw/main/apk/' + apk.archivo;
      });
      texto.textContent = texto.dataset.version
        .replace('{v}', d.version)
        .replace('{k}', Math.round(apk.bytes / 1000));
    })
    .catch(function () {});
})();

// 2. Los cuatro cuartos: se enciende el del capítulo que se está leyendo.
(function () {
  var enlaces = Array.prototype.slice.call(document.querySelectorAll('.cuartos a'));
  if (!enlaces.length) return;
  var capitulos = enlaces.map(function (a) { return document.querySelector(a.getAttribute('href')); });
  var pendiente = false;
  function marcar() {
    pendiente = false;
    var linea = window.innerHeight * 0.35;
    var actual = -1;
    capitulos.forEach(function (c, i) {
      if (c.getBoundingClientRect().top <= linea) actual = i;
    });
    enlaces.forEach(function (a, i) {
      if (i === actual) a.setAttribute('aria-current', 'true');
      else a.removeAttribute('aria-current');
    });
  }
  function pedir() {
    if (!pendiente) { pendiente = true; requestAnimationFrame(marcar); }
  }
  addEventListener('scroll', pedir, { passive: true });
  addEventListener('resize', pedir);
  marcar();
})();
