/**
 * Functions for manipulating web forms.
 *
 * @author David I. Lehn <dlehn@digitalbazaar.com>
 * @author Dave Longley
 * @author Mike Johnson
 *
 * Copyright (c) 2011-2014 Digital Bazaar, Inc. All rights reserved.
 */
!function(a){var e={},r=/(.*?)\[(.*?)\]/g,i=function(i,f,h,l){for(var t=[],e=0;e<f.length;++e){var n=f[e];if(-1!==n.indexOf("[")&&-1===n.indexOf("]")&&e<f.length-1)for(;n+="."+f[++e],e<f.length-1&&-1===f[e].indexOf("]"););t.push(n)}f=t;t=[];a.each(f,function(e,n){t=t.concat(function(e){for(var n,t=[];n=r.exec(e);)0<n[1].length&&t.push(n[1]),2<=n.length&&t.push(n[2]);return 0===t.length&&t.push(e),t}(n))}),f=t,a.each(f,function(e,n){if(l&&0!==n.length&&n in l&&(n=l[n]),0===n.length&&(n=i.length),i[n])e==f.length-1?(a.isArray(i[n])||(i[n]=[i[n]]),i[n].push(h)):i=i[n];else if(e==f.length-1)i[n]=h;else{var t=f[e+1];if(0===t.length)i[n]=[];else{var r=t-0==t&&0<t.length;i[n]=r?[]:{}}i=i[n]}})};e.serialize=function(e,n,t){var r={};return n=n||".",a.each(e.serializeArray(),function(){i(r,this.name.split(n),this.value||"",t)}),r},"undefined"==typeof forge&&(forge={}),forge.form=e}(jQuery);