/**
 * Partial implementation of PKCS#1 v2.2: RSA-OEAP
 *
 * Modified but based on the following MIT and BSD licensed code:
 *
 * https://github.com/kjur/jsjws/blob/master/rsa.js:
 *
 * The 'jsjws'(JSON Web Signature JavaScript Library) License
 *
 * Copyright (c) 2012 Kenji Urushima
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 * http://webrsa.cvs.sourceforge.net/viewvc/webrsa/Client/RSAES-OAEP.js?content-type=text%2Fplain:
 *
 * RSAES-OAEP.js
 * $Id: RSAES-OAEP.js,v 1.1.1.1 2003/03/19 15:37:20 ellispritchard Exp $
 * JavaScript Implementation of PKCS #1 v2.1 RSA CRYPTOGRAPHY STANDARD (RSA Laboratories, June 14, 2002)
 * Copyright (C) Ellis Pritchard, Guardian Unlimited 2003.
 * Contact: ellis@nukinetics.com
 * Distributed under the BSD License.
 *
 * Official documentation: http://www.rsa.com/rsalabs/node.asp?id=2125
 *
 * @author Evan Jones (http://evanjones.ca/)
 * @author Dave Longley
 *
 * Copyright (c) 2013-2014 Digital Bazaar, Inc.
 */
!function(){function g(E){var e=E.pkcs1=E.pkcs1||{};function w(e,t,n){n||(n=E.md.sha1.create());for(var r="",g=Math.ceil(t/n.digestLength),i=0;i<g;++i){var d=String.fromCharCode(i>>24&255,i>>16&255,i>>8&255,255&i);n.start(),n.update(e+d),r+=n.digest().getBytes()}return r.substring(0,t)}function L(e,t,n){n||(n=E.md.sha1.create());for(var r="",g=Math.ceil(t/n.digestLength)-1,i=0;i<g;++i){var d=String.fromCharCode(i>>24&255,i>>16&255,i>>8&255,255&i);n.start(),n.update(e+d),r+=n.digest().getBytes()}var s=t-r.length;for(i=0;i<s;i++)r+="\0";return r.substring(0,t)}e.encode_rsa_oaep=function(e,t,n){var r,g,i,d;"string"==typeof n?(r=n,g=arguments[3]||void 0,i=arguments[4]||void 0):n&&(r=n.label||void 0,g=n.seed||void 0,i=n.md||void 0,n.mgf1&&n.mgf1.md&&(d=n.mgf1.md)),i?i.start():i=E.md.sha1.create(),d||(d=i);var s=Math.ceil(e.n.bitLength()/8),o=s-2*i.digestLength-2;if(t.length>o)throw(c=new Error("RSAES-OAEP input message length is too long.")).length=t.length,c.maxLength=o,c;r||(r=""),i.update(r,"raw");for(var a=i.digest(),h="",l=o-t.length,f=0;f<l;f++)h+="\0";var u=a.getBytes()+h+""+t;if(g){if(g.length!==i.digestLength){var c;throw(c=new Error("Invalid RSAES-OAEP seed. The seed length must match the digest length.")).seedLength=g.length,c.digestLength=i.digestLength,c}}else g=E.random.getBytes(i.digestLength);var v=w(g,s-i.digestLength-1,d),m=E.util.xorBytes(u,v,u.length),p=w(m,i.digestLength,d);return"\0"+E.util.xorBytes(g,p,g.length)+m},e.encode_rsa_oaep_old=function(e,t,n){var r,g,i,d;"string"==typeof n?(r=n,g=arguments[3]||void 0,i=arguments[4]||void 0):n&&(r=n.label||void 0,g=n.seed||void 0,i=n.md||void 0,n.mgf1&&n.mgf1.md&&(d=n.mgf1.md)),i?i.start():i=E.md.sha1.create(),d||(d=i);var s=Math.ceil(e.n.bitLength()/8)-1,o=s-2*i.digestLength-1;if(t.length>o)throw(c=new Error("RSAES-OAEP input message length is too long.")).length=t.length,c.maxLength=o,c;r||(r=""),i.update(r,"raw");for(var a=i.digest(),h="",l=o-t.length,f=0;f<l;f++)h+="\0";var u=a.getBytes()+h+""+t;if(g){if(g.length!==i.digestLength){var c;throw(c=new Error("Invalid RSAES-OAEP seed. The seed length must match the digest length.")).seedLength=g.length,c.digestLength=i.digestLength,c}}else g=E.random.getBytes(i.digestLength);var v=L(g,s-i.digestLength,d),m=E.util.xorBytes(u,v,s-i.digestLength),p=L(m,i.digestLength,d);return E.util.xorBytes(g,p,g.length)+m},e.decode_rsa_oaep=function(e,t,n){var r,g,i;"string"==typeof n?(r=n,g=arguments[3]||void 0):n&&(r=n.label||void 0,g=n.md||void 0,n.mgf1&&n.mgf1.md&&(i=n.mgf1.md));var d=Math.ceil(e.n.bitLength()/8);if(t.length!==d)throw(v=new Error("RSAES-OAEP encoded message length is invalid.")).length=t.length,v.expectedLength=d,v;if(void 0===g?g=E.md.sha1.create():g.start(),i||(i=g),d<2*g.digestLength+2)throw new Error("RSAES-OAEP key is too short for the hash function.");r||(r=""),g.update(r,"raw");for(var s=g.digest().getBytes(),o=t.charAt(0),a=t.substring(1,g.digestLength+1),h=t.substring(1+g.digestLength),l=w(h,g.digestLength,i),f=w(E.util.xorBytes(a,l,a.length),d-g.digestLength-1,i),u=E.util.xorBytes(h,f,h.length),c=u.substring(0,g.digestLength),v="\0"!==o,m=0;m<g.digestLength;++m)v|=s.charAt(m)!==c.charAt(m);for(var p=1,L=g.digestLength,y=g.digestLength;y<u.length;y++){var A=u.charCodeAt(y);v|=A&(p?65534:0),L+=p&=1&A^1}if(v||1!==u.charCodeAt(L))throw new Error("Invalid RSAES-OAEP padding.");return u.substring(L+1)}}var i,d="pkcs1";if("function"!=typeof define){if("object"!=typeof module||!module.exports)return"undefined"==typeof forge&&(forge={}),g(forge);var n=!0;define=function(e,t){t(require,module)}}var r=define;define=function(e,t){return i="string"==typeof e?t.slice(2):e.slice(2),n?(delete define,r.apply(null,Array.prototype.slice.call(arguments,0))):(define=r,define.apply(null,Array.prototype.slice.call(arguments,0)))},define(["require","module","./util","./random","./sha1"],function(){(function(r,e){e.exports=function(e){var t=i.map(function(e){return r(e)}).concat(g);if((e=e||{}).defined=e.defined||{},e.defined[d])return e[d];e.defined[d]=!0;for(var n=0;n<t.length;++n)t[n](e);return e[d]}}).apply(null,Array.prototype.slice.call(arguments,0))})}();