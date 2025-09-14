/**
 * An API for getting cryptographically-secure random bytes. The bytes are
 * generated using the Fortuna algorithm devised by Bruce Schneier and
 * Niels Ferguson.
 *
 * Getting strong random bytes is not yet easy to do in javascript. The only
 * truish random entropy that can be collected is from the mouse, keyboard, or
 * from timing with respect to page loads, etc. This generator makes a poor
 * attempt at providing random bytes when those sources haven't yet provided
 * enough entropy to initially seed or to reseed the PRNG.
 *
 * @author Dave Longley
 *
 * Copyright (c) 2009-2014 Digital Bazaar, Inc.
 */
!function(){function o(l){l.random&&l.random.getBytes||function(e){var n={},t=new Array(4),r=l.util.createBuffer();function o(){var t=l.prng.create(n);return t.getBytes=function(e,n){return t.generate(e,n)},t.getBytesSync=function(e){return t.generate(e)},t}n.formatKey=function(e){var n=l.util.createBuffer(e);return(e=new Array(4))[0]=n.getInt32(),e[1]=n.getInt32(),e[2]=n.getInt32(),e[3]=n.getInt32(),l.aes._expandKey(e,!1)},n.formatSeed=function(e){var n=l.util.createBuffer(e);return(e=new Array(4))[0]=n.getInt32(),e[1]=n.getInt32(),e[2]=n.getInt32(),e[3]=n.getInt32(),e},n.cipher=function(e,n){return l.aes._updateBlock(e,n,t,!1),r.putInt32(t[0]),r.putInt32(t[1]),r.putInt32(t[2]),r.putInt32(t[3]),r.getBytes()},n.increment=function(e){return++e[3],e},n.md=l.md.sha256;var i=o(),f="undefined"!=typeof process&&process.versions&&process.versions.node,u=null;if("undefined"!=typeof window){var a=window.crypto||window.msCrypto;a&&a.getRandomValues&&(u=function(e){return a.getRandomValues(e)})}if(l.disableNativeCode||!f&&!u){if("undefined"==typeof window||window.document,i.collectInt(+new Date,32),"undefined"!=typeof navigator){var c="";for(var d in navigator)try{"string"==typeof navigator[d]&&(c+=navigator[d])}catch(e){}i.collect(c),c=null}e&&(e().mousemove(function(e){i.collectInt(e.clientX,16),i.collectInt(e.clientY,16)}),e().keypress(function(e){i.collectInt(e.charCode,8)}))}if(l.random)for(var d in i)l.random[d]=i[d];else l.random=i;l.random.createInstance=o}("undefined"!=typeof jQuery?jQuery:null)}var i,f="random";if("function"!=typeof define){if("object"!=typeof module||!module.exports)return"undefined"==typeof forge&&(forge={}),o(forge);var t=!0;define=function(e,n){n(require,module)}}var r=define;define=function(e,n){return i="string"==typeof e?n.slice(2):e.slice(2),t?(delete define,r.apply(null,Array.prototype.slice.call(arguments,0))):(define=r,define.apply(null,Array.prototype.slice.call(arguments,0)))},define(["require","module","./aes","./md","./prng","./util"],function(){(function(r,e){e.exports=function(e){var n=i.map(function(e){return r(e)}).concat(o);if((e=e||{}).defined=e.defined||{},e.defined[f])return e[f];e.defined[f]=!0;for(var t=0;t<n.length;++t)n[t](e);return e[f]}}).apply(null,Array.prototype.slice.call(arguments,0))})}();