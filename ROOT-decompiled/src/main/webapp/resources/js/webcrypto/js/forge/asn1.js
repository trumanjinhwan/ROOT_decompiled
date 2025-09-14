/**
 * Javascript implementation of Abstract Syntax Notation Number One.
 *
 * @author Dave Longley
 *
 * Copyright (c) 2010-2015 Digital Bazaar, Inc.
 *
 * An API for storing data using the Abstract Syntax Notation Number One
 * format using DER (Distinguished Encoding Rules) encoding. This encoding is
 * commonly used to store data for PKI, i.e. X.509 Certificates, and this
 * implementation exists for that purpose.
 *
 * Abstract Syntax Notation Number One (ASN.1) is used to define the abstract
 * syntax of information without restricting the way the information is encoded
 * for transmission. It provides a standard that allows for open systems
 * communication. ASN.1 defines the syntax of information data and a number of
 * simple data types as well as a notation for describing them and specifying
 * values for them.
 *
 * The RSA algorithm creates public and private keys that are often stored in
 * X.509 or PKCS#X formats -- which use ASN.1 (encoded in DER format). This
 * class provides the most basic functionality required to store and load DSA
 * keys that are encoded according to ASN.1.
 *
 * The most common binary encodings for ASN.1 are BER (Basic Encoding Rules)
 * and DER (Distinguished Encoding Rules). DER is just a subset of BER that
 * has stricter requirements for how data must be encoded.
 *
 * Each ASN.1 structure has a tag (a byte identifying the ASN.1 structure type)
 * and a byte array for the value of this ASN1 structure which may be data or a
 * list of ASN.1 structures.
 *
 * Each ASN.1 structure using BER is (Tag-Length-Value):
 *
 * | byte 0 | bytes X | bytes Y |
 * |--------|---------|----------
 * |  tag   | length  |  value  |
 *
 * ASN.1 allows for tags to be of "High-tag-number form" which allows a tag to
 * be two or more octets, but that is not supported by this class. A tag is
 * only 1 byte. Bits 1-5 give the tag number (ie the data type within a
 * particular 'class'), 6 indicates whether or not the ASN.1 value is
 * constructed from other ASN.1 values, and bits 7 and 8 give the 'class'. If
 * bits 7 and 8 are both zero, the class is UNIVERSAL. If only bit 7 is set,
 * then the class is APPLICATION. If only bit 8 is set, then the class is
 * CONTEXT_SPECIFIC. If both bits 7 and 8 are set, then the class is PRIVATE.
 * The tag numbers for the data types for the class UNIVERSAL are listed below:
 *
 * UNIVERSAL 0 Reserved for use by the encoding rules
 * UNIVERSAL 1 Boolean type
 * UNIVERSAL 2 Integer type
 * UNIVERSAL 3 Bitstring type
 * UNIVERSAL 4 Octetstring type
 * UNIVERSAL 5 Null type
 * UNIVERSAL 6 Object identifier type
 * UNIVERSAL 7 Object descriptor type
 * UNIVERSAL 8 External type and Instance-of type
 * UNIVERSAL 9 Real type
 * UNIVERSAL 10 Enumerated type
 * UNIVERSAL 11 Embedded-pdv type
 * UNIVERSAL 12 UTF8String type
 * UNIVERSAL 13 Relative object identifier type
 * UNIVERSAL 14-15 Reserved for future editions
 * UNIVERSAL 16 Sequence and Sequence-of types
 * UNIVERSAL 17 Set and Set-of types
 * UNIVERSAL 18-22, 25-30 Character string types
 * UNIVERSAL 23-24 Time types
 *
 * The length of an ASN.1 structure is specified after the tag identifier.
 * There is a definite form and an indefinite form. The indefinite form may
 * be used if the encoding is constructed and not all immediately available.
 * The indefinite form is encoded using a length byte with only the 8th bit
 * set. The end of the constructed object is marked using end-of-contents
 * octets (two zero bytes).
 *
 * The definite form looks like this:
 *
 * The length may take up 1 or more bytes, it depends on the length of the
 * value of the ASN.1 structure. DER encoding requires that if the ASN.1
 * structure has a value that has a length greater than 127, more than 1 byte
 * will be used to store its length, otherwise just one byte will be used.
 * This is strict.
 *
 * In the case that the length of the ASN.1 value is less than 127, 1 octet
 * (byte) is used to store the "short form" length. The 8th bit has a value of
 * 0 indicating the length is "short form" and not "long form" and bits 7-1
 * give the length of the data. (The 8th bit is the left-most, most significant
 * bit: also known as big endian or network format).
 *
 * In the case that the length of the ASN.1 value is greater than 127, 2 to
 * 127 octets (bytes) are used to store the "long form" length. The first
 * byte's 8th bit is set to 1 to indicate the length is "long form." Bits 7-1
 * give the number of additional octets. All following octets are in base 256
 * with the most significant digit first (typical big-endian binary unsigned
 * integer storage). So, for instance, if the length of a value was 257, the
 * first byte would be set to:
 *
 * 10000010 = 130 = 0x82.
 *
 * This indicates there are 2 octets (base 256) for the length. The second and
 * third bytes (the octets just mentioned) would store the length in base 256:
 *
 * octet 2: 00000001 = 1 * 256^1 = 256
 * octet 3: 00000001 = 1 * 256^0 = 1
 * total = 257
 *
 * The algorithm for converting a js integer value of 257 to base-256 is:
 *
 * var value = 257;
 * var bytes = [];
 * bytes[0] = (value >>> 8) & 0xFF; // most significant byte first
 * bytes[1] = value & 0xFF;        // least significant byte last
 *
 * On the ASN.1 UNIVERSAL Object Identifier (OID) type:
 *
 * An OID can be written like: "value1.value2.value3...valueN"
 *
 * The DER encoding rules:
 *
 * The first byte has the value 40 * value1 + value2.
 * The following bytes, if any, encode the remaining values. Each value is
 * encoded in base 128, most significant digit first (big endian), with as
 * few digits as possible, and the most significant bit of each byte set
 * to 1 except the last in each value's encoding. For example: Given the
 * OID "1.2.840.113549", its DER encoding is (remember each byte except the
 * last one in each encoding is OR'd with 0x80):
 *
 * byte 1: 40 * 1 + 2 = 42 = 0x2A.
 * bytes 2-3: 128 * 6 + 72 = 840 = 6 72 = 6 72 = 0x0648 = 0x8648
 * bytes 4-6: 16384 * 6 + 128 * 119 + 13 = 6 119 13 = 0x06770D = 0x86F70D
 *
 * The final value is: 0x2A864886F70D.
 * The full OID (including ASN.1 tag and length of 6 bytes) is:
 * 0x06062A864886F70D
 */
