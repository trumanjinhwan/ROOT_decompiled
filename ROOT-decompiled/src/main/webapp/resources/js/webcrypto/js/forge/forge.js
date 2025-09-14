/**
 * Node.js module for Forge.
 *
 * @author Dave Longley
 *
 * Copyright 2011-2014 Digital Bazaar, Inc.
 */
!function(){var o,t="forge",f=function(){return"1.1.0.1"};if("function"!=typeof define){if("object"!=typeof module||!module.exports)return"undefined"==typeof forge&&(forge={disableNativeCode:!1}),forge.getVersion||(forge.getVersion=f);var n=!0;define=function(e,r){r(require,module)}}var i=define;define=function(e,r){return o="string"==typeof e?r.slice(2):e.slice(2),n?(delete define,i.apply(null,Array.prototype.slice.call(arguments,0))):(define=i,define.apply(null,Array.prototype.slice.call(arguments,0)))},define(["require","module","./aes","./aesCipherSuites","./asn1","./cipher","./cipherModes","./debug","./des","./hmac","./kem","./log","./md","./mgf1","./pbkdf2","./pem","./pkcs7","./pkcs1","./pkcs12","./pki","./prime","./prng","./pss","./random","./rc2","./seed","./ssh","./task","./tls","./util"],function(){(function(i,e){e.exports=function(e){var r=o.map(function(e){return i(e)});if((e=e||{}).defined=e.defined||{},e.getVersion||(e.getVersion=f),e.defined[t])return e[t];e.defined[t]=!0;for(var n=0;n<r.length;++n)r[n](e);return e},e.exports.disableNativeCode=!1,e.exports(e.exports)}).apply(null,Array.prototype.slice.call(arguments,0))})}();