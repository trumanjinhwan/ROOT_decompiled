/**
 * Javascript implementation of PKCS#12.
 *
 * @author Dave Longley
 * @author Stefan Siegl <stesie@brokenpipe.de>
 *
 * Copyright (c) 2010-2014 Digital Bazaar, Inc.
 * Copyright (c) 2012 Stefan Siegl <stesie@brokenpipe.de>
 *
 * The ASN.1 representation of PKCS#12 is as follows
 * (see ftp://ftp.rsasecurity.com/pub/pkcs/pkcs-12/pkcs-12-tc1.pdf for details)
 *
 * PFX ::= SEQUENCE {
 *   version  INTEGER {v3(3)}(v3,...),
 *   authSafe ContentInfo,
 *   macData  MacData OPTIONAL
 * }
 *
 * MacData ::= SEQUENCE {
 *   mac DigestInfo,
 *   macSalt OCTET STRING,
 *   iterations INTEGER DEFAULT 1
 * }
 * Note: The iterations default is for historical reasons and its use is
 * deprecated. A higher value, like 1024, is recommended.
 *
 * DigestInfo is defined in PKCS#7 as follows:
 *
 * DigestInfo ::= SEQUENCE {
 *   digestAlgorithm DigestAlgorithmIdentifier,
 *   digest Digest
 * }
 *
 * DigestAlgorithmIdentifier ::= AlgorithmIdentifier
 *
 * The AlgorithmIdentifier contains an Object Identifier (OID) and parameters
 * for the algorithm, if any. In the case of SHA1 there is none.
 *
 * AlgorithmIdentifer ::= SEQUENCE {
 *    algorithm OBJECT IDENTIFIER,
 *    parameters ANY DEFINED BY algorithm OPTIONAL
 * }
 *
 * Digest ::= OCTET STRING
 *
 *
 * ContentInfo ::= SEQUENCE {
 *   contentType ContentType,
 *   content     [0] EXPLICIT ANY DEFINED BY contentType OPTIONAL
 * }
 *
 * ContentType ::= OBJECT IDENTIFIER
 *
 * AuthenticatedSafe ::= SEQUENCE OF ContentInfo
 * -- Data if unencrypted
 * -- EncryptedData if password-encrypted
 * -- EnvelopedData if public key-encrypted
 *
 *
 * SafeContents ::= SEQUENCE OF SafeBag
 *
 * SafeBag ::= SEQUENCE {
 *   bagId     BAG-TYPE.&id ({PKCS12BagSet})
 *   bagValue  [0] EXPLICIT BAG-TYPE.&Type({PKCS12BagSet}{@bagId}),
 *   bagAttributes SET OF PKCS12Attribute OPTIONAL
 * }
 *
 * PKCS12Attribute ::= SEQUENCE {
 *   attrId ATTRIBUTE.&id ({PKCS12AttrSet}),
 *   attrValues SET OF ATTRIBUTE.&Type ({PKCS12AttrSet}{@attrId})
 * } -- This type is compatible with the X.500 type ’Attribute’
 *
 * PKCS12AttrSet ATTRIBUTE ::= {
 *   friendlyName | -- from PKCS #9
 *   localKeyId, -- from PKCS #9
 *   ... -- Other attributes are allowed
 * }
 *
 * CertBag ::= SEQUENCE {
 *   certId    BAG-TYPE.&id   ({CertTypes}),
 *   certValue [0] EXPLICIT BAG-TYPE.&Type ({CertTypes}{@certId})
 * }
 *
 * x509Certificate BAG-TYPE ::= {OCTET STRING IDENTIFIED BY {certTypes 1}}
 *   -- DER-encoded X.509 certificate stored in OCTET STRING
 *
 * sdsiCertificate BAG-TYPE ::= {IA5String IDENTIFIED BY {certTypes 2}}
 * -- Base64-encoded SDSI certificate stored in IA5String
 *
 * CertTypes BAG-TYPE ::= {
 *   x509Certificate |
 *   sdsiCertificate,
 *   ... -- For future extensions
 * }
 */