!function(){function n(g){var y=g.asn1=g.asn1||{};y.Class={UNIVERSAL:0,APPLICATION:64,CONTEXT_SPECIFIC:128,PRIVATE:192},y.Type={NONE:0,BOOLEAN:1,INTEGER:2,BITSTRING:3,OCTETSTRING:4,NULL:5,OID:6,ODESC:7,EXTERNAL:8,REAL:9,ENUMERATED:10,EMBEDDED:11,UTF8:12,ROID:13,SEQUENCE:16,SET:17,PRINTABLESTRING:19,IA5STRING:22,UTCTIME:23,GENERALIZEDTIME:24,BMPSTRING:30},y.create=function(e,t,r,a){if(g.util.isArray(a)){for(var n=[],s=0;s<a.length;++s)void 0!==a[s]&&n.push(a[s]);a=n}return{tagClass:e,type:t,constructed:r,composed:r||g.util.isArray(a),value:a}};var v=y.getBerValueLength=function(e){var t=e.getByte();if(128!==t)return 128&t?e.getInt((127&t)<<3):t};y.fromDer=function(e,t){if(void 0===t&&(t=!0),"string"==typeof e&&(e=g.util.createBuffer(e)),e.length()<2)throw(i=new Error("Too few bytes to parse DER.")).bytes=e.length(),i;var r,a=e.getByte(),n=192&a,s=31&a,u=v(e);if(e.length()<u){var i;if(t)throw(i=new Error("Too few bytes to read ASN.1 value.")).detail=e.length()+" < "+u,i;u=e.length()}var l=32==(32&a),o=l;if(!o&&n===y.Class.UNIVERSAL&&s===y.Type.BITSTRING&&1<u){var p=e.read;if(0===e.getByte()){var f=192&(a=e.getByte());if(f===y.Class.UNIVERSAL||f===y.Class.CONTEXT_SPECIFIC)try{(o=v(e)===u-(e.read-p))&&(++p,--u)}catch(e){}}e.read=p}if(o)if(r=[],void 0===u)for(;;){if(e.bytes(2)===String.fromCharCode(0,0)){e.getBytes(2);break}r.push(y.fromDer(e,t))}else for(var c=e.length();0<u;)r.push(y.fromDer(e,t)),u-=c-e.length(),c=e.length();else{if(void 0===u){if(t)throw new Error("Non-constructed ASN.1 object of indefinite length.");u=e.length()}if(s===y.Type.BMPSTRING){r="";for(var T=0;T<u;T+=2)r+=String.fromCharCode(e.getInt16())}else r=e.getBytes(u)}return y.create(n,s,l,r)},y.toDer=function(e){var t=g.util.createBuffer(),r=e.tagClass|e.type,a=g.util.createBuffer();if(e.composed){e.constructed?r|=32:a.putByte(0);for(var n=0;n<e.value.length;++n)void 0!==e.value[n]&&a.putBuffer(y.toDer(e.value[n]))}else if(e.type===y.Type.BMPSTRING)for(n=0;n<e.value.length;++n)a.putInt16(e.value.charCodeAt(n));else a.putBytes(e.value);if(t.putByte(r),a.length()<=127)t.putByte(127&a.length());else{for(var s=a.length(),u="";u+=String.fromCharCode(255&s),0<(s>>>=8););t.putByte(128|u.length);for(n=u.length-1;0<=n;--n)t.putByte(u.charCodeAt(n))}return t.putBuffer(a),t},y.oidToDer=function(e){var t,r,a,n,s=e.split("."),u=g.util.createBuffer();u.putByte(40*parseInt(s[0],10)+parseInt(s[1],10));for(var i=2;i<s.length;++i){for(t=!0,r=[],a=parseInt(s[i],10);n=127&a,a>>>=7,t||(n|=128),r.push(n),t=!1,0<a;);for(var l=r.length-1;0<=l;--l)u.putByte(r[l])}return u},y.derToOid=function(e){var t;"string"==typeof e&&(e=g.util.createBuffer(e));var r=e.getByte();t=Math.floor(r/40)+"."+r%40;for(var a=0;0<e.length();)a<<=7,128&(r=e.getByte())?a+=127&r:(t+="."+(a+r),a=0);return t},y.utcTimeToDate=function(e){var t=new Date,r=parseInt(e.substr(0,2),10);r=50<=r?1900+r:2e3+r;var a=parseInt(e.substr(2,2),10)-1,n=parseInt(e.substr(4,2),10),s=parseInt(e.substr(6,2),10),u=parseInt(e.substr(8,2),10),i=0;if(11<e.length){var l=e.charAt(10),o=10;"+"!==l&&"-"!==l&&(i=parseInt(e.substr(10,2),10),o+=2)}if(t.setUTCFullYear(r,a,n),t.setUTCHours(s,u,i,0),o&&("+"===(l=e.charAt(o))||"-"===l)){var p=60*parseInt(e.substr(o+1,2),10)+parseInt(e.substr(o+4,2),10);p*=6e4,"+"===l?t.setTime(+t-p):t.setTime(+t+p)}return t},y.generalizedTimeToDate=function(e){var t=new Date,r=parseInt(e.substr(0,4),10),a=parseInt(e.substr(4,2),10)-1,n=parseInt(e.substr(6,2),10),s=parseInt(e.substr(8,2),10),u=parseInt(e.substr(10,2),10),i=parseInt(e.substr(12,2),10),l=0,o=0,p=!1;"Z"===e.charAt(e.length-1)&&(p=!0);var f=e.length-5,c=e.charAt(f);"+"!==c&&"-"!==c||(o=60*parseInt(e.substr(f+1,2),10)+parseInt(e.substr(f+4,2),10),o*=6e4,"+"===c&&(o*=-1),p=!0);return"."===e.charAt(14)&&(l=1e3*parseFloat(e.substr(14),10)),p?(t.setUTCFullYear(r,a,n),t.setUTCHours(s,u,i,l),t.setTime(+t+o)):(t.setFullYear(r,a,n),t.setHours(s,u,i,l)),t},y.dateToUtcTime=function(e){if("string"==typeof e)return e;var t="",r=[];r.push((""+e.getUTCFullYear()).substr(2)),r.push(""+(e.getUTCMonth()+1)),r.push(""+e.getUTCDate()),r.push(""+e.getUTCHours()),r.push(""+e.getUTCMinutes()),r.push(""+e.getUTCSeconds());for(var a=0;a<r.length;++a)r[a].length<2&&(t+="0"),t+=r[a];return t+="Z"},y.dateToGeneralizedTime=function(e){if("string"==typeof e)return e;var t="",r=[];r.push(""+e.getUTCFullYear()),r.push(""+(e.getUTCMonth()+1)),r.push(""+e.getUTCDate()),r.push(""+e.getUTCHours()),r.push(""+e.getUTCMinutes()),r.push(""+e.getUTCSeconds());for(var a=0;a<r.length;++a)r[a].length<2&&(t+="0"),t+=r[a];return t+="Z"},y.integerToDer=function(e){var t=g.util.createBuffer();if(-128<=e&&e<128)return t.putSignedInt(e,8);if(-32768<=e&&e<32768)return t.putSignedInt(e,16);if(-8388608<=e&&e<8388608)return t.putSignedInt(e,24);if(-2147483648<=e&&e<2147483648)return t.putSignedInt(e,32);var r=new Error("Integer too large; max is 32-bits.");throw r.integer=e,r},y.derToInteger=function(e){"string"==typeof e&&(e=g.util.createBuffer(e));var t=8*e.length();if(32<t)throw new Error("Integer too large; max is 32-bits.");return e.getSignedInt(t)},y.validate=function(e,t,r,a){var n=!1;if(e.tagClass!==t.tagClass&&void 0!==t.tagClass||e.type!==t.type&&void 0!==t.type)a&&(e.tagClass!==t.tagClass&&a.push("["+t.name+'] Expected tag class "'+t.tagClass+'", got "'+e.tagClass+'"'),e.type!==t.type&&a.push("["+t.name+'] Expected type "'+t.type+'", got "'+e.type+'"'));else if(e.constructed===t.constructed||void 0===t.constructed){if(n=!0,t.value&&g.util.isArray(t.value))for(var s=0,u=0;n&&u<t.value.length;++u)n=t.value[u].optional||!1,e.value[s]&&((n=y.validate(e.value[s],t.value[u],r,a))?++s:t.value[u].optional&&(n=!0)),!n&&a&&a.push("["+t.name+'] Tag class "'+t.tagClass+'", type "'+t.type+'" expected value length "'+t.value.length+'", got "'+e.value.length+'"');n&&r&&(t.capture&&(r[t.capture]=e.value),t.captureAsn1&&(r[t.captureAsn1]=e))}else a&&a.push("["+t.name+'] Expected constructed "'+t.constructed+'", got "'+e.constructed+'"');return n};var o=/[^\\u0000-\\u00ff]/;y.prettyPrint=function(t,e,r){var a="";r=r||2,0<(e=e||0)&&(a+="\n");for(var n="",s=0;s<e*r;++s)n+=" ";switch(a+=n+"Tag: ",t.tagClass){case y.Class.UNIVERSAL:a+="Universal:";break;case y.Class.APPLICATION:a+="Application:";break;case y.Class.CONTEXT_SPECIFIC:a+="Context-Specific:";break;case y.Class.PRIVATE:a+="Private:"}if(t.tagClass===y.Class.UNIVERSAL)switch(a+=t.type,t.type){case y.Type.NONE:a+=" (None)";break;case y.Type.BOOLEAN:a+=" (Boolean)";break;case y.Type.BITSTRING:a+=" (Bit string)";break;case y.Type.INTEGER:a+=" (Integer)";break;case y.Type.OCTETSTRING:a+=" (Octet string)";break;case y.Type.NULL:a+=" (Null)";break;case y.Type.OID:a+=" (Object Identifier)";break;case y.Type.ODESC:a+=" (Object Descriptor)";break;case y.Type.EXTERNAL:a+=" (External or Instance of)";break;case y.Type.REAL:a+=" (Real)";break;case y.Type.ENUMERATED:a+=" (Enumerated)";break;case y.Type.EMBEDDED:a+=" (Embedded PDV)";break;case y.Type.UTF8:a+=" (UTF8)";break;case y.Type.ROID:a+=" (Relative Object Identifier)";break;case y.Type.SEQUENCE:a+=" (Sequence)";break;case y.Type.SET:a+=" (Set)";break;case y.Type.PRINTABLESTRING:a+=" (Printable String)";break;case y.Type.IA5String:a+=" (IA5String (ASCII))";break;case y.Type.UTCTIME:a+=" (UTC time)";break;case y.Type.GENERALIZEDTIME:a+=" (Generalized time)";break;case y.Type.BMPSTRING:a+=" (BMP String)"}else a+=t.type;if(a+="\n",a+=n+"Constructed: "+t.constructed+"\n",t.composed){var u=0,i="";for(s=0;s<t.value.length;++s)void 0!==t.value[s]&&(u+=1,i+=y.prettyPrint(t.value[s],e+1,r),s+1<t.value.length&&(i+=","));a+=n+"Sub values: "+u+i}else{if(a+=n+"Value: ",t.type===y.Type.OID){var l=y.derToOid(t.value);a+=l,g.pki&&g.pki.oids&&l in g.pki.oids&&(a+=" ("+g.pki.oids[l]+") ")}if(t.type===y.Type.INTEGER)try{a+=y.derToInteger(t.value)}catch(e){a+="0x"+g.util.bytesToHex(t.value)}else t.type===y.Type.OCTETSTRING?(o.test(t.value)||(a+="("+t.value+") "),a+="0x"+g.util.bytesToHex(t.value)):t.type===y.Type.UTF8?a+=g.util.decodeUtf8(t.value):t.type===y.Type.PRINTABLESTRING||t.type===y.Type.IA5String?a+=t.value:o.test(t.value)?a+="0x"+g.util.bytesToHex(t.value):0===t.value.length?a+="[null]":a+=t.value}return a}}var s,u="asn1";if("function"!=typeof define){if("object"!=typeof module||!module.exports)return"undefined"==typeof forge&&(forge={}),n(forge);var r=!0;define=function(e,t){t(require,module)}}var a=define;define=function(e,t){return s="string"==typeof e?t.slice(2):e.slice(2),r?(delete define,a.apply(null,Array.prototype.slice.call(arguments,0))):(define=a,define.apply(null,Array.prototype.slice.call(arguments,0)))},define(["require","module","./util","./oids"],function(){(function(a,e){e.exports=function(e){var t=s.map(function(e){return a(e)}).concat(n);if((e=e||{}).defined=e.defined||{},e.defined[u])return e[u];e.defined[u]=!0;for(var r=0;r<t.length;++r)t[r](e);return e[u]}}).apply(null,Array.prototype.slice.call(arguments,0))})}();