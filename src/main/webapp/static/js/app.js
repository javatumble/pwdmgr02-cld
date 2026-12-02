// Small helpers for the pages. No libraries. The server renders everything; this only adds conveniences.
(function () {
  'use strict';

  // Ask "are you sure?" before submitting any form marked data-confirm="message".
  document.addEventListener('submit', function (ev) {
    var msg = ev.target.getAttribute && ev.target.getAttribute('data-confirm');
    if (msg && !window.confirm(msg)) {
      ev.preventDefault();
    }
  });

  document.addEventListener('click', function (ev) {
    var btn = ev.target.closest ? ev.target.closest('button') : null;
    if (!btn) { return; }

    // Show / Hide a password on an entry card.
    if (btn.hasAttribute('data-reveal')) {
      var text = btn.parentNode.querySelector('[data-secret]');
      var shown = btn.getAttribute('data-shown') === '1';
      text.textContent = shown ? '••••••••' : text.getAttribute('data-secret');
      btn.setAttribute('data-shown', shown ? '0' : '1');
      btn.textContent = shown ? 'Show' : 'Hide';
    }

    // Copy a value to the clipboard.
    if (btn.hasAttribute('data-copy')) {
      copy(btn.getAttribute('data-copy'), btn);
    }

    // Fill a password field with a random password.
    if (btn.hasAttribute('data-generate')) {
      var input = document.getElementById(btn.getAttribute('data-generate'));
      if (input) { input.value = generatePassword(16); }
    }
  });

  function copy(value, button) {
    var done = function () {
      var old = button.textContent;
      button.textContent = 'Copied';
      setTimeout(function () { button.textContent = old; }, 1200);
    };
    if (navigator.clipboard && window.isSecureContext) {
      navigator.clipboard.writeText(value).then(done, function () { fallbackCopy(value); done(); });
    } else {
      fallbackCopy(value);
      done();
    }
  }

  // Older browsers and plain-http pages (other than localhost) have no clipboard API.
  function fallbackCopy(value) {
    var ta = document.createElement('textarea');
    ta.value = value;
    ta.setAttribute('readonly', '');
    ta.style.position = 'fixed';
    ta.style.opacity = '0';
    document.body.appendChild(ta);
    ta.select();
    try { document.execCommand('copy'); } catch (e) { /* nothing more we can do */ }
    document.body.removeChild(ta);
  }

  function generatePassword(length) {
    var chars = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%^&*-_=+';
    var out = '';
    var values = new Uint32Array(length);
    (window.crypto || window.msCrypto).getRandomValues(values);
    for (var i = 0; i < length; i++) { out += chars.charAt(values[i] % chars.length); }
    return out;
  }
}());
