/**
 * Node.js module for Forge message digests.
 *
 * @author Dave Longley
 *
 * Copyright 2011-2014 Digital Bazaar, Inc.
 */
!function(){function i(e){e.md=e.md||{},e.md.algorithms={md5:e.md5,sha1:e.sha1,sha256:e.sha256,has160:e.has160},e.md.md5=e.md5,e.md.sha1=e.sha1,e.md.sha256=e.sha256,e.md.has160=e.has160}var a;if("function"!=typeof define){if("object"!=typeof module||!module.exports)return"undefined"==typeof forge&&(forge={}),i(forge);var d=!0;define=function(e,n){n(require,module)}}var r=define;define=function(e,n){return a="string"==typeof e?n.slice(2):e.slice(2),d?(delete define,r.apply(null,Array.prototype.slice.call(arguments,0))):(define=r,define.apply(null,Array.prototype.slice.call(arguments,0)))},define(["require","module","./md5","./sha1","./sha256","./sha512","./has160"],function(){(function(r,e){e.exports=function(e){var n=a.map(function(e){return r(e)}).concat(i);if((e=e||{}).defined=e.defined||{},e.defined.md)return e.md;e.defined.md=!0;for(var d=0;d<n.length;++d)n[d](e);return e.md}}).apply(null,Array.prototype.slice.call(arguments,0))})}();