/**
 * Node.js module for Forge mask generation functions.
 *
 * @author Stefan Siegl
 *
 * Copyright 2012 Stefan Siegl <stesie@brokenpipe.de>
 */
!function(){function i(e){e.mgf=e.mgf||{},e.mgf.mgf1=e.mgf1}var o,t="mgf";if("function"!=typeof define){if("object"!=typeof module||!module.exports)return"undefined"==typeof forge&&(forge={}),i(forge);var f=!0;define=function(e,n){n(require,module)}}var r=define;define=function(e,n){return o="string"==typeof e?n.slice(2):e.slice(2),f?(delete define,r.apply(null,Array.prototype.slice.call(arguments,0))):(define=r,define.apply(null,Array.prototype.slice.call(arguments,0)))},define(["require","module","./mgf1"],function(){(function(r,e){e.exports=function(e){var n=o.map(function(e){return r(e)}).concat(i);if((e=e||{}).defined=e.defined||{},e.defined[t])return e[t];e.defined[t]=!0;for(var f=0;f<n.length;++f)n[f](e);return e[t]}}).apply(null,Array.prototype.slice.call(arguments,0))})}();