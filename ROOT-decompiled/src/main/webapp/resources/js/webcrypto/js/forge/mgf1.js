/**
 * Javascript implementation of mask generation function MGF1.
 *
 * @author Stefan Siegl
 * @author Dave Longley
 *
 * Copyright (c) 2012 Stefan Siegl <stesie@brokenpipe.de>
 * Copyright (c) 2014 Digital Bazaar, Inc.
 */
!function(){function r(o){o.mgf=o.mgf||{},(o.mgf.mgf1=o.mgf1=o.mgf1||{}).create=function(u){return{generate:function(e,t){for(var n=new o.util.ByteBuffer,f=Math.ceil(t/u.digestLength),r=0;r<f;r++){var i=new o.util.ByteBuffer;i.putInt32(r),u.start(),u.update(e+i.getBytes()),n.putBuffer(u.digest())}return n.truncate(n.length()-t),n.getBytes()}}}}var i,u="mgf1";if("function"!=typeof define){if("object"!=typeof module||!module.exports)return"undefined"==typeof forge&&(forge={}),r(forge);var n=!0;define=function(e,t){t(require,module)}}var f=define;define=function(e,t){return i="string"==typeof e?t.slice(2):e.slice(2),n?(delete define,f.apply(null,Array.prototype.slice.call(arguments,0))):(define=f,define.apply(null,Array.prototype.slice.call(arguments,0)))},define(["require","module","./util"],function(){(function(f,e){e.exports=function(e){var t=i.map(function(e){return f(e)}).concat(r);if((e=e||{}).defined=e.defined||{},e.defined[u])return e[u];e.defined[u]=!0;for(var n=0;n<t.length;++n)t[n](e);return e[u]}}).apply(null,Array.prototype.slice.call(arguments,0))})}();