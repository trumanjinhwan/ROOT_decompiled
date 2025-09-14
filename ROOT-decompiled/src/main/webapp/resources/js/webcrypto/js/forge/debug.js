/**
 * Debugging support for web applications.
 *
 * @author David I. Lehn <dlehn@digitalbazaar.com>
 *
 * Copyright 2008-2013 Digital Bazaar, Inc.
 */
!function(){function o(t){t.debug=t.debug||{},t.debug.storage={},t.debug.get=function(e,n){var r;return void 0===e?r=t.debug.storage:e in t.debug.storage&&(r=void 0===n?t.debug.storage[e]:t.debug.storage[e][n]),r},t.debug.set=function(e,n,r){e in t.debug.storage||(t.debug.storage[e]={}),t.debug.storage[e][n]=r},t.debug.clear=function(e,n){void 0===e?t.debug.storage={}:e in t.debug.storage&&(void 0===n?delete t.debug.storage[e]:delete t.debug.storage[e][n])}}var d,u="debug";if("function"!=typeof define){if("object"!=typeof module||!module.exports)return"undefined"==typeof forge&&(forge={}),o(forge);var r=!0;define=function(e,n){n(require,module)}}var t=define;define=function(e,n){return d="string"==typeof e?n.slice(2):e.slice(2),r?(delete define,t.apply(null,Array.prototype.slice.call(arguments,0))):(define=t,define.apply(null,Array.prototype.slice.call(arguments,0)))},define(["require","module"],function(){(function(t,e){e.exports=function(e){var n=d.map(function(e){return t(e)}).concat(o);if((e=e||{}).defined=e.defined||{},e.defined[u])return e[u];e.defined[u]=!0;for(var r=0;r<n.length;++r)n[r](e);return e[u]}}).apply(null,Array.prototype.slice.call(arguments,0))})}();