!function(){function s(w){var K=w.asn1,b=w.pki,F=w.pkcs12=w.pkcs12||{},p={name:"ContentInfo",tagClass:K.Class.UNIVERSAL,type:K.Type.SEQUENCE,constructed:!0,value:[{name:"ContentInfo.contentType",tagClass:K.Class.UNIVERSAL,type:K.Type.OID,constructed:!1,capture:"contentType"},{name:"ContentInfo.content",tagClass:K.Class.CONTEXT_SPECIFIC,constructed:!0,captureAsn1:"content"}]},T={name:"PFX",tagClass:K.Class.UNIVERSAL,type:K.Type.SEQUENCE,constructed:!0,value:[{name:"PFX.version",tagClass:K.Class.UNIVERSAL,type:K.Type.INTEGER,constructed:!1,capture:"version"},p,{name:"PFX.macData",tagClass:K.Class.UNIVERSAL,type:K.Type.SEQUENCE,constructed:!0,optional:!0,captureAsn1:"mac",value:[{name:"PFX.macData.mac",tagClass:K.Class.UNIVERSAL,type:K.Type.SEQUENCE,constructed:!0,value:[{name:"PFX.macData.mac.digestAlgorithm",tagClass:K.Class.UNIVERSAL,type:K.Type.SEQUENCE,constructed:!0,value:[{name:"PFX.macData.mac.digestAlgorithm.algorithm",tagClass:K.Class.UNIVERSAL,type:K.Type.OID,constructed:!1,capture:"macAlgorithm"},{name:"PFX.macData.mac.digestAlgorithm.parameters",tagClass:K.Class.UNIVERSAL,captureAsn1:"macAlgorithmParameters"}]},{name:"PFX.macData.mac.digest",tagClass:K.Class.UNIVERSAL,type:K.Type.OCTETSTRING,constructed:!1,capture:"macDigest"}]},{name:"PFX.macData.macSalt",tagClass:K.Class.UNIVERSAL,type:K.Type.OCTETSTRING,constructed:!1,capture:"macSalt"},{name:"PFX.macData.iterations",tagClass:K.Class.UNIVERSAL,type:K.Type.INTEGER,constructed:!1,optional:!0,capture:"macIterations"}]}]},y={name:"SafeBag",tagClass:K.Class.UNIVERSAL,type:K.Type.SEQUENCE,constructed:!0,value:[{name:"SafeBag.bagId",tagClass:K.Class.UNIVERSAL,type:K.Type.OID,constructed:!1,capture:"bagId"},{name:"SafeBag.bagValue",tagClass:K.Class.CONTEXT_SPECIFIC,constructed:!0,captureAsn1:"bagValue"},{name:"SafeBag.bagAttributes",tagClass:K.Class.UNIVERSAL,type:K.Type.SET,constructed:!0,optional:!0,capture:"bagAttributes"}]},l={name:"Attribute",tagClass:K.Class.UNIVERSAL,type:K.Type.SEQUENCE,constructed:!0,value:[{name:"Attribute.attrId",tagClass:K.Class.UNIVERSAL,type:K.Type.OID,constructed:!1,capture:"oid"},{name:"Attribute.attrValues",tagClass:K.Class.UNIVERSAL,type:K.Type.SET,constructed:!0,capture:"values"}]},u={name:"CertBag",tagClass:K.Class.UNIVERSAL,type:K.Type.SEQUENCE,constructed:!0,value:[{name:"CertBag.certId",tagClass:K.Class.UNIVERSAL,type:K.Type.OID,constructed:!1,capture:"certId"},{name:"CertBag.certValue",tagClass:K.Class.CONTEXT_SPECIFIC,constructed:!0,value:[{name:"CertBag.certValue[0]",tagClass:K.Class.UNIVERSAL,type:K.Class.OCTETSTRING,constructed:!1,capture:"cert"}]}]};function I(e,t,a,r){for(var s=[],o=0;o<e.length;o++)for(var n=0;n<e[o].safeBags.length;n++){var c=e[o].safeBags[n];void 0!==r&&c.type!==r||(null!==t?void 0!==c.attributes[t]&&0<=c.attributes[t].indexOf(a)&&s.push(c):s.push(c))}return s}function S(e){if(e.composed||e.constructed){for(var t=w.util.createBuffer(),a=0;a<e.value.length;++a)t.putBytes(e.value[a].value);e.composed=e.constructed=!1,e.value=t.getBytes()}return e}function N(e,t){var a={},r=[];if(!K.validate(e,w.pkcs7.asn1.encryptedDataValidator,a,r))throw(s=new Error("Cannot read EncryptedContentInfo.")).errors=r,s;var s,o=K.derToOid(a.contentType);if(o!==b.oids.data)throw(s=new Error("PKCS#12 EncryptedContentInfo ContentType is not Data.")).oid=o,s;o=K.derToOid(a.encAlgorithm);var n=b.pbe.getCipher(o,a.encParameter,t),c=S(a.encryptedContentAsn1),l=w.util.createBuffer(c.value);if(n.update(l),!n.finish())throw new Error("Failed to decrypt PKCS#12 SafeContents.");return n.output.getBytes()}function f(e,a,t){if(!a&&0===e.length)return[];if((e=K.fromDer(e,a)).tagClass!==K.Class.UNIVERSAL||e.type!==K.Type.SEQUENCE||!0!==e.constructed)throw new Error("PKCS#12 SafeContents expected to be a SEQUENCE OF SafeBag.");for(var r=[],s=0;s<e.value.length;s++){var o=e.value[s],n={},c=[];if(!K.validate(o,y,n,c))throw(d=new Error("Cannot read SafeBag.")).errors=c,d;var l,i,C={type:K.derToOid(n.bagId),attributes:g(n.bagAttributes)};r.push(C);var E=n.bagValue.value[0];switch(C.type){case b.oids.pkcs8ShroudedKeyBag:if(null===(E=b.decryptPrivateKeyInfo(E,t)))throw new Error("Unable to decrypt PKCS#8 ShroudedKeyBag, wrong password?");case b.oids.keyBag:try{C.key=b.privateKeyFromAsn1(E),C.asn1=E}catch(e){C.key=null,C.asn1=E}continue;case b.oids.certBag:l=u,i=function(){if(K.derToOid(n.certId)!==b.oids.x509Certificate){var e=new Error("Unsupported certificate type, only X.509 supported.");throw e.oid=K.derToOid(n.certId),e}var t=K.fromDer(n.cert,a);try{C.cert=b.certificateFromAsn1(t,!0)}catch(e){C.cert=null,C.asn1=t}};break;default:var d;throw(d=new Error("Unsupported PKCS#12 SafeBag type.")).oid=C.type,d}if(void 0!==l&&!K.validate(E,l,n,c))throw(d=new Error("Cannot read PKCS#12 "+l.name)).errors=c,d;i()}return r}function g(e){var t={};if(void 0!==e)for(var a=0;a<e.length;++a){var r={},s=[];if(!K.validate(e[a],l,r,s)){var o=new Error("Cannot read PKCS#12 BagAttribute.");throw o.errors=s,o}var n=K.derToOid(r.oid);if(void 0!==b.oids[n]){t[b.oids[n]]=[];for(var c=0;c<r.values.length;++c)t[b.oids[n]].push(r.values[c].value)}}return t}F.pkcs12FromAsn1=function(e,t,a){"string"==typeof t?(a=t,t=!0):void 0===t&&(t=!0);var r={};if(!K.validate(e,T,r,[]))throw(s=new Error("Cannot read PKCS#12 PFX. ASN.1 object is not an PKCS#12 PFX.")).errors=s;var s,o={version:r.version.charCodeAt(0),safeContents:[],getBags:function(e){var t,a={};return"localKeyId"in e?t=e.localKeyId:"localKeyIdHex"in e&&(t=w.util.hexToBytes(e.localKeyIdHex)),void 0===t&&!("friendlyName"in e)&&"bagType"in e&&(a[e.bagType]=I(o.safeContents,null,null,e.bagType)),void 0!==t&&(a.localKeyId=I(o.safeContents,"localKeyId",t,e.bagType)),"friendlyName"in e&&(a.friendlyName=I(o.safeContents,"friendlyName",e.friendlyName,e.bagType)),a},getBagsByFriendlyName:function(e,t){return I(o.safeContents,"friendlyName",e,t)},getBagsByLocalKeyId:function(e,t){return I(o.safeContents,"localKeyId",e,t)}};if(3!==r.version.charCodeAt(0))throw(s=new Error("PKCS#12 PFX of version other than 3 not supported.")).version=r.version.charCodeAt(0),s;if(K.derToOid(r.contentType)!==b.oids.data)throw(s=new Error("Only PKCS#12 PFX in password integrity mode supported.")).oid=K.derToOid(r.contentType),s;var n=r.content.value[0];if(n.tagClass!==K.Class.UNIVERSAL||n.type!==K.Type.OCTETSTRING)throw new Error("PKCS#12 authSafe content data is not an OCTET STRING.");if(n=S(n),r.mac){var c=null,l=0,i=K.derToOid(r.macAlgorithm);switch(i){case b.oids.sha1:c=w.md.sha1.create(),l=20;break;case b.oids.sha256:c=w.md.sha256.create(),l=32;break;case b.oids.sha384:c=w.md.sha384.create(),l=48;break;case b.oids.sha512:c=w.md.sha512.create(),l=64;break;case b.oids.md5:c=w.md.md5.create(),l=16}if(null===c)throw new Error("PKCS#12 uses unsupported MAC algorithm: "+i);var C=new w.util.ByteBuffer(r.macSalt),E="macIterations"in r?parseInt(w.util.bytesToHex(r.macIterations),16):1,d=F.generateKey(a,C,3,E,l,c),y=w.hmac.create();if(y.start(c,d),y.update(n.value),y.getMac().getBytes()!==r.macDigest)throw new Error("PKCS#12 MAC could not be verified. Invalid password?")}return function(e,t,a,r){if((t=K.fromDer(t,a)).tagClass!==K.Class.UNIVERSAL||t.type!==K.Type.SEQUENCE||!0!==t.constructed)throw new Error("PKCS#12 AuthenticatedSafe expected to be a SEQUENCE OF ContentInfo");for(var s=0;s<t.value.length;s++){var o=t.value[s],n={},c=[];if(!K.validate(o,p,n,c)){var l=new Error("Cannot read ContentInfo.");throw l.errors=c,l}var i={encrypted:!1},C=null,E=n.content.value[0];switch(K.derToOid(n.contentType)){case b.oids.data:if(E.tagClass!==K.Class.UNIVERSAL||E.type!==K.Type.OCTETSTRING)throw new Error("PKCS#12 SafeContents Data is not an OCTET STRING.");C=S(E).value;break;case b.oids.encryptedData:C=N(E,r),i.encrypted=!0;break;default:var l=new Error("Unsupported PKCS#12 contentType.");throw l.contentType=K.derToOid(n.contentType),l}i.safeBags=f(C,a,r),e.safeContents.push(i)}}(o,n.value,t,a),o},F.toPkcs12Asn1=function(e,t,a,r,s,o){(r=r||{}).saltSize=r.saltSize||8,r.count=r.count||2048,r.algorithm=r.algorithm||r.encAlgorithm||"aes128","useMac"in r||(r.useMac=!0),"localKeyId"in r||(r.localKeyId=null),"localKeyId2"in r||(r.localKeyId2=null),"generateLocalKeyId"in r||(r.generateLocalKeyId=!0);var n,c,l=r.localKeyId,i=r.localKeyId2;if(null!==l)l=w.util.hexToBytes(l);else if(r.generateLocalKeyId){if(t)"string"==typeof(C=w.util.isArray(t)?t[0]:t)&&(C=b.certificateFromPem(C)),(V=w.md.sha1.create()).update(K.toDer(b.certificateToAsn1(C)).getBytes()),l=V.digest().getBytes();else l=w.random.getBytes(20)}if(null!==i)i=w.util.hexToBytes(i);else if(r.generateLocalKeyId){var C;if(o)"string"==typeof(C=w.util.isArray(o)?o[0]:o)&&(C=b.certificateFromPem(C)),(V=w.md.sha1.create()).update(K.toDer(b.certificateToAsn1(C)).getBytes()),i=V.digest().getBytes();else i=w.random.getBytes(20)}var E=[];null!==l&&E.push(K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.localKeyId).getBytes()),K.create(K.Class.UNIVERSAL,K.Type.SET,!0,[K.create(K.Class.UNIVERSAL,K.Type.OCTETSTRING,!1,l)])])),"friendlyName"in r&&E.push(K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.friendlyName).getBytes()),K.create(K.Class.UNIVERSAL,K.Type.SET,!0,[K.create(K.Class.UNIVERSAL,K.Type.BMPSTRING,!1,r.friendlyName)])])),0<E.length&&(n=K.create(K.Class.UNIVERSAL,K.Type.SET,!0,E));var d=[];null!==i&&d.push(K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.localKeyId).getBytes()),K.create(K.Class.UNIVERSAL,K.Type.SET,!0,[K.create(K.Class.UNIVERSAL,K.Type.OCTETSTRING,!1,i)])])),"friendlyName2"in r&&d.push(K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.friendlyName).getBytes()),K.create(K.Class.UNIVERSAL,K.Type.SET,!0,[K.create(K.Class.UNIVERSAL,K.Type.BMPSTRING,!1,r.friendlyName2)])])),0<d.length&&(c=K.create(K.Class.UNIVERSAL,K.Type.SET,!0,d));var y=[],p=[];null!==t&&(p=w.util.isArray(t)?t:[t]);for(var T=[],u=0;u<p.length;++u){"string"==typeof(t=p[u])&&(t=b.certificateFromPem(t));var I=0===u?n:void 0,S=b.certificateToAsn1(t),N=K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.certBag).getBytes()),K.create(K.Class.CONTEXT_SPECIFIC,0,!0,[K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.x509Certificate).getBytes()),K.create(K.Class.CONTEXT_SPECIFIC,0,!0,[K.create(K.Class.UNIVERSAL,K.Type.OCTETSTRING,!1,K.toDer(S).getBytes())])])]),I]);T.push(N)}if(o&&s){"string"==typeof o&&(o=b.certificateFromPem(t));I=c,S=b.certificateToAsn1(o),N=K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.certBag).getBytes()),K.create(K.Class.CONTEXT_SPECIFIC,0,!0,[K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.x509Certificate).getBytes()),K.create(K.Class.CONTEXT_SPECIFIC,0,!0,[K.create(K.Class.UNIVERSAL,K.Type.OCTETSTRING,!1,K.toDer(S).getBytes())])])]),I]);T.push(N)}if(0<T.length){var f=K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,T),g=K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.data).getBytes()),K.create(K.Class.CONTEXT_SPECIFIC,0,!0,[K.create(K.Class.UNIVERSAL,K.Type.OCTETSTRING,!1,K.toDer(f).getBytes())])]);y.push(g)}var A=null;if(null!==e){var U=e,m=[A=null===a?K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.keyBag).getBytes()),K.create(K.Class.CONTEXT_SPECIFIC,0,!0,[U]),n]):K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.pkcs8ShroudedKeyBag).getBytes()),K.create(K.Class.CONTEXT_SPECIFIC,0,!0,[b.encryptPrivateKeyInfo(U,a,r)]),n])];if(s&&o){U=s;A=null===a?K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.keyBag).getBytes()),K.create(K.Class.CONTEXT_SPECIFIC,0,!0,[U]),c]):K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.pkcs8ShroudedKeyBag).getBytes()),K.create(K.Class.CONTEXT_SPECIFIC,0,!0,[b.encryptPrivateKeyInfo(U,a,r)]),c]),m.push(A)}var v=K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,m),R=K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.data).getBytes()),K.create(K.Class.CONTEXT_SPECIFIC,0,!0,[K.create(K.Class.UNIVERSAL,K.Type.OCTETSTRING,!1,K.toDer(v).getBytes())])]);y.push(R)}var h,L=K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,y);if(r.useMac){var V=w.md.sha1.create(),B=new w.util.ByteBuffer(w.random.getBytes(r.saltSize)),O=r.count,D=(e=F.generateKey(a,B,3,O,20),w.hmac.create());D.start(V,e),D.update(K.toDer(L).getBytes());var P=D.getMac();h=K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.sha1).getBytes()),K.create(K.Class.UNIVERSAL,K.Type.NULL,!1,"")]),K.create(K.Class.UNIVERSAL,K.Type.OCTETSTRING,!1,P.getBytes())]),K.create(K.Class.UNIVERSAL,K.Type.OCTETSTRING,!1,B.getBytes()),K.create(K.Class.UNIVERSAL,K.Type.INTEGER,!1,K.integerToDer(O).getBytes())])}return K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.INTEGER,!1,K.integerToDer(3).getBytes()),K.create(K.Class.UNIVERSAL,K.Type.SEQUENCE,!0,[K.create(K.Class.UNIVERSAL,K.Type.OID,!1,K.oidToDer(b.oids.data).getBytes()),K.create(K.Class.CONTEXT_SPECIFIC,0,!0,[K.create(K.Class.UNIVERSAL,K.Type.OCTETSTRING,!1,K.toDer(L).getBytes())])]),h])},F.generateKey=w.pbe.generatePkcs12Key}var o,n="pkcs12";if("function"!=typeof define){if("object"!=typeof module||!module.exports)return"undefined"==typeof forge&&(forge={}),s(forge);var a=!0;define=function(e,t){t(require,module)}}var r=define;define=function(e,t){return o="string"==typeof e?t.slice(2):e.slice(2),a?(delete define,r.apply(null,Array.prototype.slice.call(arguments,0))):(define=r,define.apply(null,Array.prototype.slice.call(arguments,0)))},define(["require","module","./asn1","./hmac","./oids","./pkcs7asn1","./pbe","./random","./rsa","./sha1","./util","./x509"],function(){(function(r,e){e.exports=function(e){var t=o.map(function(e){return r(e)}).concat(s);if((e=e||{}).defined=e.defined||{},e.defined[n])return e[n];e.defined[n]=!0;for(var a=0;a<t.length;++a)t[a](e);return e[n]}}).apply(null,Array.prototype.slice.call(arguments,0))})}();