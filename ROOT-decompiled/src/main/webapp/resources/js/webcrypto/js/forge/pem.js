/**
 * Javascript implementation of basic PEM (Privacy Enhanced Mail) algorithms.
 *
 * See: RFC 1421.
 *
 * @author Dave Longley
 *
 * Copyright (c) 2013-2014 Digital Bazaar, Inc.
 *
 * A Forge PEM object has the following fields:
 *
 * type: identifies the type of message (eg: "RSA PRIVATE KEY").
 *
 * procType: identifies the type of processing performed on the message,
 *   it has two subfields: version and type, eg: 4,ENCRYPTED.
 *
 * contentDomain: identifies the type of content in the message, typically
 *   only uses the value: "RFC822".
 *
 * dekInfo: identifies the message encryption algorithm and mode and includes
 *   any parameters for the algorithm, it has two subfields: algorithm and
 *   parameters, eg: DES-CBC,F8143EDE5960C597.
 *
 * headers: contains all other PEM encapsulated headers -- where order is
 *   significant (for pairing data like recipient ID + key info).
 *
 * body: the binary-encoded body.
 */
!function(){function o(h){var e=h.pem=h.pem||{};function a(e){for(var r=e.name+": ",n=[],t=function(e,r){return" "+r},o=0;o<e.values.length;++o)n.push(e.values[o].replace(/^(\S+\r\n)/,t));r+=n.join(",")+"\r\n";var a=0,i=-1;for(o=0;o<r.length;++o,++a)if(65<a&&-1!==i){var f=r[i];r=","===f?(++i,r.substr(0,i)+"\r\n "+r.substr(i)):r.substr(0,i)+"\r\n"+f+r.substr(i+1),a=o-i-1,i=-1,++o}else" "!==r[o]&&"\t"!==r[o]&&","!==r[o]||(i=o);return r}e.encode=function(e,r){r=r||{};var n,t="-----BEGIN "+e.type+"-----\r\n";if(e.procType&&(t+=a(n={name:"Proc-Type",values:[String(e.procType.version),e.procType.type]})),e.contentDomain&&(t+=a(n={name:"Content-Domain",values:[e.contentDomain]})),e.dekInfo&&(n={name:"DEK-Info",values:[e.dekInfo.algorithm]},e.dekInfo.parameters&&n.values.push(e.dekInfo.parameters),t+=a(n)),e.headers)for(var o=0;o<e.headers.length;++o)t+=a(e.headers[o]);return e.procType&&(t+="\r\n"),t+=h.util.encode64(e.body,r.maxline||64)+"\r\n",t+="-----END "+e.type+"-----\r\n"},e.decode=function(e){for(var r,n=[],t=/\s*-----BEGIN ([A-Z0-9- ]+)-----\r?\n?([\x21-\x7e\s]+?(?:\r?\n\r?\n))?([:A-Za-z0-9+\/=\s]+?)-----END \1-----/g,o=/([\x21-\x7e]+):\s*([\x21-\x7e\s^:]+)/,a=/\r?\n/;r=t.exec(e);){var i={type:r[1],procType:null,contentDomain:null,dekInfo:null,headers:[],body:h.util.decode64(r[3])};if(n.push(i),r[2]){for(var f=r[2].split(a),s=0;r&&s<f.length;){for(var l=f[s].replace(/\s+$/,""),u=s+1;u<f.length;++u){var p=f[u];if(!/\s/.test(p[0]))break;l+=p,s=u}if(r=l.match(o)){for(var d={name:r[1],values:[]},c=r[2].split(","),m=0;m<c.length;++m)d.values.push(c[m].replace(/^\s+/,""));if(i.procType)if(i.contentDomain||"Content-Domain"!==d.name)if(i.dekInfo||"DEK-Info"!==d.name)i.headers.push(d);else{if(0===d.values.length)throw new Error('Invalid PEM formatted message. The "DEK-Info" header must have at least one subfield.');i.dekInfo={algorithm:c[0],parameters:c[1]||null}}else i.contentDomain=c[0]||"";else{if("Proc-Type"!==d.name)throw new Error('Invalid PEM formatted message. The first encapsulated header must be "Proc-Type".');if(2!==d.values.length)throw new Error('Invalid PEM formatted message. The "Proc-Type" header must have two subfields.');i.procType={version:c[0],type:c[1]}}}++s}if("ENCRYPTED"===i.procType&&!i.dekInfo)throw new Error('Invalid PEM formatted message. The "DEK-Info" header must be present if "Proc-Type" is "ENCRYPTED".')}}if(0===n.length)throw new Error("Invalid PEM formatted message.");return n}}var a,i="pem";if("function"!=typeof define){if("object"!=typeof module||!module.exports)return"undefined"==typeof forge&&(forge={}),o(forge);var n=!0;define=function(e,r){r(require,module)}}var t=define;define=function(e,r){return a="string"==typeof e?r.slice(2):e.slice(2),n?(delete define,t.apply(null,Array.prototype.slice.call(arguments,0))):(define=t,define.apply(null,Array.prototype.slice.call(arguments,0)))},define(["require","module","./util"],function(){(function(t,e){e.exports=function(e){var r=a.map(function(e){return t(e)}).concat(o);if((e=e||{}).defined=e.defined||{},e.defined[i])return e[i];e.defined[i]=!0;for(var n=0;n<r.length;++n)r[n](e);return e[i]}}).apply(null,Array.prototype.slice.call(arguments,0))})}();