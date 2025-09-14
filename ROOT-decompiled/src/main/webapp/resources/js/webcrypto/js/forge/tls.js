/**
 * A Javascript implementation of Transport Layer Security (TLS).
 *
 * @author Dave Longley
 *
 * Copyright (c) 2009-2014 Digital Bazaar, Inc.
 *
 * The TLS Handshake Protocol involves the following steps:
 *
 * - Exchange hello messages to agree on algorithms, exchange random values,
 * and check for session resumption.
 *
 * - Exchange the necessary cryptographic parameters to allow the client and
 * server to agree on a premaster secret.
 *
 * - Exchange certificates and cryptographic information to allow the client
 * and server to authenticate themselves.
 *
 * - Generate a master secret from the premaster secret and exchanged random
 * values.
 *
 * - Provide security parameters to the record layer.
 *
 * - Allow the client and server to verify that their peer has calculated the
 * same security parameters and that the handshake occurred without tampering
 * by an attacker.
 *
 * Up to 4 different messages may be sent during a key exchange. The server
 * certificate, the server key exchange, the client certificate, and the
 * client key exchange.
 *
 * A typical handshake (from the client's perspective).
 *
 * 1. Client sends ClientHello.
 * 2. Client receives ServerHello.
 * 3. Client receives optional Certificate.
 * 4. Client receives optional ServerKeyExchange.
 * 5. Client receives ServerHelloDone.
 * 6. Client sends optional Certificate.
 * 7. Client sends ClientKeyExchange.
 * 8. Client sends optional CertificateVerify.
 * 9. Client sends ChangeCipherSpec.
 * 10. Client sends Finished.
 * 11. Client receives ChangeCipherSpec.
 * 12. Client receives Finished.
 * 13. Client sends/receives application data.
 *
 * To reuse an existing session:
 *
 * 1. Client sends ClientHello with session ID for reuse.
 * 2. Client receives ServerHello with same session ID if reusing.
 * 3. Client receives ChangeCipherSpec message if reusing.
 * 4. Client receives Finished.
 * 5. Client sends ChangeCipherSpec.
 * 6. Client sends Finished.
 *
 * Note: Client ignores HelloRequest if in the middle of a handshake.
 *
 * Record Layer:
 *
 * The record layer fragments information blocks into TLSPlaintext records
 * carrying data in chunks of 2^14 bytes or less. Client message boundaries are
 * not preserved in the record layer (i.e., multiple client messages of the
 * same ContentType MAY be coalesced into a single TLSPlaintext record, or a
 * single message MAY be fragmented across several records).
 *
 * struct {
 *   uint8 major;
 *   uint8 minor;
 * } ProtocolVersion;
 *
 * struct {
 *   ContentType type;
 *   ProtocolVersion version;
 *   uint16 length;
 *   opaque fragment[TLSPlaintext.length];
 * } TLSPlaintext;
 *
 * type:
 *   The higher-level protocol used to process the enclosed fragment.
 *
 * version:
 *   The version of the protocol being employed. TLS Version 1.2 uses version
 *   {3, 3}. TLS Version 1.0 uses version {3, 1}. Note that a client that
 *   supports multiple versions of TLS may not know what version will be
 *   employed before it receives the ServerHello.
 *
 * length:
 *   The length (in bytes) of the following TLSPlaintext.fragment. The length
 *   MUST NOT exceed 2^14 = 16384 bytes.
 *
 * fragment:
 *   The application data. This data is transparent and treated as an
 *   independent block to be dealt with by the higher-level protocol specified
 *   by the type field.
 *
 * Implementations MUST NOT send zero-length fragments of Handshake, Alert, or
 * ChangeCipherSpec content types. Zero-length fragments of Application data
 * MAY be sent as they are potentially useful as a traffic analysis
 * countermeasure.
 *
 * Note: Data of different TLS record layer content types MAY be interleaved.
 * Application data is generally of lower precedence for transmission than
 * other content types. However, records MUST be delivered to the network in
 * the same order as they are protected by the record layer. Recipients MUST
 * receive and process interleaved application layer traffic during handshakes
 * subsequent to the first one on a connection.
 *
 * struct {
 *   ContentType type;       // same as TLSPlaintext.type
 *   ProtocolVersion version;// same as TLSPlaintext.version
 *   uint16 length;
 *   opaque fragment[TLSCompressed.length];
 * } TLSCompressed;
 *
 * length:
 *   The length (in bytes) of the following TLSCompressed.fragment.
 *   The length MUST NOT exceed 2^14 + 1024.
 *
 * fragment:
 *   The compressed form of TLSPlaintext.fragment.
 *
 * Note: A CompressionMethod.null operation is an identity operation; no fields
 * are altered. In this implementation, since no compression is supported,
 * uncompressed records are always the same as compressed records.
 *
 * Encryption Information:
 *
 * The encryption and MAC functions translate a TLSCompressed structure into a
 * TLSCiphertext. The decryption functions reverse the process. The MAC of the
 * record also includes a sequence number so that missing, extra, or repeated
 * messages are detectable.
 *
 * struct {
 *   ContentType type;
 *   ProtocolVersion version;
 *   uint16 length;
 *   select (SecurityParameters.cipher_type) {
 *     case stream: GenericStreamCipher;
 *     case block:  GenericBlockCipher;
 *     case aead:   GenericAEADCipher;
 *   } fragment;
 * } TLSCiphertext;
 *
 * type:
 *   The type field is identical to TLSCompressed.type.
 *
 * version:
 *   The version field is identical to TLSCompressed.version.
 *
 * length:
 *   The length (in bytes) of the following TLSCiphertext.fragment.
 *   The length MUST NOT exceed 2^14 + 2048.
 *
 * fragment:
 *   The encrypted form of TLSCompressed.fragment, with the MAC.
 *
 * Note: Only CBC Block Ciphers are supported by this implementation.
 *
 * The TLSCompressed.fragment structures are converted to/from block
 * TLSCiphertext.fragment structures.
 *
 * struct {
 *   opaque IV[SecurityParameters.record_iv_length];
 *   block-ciphered struct {
 *     opaque content[TLSCompressed.length];
 *     opaque MAC[SecurityParameters.mac_length];
 *     uint8 padding[GenericBlockCipher.padding_length];
 *     uint8 padding_length;
 *   };
 * } GenericBlockCipher;
 *
 * The MAC is generated as described in Section 6.2.3.1.
 *
 * IV:
 *   The Initialization Vector (IV) SHOULD be chosen at random, and MUST be
 *   unpredictable. Note that in versions of TLS prior to 1.1, there was no
 *   IV field, and the last ciphertext block of the previous record (the "CBC
 *   residue") was used as the IV. This was changed to prevent the attacks
 *   described in [CBCATT]. For block ciphers, the IV length is of length
 *   SecurityParameters.record_iv_length, which is equal to the
 *   SecurityParameters.block_size.
 *
 * padding:
 *   Padding that is added to force the length of the plaintext to be an
 *   integral multiple of the block cipher's block length. The padding MAY be
 *   any length up to 255 bytes, as long as it results in the
 *   TLSCiphertext.length being an integral multiple of the block length.
 *   Lengths longer than necessary might be desirable to frustrate attacks on
 *   a protocol that are based on analysis of the lengths of exchanged
 *   messages. Each uint8 in the padding data vector MUST be filled with the
 *   padding length value. The receiver MUST check this padding and MUST use
 *   the bad_record_mac alert to indicate padding errors.
 *
 * padding_length:
 *   The padding length MUST be such that the total size of the
 *   GenericBlockCipher structure is a multiple of the cipher's block length.
 *   Legal values range from zero to 255, inclusive. This length specifies the
 *   length of the padding field exclusive of the padding_length field itself.
 *
 * The encrypted data length (TLSCiphertext.length) is one more than the sum of
 * SecurityParameters.block_length, TLSCompressed.length,
 * SecurityParameters.mac_length, and padding_length.
 *
 * Example: If the block length is 8 bytes, the content length
 * (TLSCompressed.length) is 61 bytes, and the MAC length is 20 bytes, then the
 * length before padding is 82 bytes (this does not include the IV. Thus, the
 * padding length modulo 8 must be equal to 6 in order to make the total length
 * an even multiple of 8 bytes (the block length). The padding length can be
 * 6, 14, 22, and so on, through 254. If the padding length were the minimum
 * necessary, 6, the padding would be 6 bytes, each containing the value 6.
 * Thus, the last 8 octets of the GenericBlockCipher before block encryption
 * would be xx 06 06 06 06 06 06 06, where xx is the last octet of the MAC.
 *
 * Note: With block ciphers in CBC mode (Cipher Block Chaining), it is critical
 * that the entire plaintext of the record be known before any ciphertext is
 * transmitted. Otherwise, it is possible for the attacker to mount the attack
 * described in [CBCATT].
 *
 * Implementation note: Canvel et al. [CBCTIME] have demonstrated a timing
 * attack on CBC padding based on the time required to compute the MAC. In
 * order to defend against this attack, implementations MUST ensure that
 * record processing time is essentially the same whether or not the padding
 * is correct. In general, the best way to do this is to compute the MAC even
 * if the padding is incorrect, and only then reject the packet. For instance,
 * if the pad appears to be incorrect, the implementation might assume a
 * zero-length pad and then compute the MAC. This leaves a small timing
 * channel, since MAC performance depends, to some extent, on the size of the
 * data fragment, but it is not believed to be large enough to be exploitable,
 * due to the large block size of existing MACs and the small size of the
 * timing signal.
 */
!function(){function i(g){var l=function(e,t,r,n){var i=g.util.createBuffer(),a=e.length>>1,s=a+(1&e.length),o=e.substr(0,s),c=e.substr(a,s),l=g.util.createBuffer(),u=g.hmac.create();r=t+r;var p=Math.ceil(n/16),d=Math.ceil(n/20);u.start("MD5",o);var f=g.util.createBuffer();l.putBytes(r);for(var h=0;h<p;++h)u.start(null,null),u.update(l.getBytes()),l.putBuffer(u.digest()),u.start(null,null),u.update(l.bytes()+r),f.putBuffer(u.digest());u.start("SHA1",c);var v=g.util.createBuffer();l.clear(),l.putBytes(r);for(h=0;h<d;++h)u.start(null,null),u.update(l.getBytes()),l.putBuffer(u.digest()),u.start(null,null),u.update(l.bytes()+r),v.putBuffer(u.digest());return i.putBytes(g.util.xorBytes(f.getBytes(),v.getBytes(),n)),i},a=function(e,t,r){var n=!1;try{var i=e.deflate(t.fragment.getBytes());t.fragment=g.util.createBuffer(i),t.length=i.length,n=!0}catch(e){}return n},s=function(e,t,r){var n=!1;try{var i=e.inflate(t.fragment.getBytes());t.fragment=g.util.createBuffer(i),t.length=i.length,n=!0}catch(e){}return n},d=function(e,t){var r=0;switch(t){case 1:r=e.getByte();break;case 2:r=e.getInt16();break;case 3:r=e.getInt24();break;case 4:r=e.getInt32()}return g.util.createBuffer(e.getBytes(r))},v=function(e,t,r){e.putInt(r.length(),t<<3),e.putBuffer(r)},y={Versions:{TLS_1_0:{major:3,minor:1},TLS_1_1:{major:3,minor:2},TLS_1_2:{major:3,minor:3}}};y.SupportedVersions=[y.Versions.TLS_1_1,y.Versions.TLS_1_0],y.Version=y.SupportedVersions[0],y.MaxFragment=15360,y.ConnectionEnd={server:0,client:1},y.PRFAlgorithm={tls_prf_sha256:0},y.BulkCipherAlgorithm={none:null,rc4:0,des3:1,aes:2},y.CipherType={stream:0,block:1,aead:2},y.MACAlgorithm={none:null,hmac_md5:0,hmac_sha1:1,hmac_sha256:2,hmac_sha384:3,hmac_sha512:4},y.CompressionMethod={none:0,deflate:1},y.ContentType={change_cipher_spec:20,alert:21,handshake:22,application_data:23,heartbeat:24},y.HandshakeType={hello_request:0,client_hello:1,server_hello:2,certificate:11,server_key_exchange:12,certificate_request:13,server_hello_done:14,certificate_verify:15,client_key_exchange:16,finished:20},y.Alert={},y.Alert.Level={warning:1,fatal:2},y.Alert.Description={close_notify:0,unexpected_message:10,bad_record_mac:20,decryption_failed:21,record_overflow:22,decompression_failure:30,handshake_failure:40,bad_certificate:42,unsupported_certificate:43,certificate_revoked:44,certificate_expired:45,certificate_unknown:46,illegal_parameter:47,unknown_ca:48,access_denied:49,decode_error:50,decrypt_error:51,export_restriction:60,protocol_version:70,insufficient_security:71,internal_error:80,user_canceled:90,no_renegotiation:100},y.HeartbeatMessageType={heartbeat_request:1,heartbeat_response:2},y.CipherSuites={},y.getCipherSuite=function(e){var t=null;for(var r in y.CipherSuites){var n=y.CipherSuites[r];if(n.id[0]===e.charCodeAt(0)&&n.id[1]===e.charCodeAt(1)){t=n;break}}return t},y.handleUnexpected=function(e,t){!e.open&&e.entity===y.ConnectionEnd.client||e.error(e,{message:"Unexpected message. Received TLS record out of order.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.unexpected_message}})},y.handleHelloRequest=function(e,t,r){!e.handshaking&&0<e.handshakes&&(y.queue(e,y.createAlert(e,{level:y.Alert.Level.warning,description:y.Alert.Description.no_renegotiation})),y.flush(e)),e.process()},y.parseHelloMessage=function(e,t,r){var n=null,i=e.entity===y.ConnectionEnd.client;if(r<38)e.error(e,{message:i?"Invalid ServerHello message. Message too short.":"Invalid ClientHello message. Message too short.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.illegal_parameter}});else{var a=t.fragment,s=a.length();if(n={version:{major:a.getByte(),minor:a.getByte()},random:g.util.createBuffer(a.getBytes(32)),session_id:d(a,1),extensions:[]},i?(n.cipher_suite=a.getBytes(2),n.compression_method=a.getByte()):(n.cipher_suites=d(a,2),n.compression_methods=d(a,1)),0<(s=r-(s-a.length()))){for(var o=d(a,2);0<o.length();)n.extensions.push({type:[o.getByte(),o.getByte()],data:d(o,2)});if(!i)for(var c=0;c<n.extensions.length;++c){var l=n.extensions[c];if(0===l.type[0]&&0===l.type[1])for(var u=d(l.data,2);0<u.length();){if(0!==u.getByte())break;e.session.extensions.server_name.serverNameList.push(d(u,2).getBytes())}}}if(e.session.version&&(n.version.major!==e.session.version.major||n.version.minor!==e.session.version.minor))return e.error(e,{message:"TLS version change is disallowed during renegotiation.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.protocol_version}});if(i)e.session.cipherSuite=y.getCipherSuite(n.cipher_suite);else for(var p=g.util.createBuffer(n.cipher_suites.bytes());0<p.length()&&(e.session.cipherSuite=y.getCipherSuite(p.getBytes(2)),null===e.session.cipherSuite););if(null===e.session.cipherSuite)return e.error(e,{message:"No cipher suites in common.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.handshake_failure},cipherSuite:g.util.bytesToHex(n.cipher_suite)});e.session.compressionMethod=i?n.compression_method:y.CompressionMethod.none}return n},y.createSecurityParameters=function(e,t){var r=e.entity===y.ConnectionEnd.client,n=t.random.bytes(),i=r?e.session.sp.client_random:n,a=r?n:y.createRandom().getBytes();e.session.sp={entity:e.entity,prf_algorithm:y.PRFAlgorithm.tls_prf_sha256,bulk_cipher_algorithm:null,cipher_type:null,enc_key_length:null,block_length:null,fixed_iv_length:null,record_iv_length:null,mac_algorithm:null,mac_length:null,mac_key_length:null,compression_algorithm:e.session.compressionMethod,pre_master_secret:null,master_secret:null,client_random:i,server_random:a}},y.handleServerHello=function(e,t,r){var n=y.parseHelloMessage(e,t,r);if(!e.fail){if(!(n.version.minor<=e.version.minor))return e.error(e,{message:"Incompatible TLS version.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.protocol_version}});e.version.minor=n.version.minor,e.session.version=e.version;var i=n.session_id.bytes();0<i.length&&i===e.session.id?(e.expect=p,e.session.resuming=!0,e.session.sp.server_random=n.random.bytes()):(e.expect=o,e.session.resuming=!1,y.createSecurityParameters(e,n)),e.session.id=i,e.process()}},y.handleClientHello=function(e,t,r){var n=y.parseHelloMessage(e,t,r);if(!e.fail){var i=n.session_id.bytes(),a=null;if(e.sessionCache&&(null===(a=e.sessionCache.getSession(i))?i="":(a.version.major!==n.version.major||a.version.minor>n.version.minor)&&(a=null,i="")),0===i.length&&(i=g.random.getBytes(32)),e.session.id=i,e.session.clientHelloVersion=n.version,e.session.sp={},a)e.version=e.session.version=a.version,e.session.sp=a.sp;else{for(var s,o=1;o<y.SupportedVersions.length&&!((s=y.SupportedVersions[o]).minor<=n.version.minor);++o);e.version={major:s.major,minor:s.minor},e.session.version=e.version}null!==a?(e.expect=B,e.session.resuming=!0,e.session.sp.client_random=n.random.bytes()):(e.expect=!1!==e.verifyClient?m:_,e.session.resuming=!1,y.createSecurityParameters(e,n)),e.open=!0,y.queue(e,y.createRecord(e,{type:y.ContentType.handshake,data:y.createServerHello(e)})),e.session.resuming?(y.queue(e,y.createRecord(e,{type:y.ContentType.change_cipher_spec,data:y.createChangeCipherSpec()})),e.state.pending=y.createConnectionState(e),e.state.current.write=e.state.pending.write,y.queue(e,y.createRecord(e,{type:y.ContentType.handshake,data:y.createFinished(e)}))):(y.queue(e,y.createRecord(e,{type:y.ContentType.handshake,data:y.createCertificate(e)})),e.fail||(y.queue(e,y.createRecord(e,{type:y.ContentType.handshake,data:y.createServerKeyExchange(e)})),!1!==e.verifyClient&&y.queue(e,y.createRecord(e,{type:y.ContentType.handshake,data:y.createCertificateRequest(e)})),y.queue(e,y.createRecord(e,{type:y.ContentType.handshake,data:y.createServerHelloDone(e)})))),y.flush(e),e.process()}},y.handleCertificate=function(t,e,r){if(r<3)return t.error(t,{message:"Invalid Certificate message. Message too short.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.illegal_parameter}});var n,i,a=e.fragment,s={certificate_list:d(a,3)},o=[];try{for(;0<s.certificate_list.length();)n=d(s.certificate_list,3),i=g.asn1.fromDer(n),n=g.pki.certificateFromAsn1(i,!0),o.push(n)}catch(e){return t.error(t,{message:"Could not parse certificate list.",cause:e,send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.bad_certificate}})}var c=t.entity===y.ConnectionEnd.client;!c&&!0!==t.verifyClient||0!==o.length?0===o.length?t.expect=c?u:_:(c?t.session.serverCertificate=o[0]:t.session.clientCertificate=o[0],y.verifyCertificateChain(t,o)&&(t.expect=c?u:_)):t.error(t,{message:c?"No server certificate provided.":"No client certificate provided.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.illegal_parameter}}),t.process()},y.handleServerKeyExchange=function(e,t,r){if(0<r)return e.error(e,{message:"Invalid key parameters. Only RSA is supported.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.unsupported_certificate}});e.expect=n,e.process()},y.handleClientKeyExchange=function(t,e,r){if(r<48)return t.error(t,{message:"Invalid key parameters. Only RSA is supported.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.unsupported_certificate}});var n=e.fragment,i={enc_pre_master_secret:d(n,2).getBytes()},a=null;if(t.getPrivateKey)try{a=t.getPrivateKey(t,t.session.serverCertificate),a=g.pki.privateKeyFromPem(a)}catch(e){t.error(t,{message:"Could not get private key.",cause:e,send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.internal_error}})}if(null===a)return t.error(t,{message:"No private key set.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.internal_error}});try{var s=t.session.sp;s.pre_master_secret=a.decrypt(i.enc_pre_master_secret);var o=t.session.clientHelloVersion;if(o.major!==s.pre_master_secret.charCodeAt(0)||o.minor!==s.pre_master_secret.charCodeAt(1))throw new Error("TLS version rollback attack detected.")}catch(e){s.pre_master_secret=g.random.getBytes(48)}t.expect=B,null!==t.session.clientCertificate&&(t.expect=C),t.process()},y.handleCertificateRequest=function(e,t,r){if(r<3)return e.error(e,{message:"Invalid CertificateRequest. Message too short.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.illegal_parameter}});var n=t.fragment,i={certificate_types:d(n,1),certificate_authorities:d(n,2)};e.session.certificateRequest=i,e.expect=c,e.process()},y.handleCertificateVerify=function(t,e,r){if(r<2)return t.error(t,{message:"Invalid CertificateVerify. Message too short.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.illegal_parameter}});var n=e.fragment;n.read-=4;var i=n.bytes();n.read+=4;var a={signature:d(n,2).getBytes()},s=g.util.createBuffer();s.putBuffer(t.session.md5.digest()),s.putBuffer(t.session.sha1.digest()),s=s.getBytes();try{if(!t.session.clientCertificate.publicKey.verify(s,a.signature,"NONE"))throw new Error("CertificateVerify signature does not match.");t.session.md5.update(i),t.session.sha1.update(i)}catch(e){return t.error(t,{message:"Bad signature in CertificateVerify.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.handshake_failure}})}t.expect=B,t.process()},y.handleServerHelloDone=function(e,t,r){if(0<r)return e.error(e,{message:"Invalid ServerHelloDone message. Invalid length.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.record_overflow}});if(null===e.serverCertificate){var n={message:"No server certificate provided. Not enough security.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.insufficient_security}},i=e.verify(e,n.alert.description,0,[]);if(!0!==i)return(i||0===i)&&("object"!=typeof i||g.util.isArray(i)?"number"==typeof i&&(n.alert.description=i):(i.message&&(n.message=i.message),i.alert&&(n.alert.description=i.alert))),e.error(e,n)}null!==e.session.certificateRequest&&(t=y.createRecord(e,{type:y.ContentType.handshake,data:y.createCertificate(e)}),y.queue(e,t)),t=y.createRecord(e,{type:y.ContentType.handshake,data:y.createClientKeyExchange(e)}),y.queue(e,t),e.expect=h;var a=function(e,t){null!==e.session.certificateRequest&&null!==e.session.clientCertificate&&y.queue(e,y.createRecord(e,{type:y.ContentType.handshake,data:y.createCertificateVerify(e,t)})),y.queue(e,y.createRecord(e,{type:y.ContentType.change_cipher_spec,data:y.createChangeCipherSpec()})),e.state.pending=y.createConnectionState(e),e.state.current.write=e.state.pending.write,y.queue(e,y.createRecord(e,{type:y.ContentType.handshake,data:y.createFinished(e)})),e.expect=p,y.flush(e),e.process()};if(null===e.session.certificateRequest||null===e.session.clientCertificate)return a(e,null);y.getClientSignature(e,a)},y.handleChangeCipherSpec=function(e,t){if(1!==t.fragment.getByte())return e.error(e,{message:"Invalid ChangeCipherSpec message received.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.illegal_parameter}});var r=e.entity===y.ConnectionEnd.client;(e.session.resuming&&r||!e.session.resuming&&!r)&&(e.state.pending=y.createConnectionState(e)),e.state.current.read=e.state.pending.read,(!e.session.resuming&&r||e.session.resuming&&!r)&&(e.state.pending=null),e.expect=r?i:k,e.process()},y.handleFinished=function(e,t,r){var n=t.fragment;n.read-=4;var i=n.bytes();n.read+=4;var a=t.fragment.getBytes();(n=g.util.createBuffer()).putBuffer(e.session.md5.digest()),n.putBuffer(e.session.sha1.digest());var s=e.entity===y.ConnectionEnd.client,o=s?"server finished":"client finished",c=e.session.sp;if((n=l(c.master_secret,o,n.getBytes(),12)).getBytes()!==a)return e.error(e,{message:"Invalid verify_data in Finished message.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.decrypt_error}});e.session.md5.update(i),e.session.sha1.update(i),(e.session.resuming&&s||!e.session.resuming&&!s)&&(y.queue(e,y.createRecord(e,{type:y.ContentType.change_cipher_spec,data:y.createChangeCipherSpec()})),e.state.current.write=e.state.pending.write,e.state.pending=null,y.queue(e,y.createRecord(e,{type:y.ContentType.handshake,data:y.createFinished(e)}))),e.expect=s?f:A,e.handshaking=!1,++e.handshakes,e.peerCertificate=s?e.session.serverCertificate:e.session.clientCertificate,y.flush(e),e.isConnected=!0,e.connected(e),e.process()},y.handleAlert=function(e,t){var r,n=t.fragment,i={level:n.getByte(),description:n.getByte()};switch(i.description){case y.Alert.Description.close_notify:r="Connection closed.";break;case y.Alert.Description.unexpected_message:r="Unexpected message.";break;case y.Alert.Description.bad_record_mac:r="Bad record MAC.";break;case y.Alert.Description.decryption_failed:r="Decryption failed.";break;case y.Alert.Description.record_overflow:r="Record overflow.";break;case y.Alert.Description.decompression_failure:r="Decompression failed.";break;case y.Alert.Description.handshake_failure:r="Handshake failure.";break;case y.Alert.Description.bad_certificate:r="Bad certificate.";break;case y.Alert.Description.unsupported_certificate:r="Unsupported certificate.";break;case y.Alert.Description.certificate_revoked:r="Certificate revoked.";break;case y.Alert.Description.certificate_expired:r="Certificate expired.";break;case y.Alert.Description.certificate_unknown:r="Certificate unknown.";break;case y.Alert.Description.illegal_parameter:r="Illegal parameter.";break;case y.Alert.Description.unknown_ca:r="Unknown certificate authority.";break;case y.Alert.Description.access_denied:r="Access denied.";break;case y.Alert.Description.decode_error:r="Decode error.";break;case y.Alert.Description.decrypt_error:r="Decrypt error.";break;case y.Alert.Description.export_restriction:r="Export restriction.";break;case y.Alert.Description.protocol_version:r="Unsupported protocol version.";break;case y.Alert.Description.insufficient_security:r="Insufficient security.";break;case y.Alert.Description.internal_error:r="Internal error.";break;case y.Alert.Description.user_canceled:r="User canceled.";break;case y.Alert.Description.no_renegotiation:r="Renegotiation not supported.";break;default:r="Unknown error."}if(i.description===y.Alert.Description.close_notify)return e.close();e.error(e,{message:r,send:!1,origin:e.entity===y.ConnectionEnd.client?"server":"client",alert:i}),e.process()},y.handleHandshake=function(e,t){var r=t.fragment,n=r.getByte(),i=r.getInt24();if(i>r.length())return(e.fragmented=t).fragment=g.util.createBuffer(),r.read-=4,e.process();e.fragmented=null,r.read-=4;var a=r.bytes(i+4);r.read+=4,n in L[e.entity][e.expect]?(e.entity!==y.ConnectionEnd.server||e.open||e.fail||(e.handshaking=!0,e.session={version:null,extensions:{server_name:{serverNameList:[]}},cipherSuite:null,compressionMethod:null,serverCertificate:null,clientCertificate:null,md5:g.md.md5.create(),sha1:g.md.sha1.create()}),n!==y.HandshakeType.hello_request&&n!==y.HandshakeType.certificate_verify&&n!==y.HandshakeType.finished&&(e.session.md5.update(a),e.session.sha1.update(a)),L[e.entity][e.expect][n](e,t,i)):y.handleUnexpected(e,t)},y.handleApplicationData=function(e,t){e.data.putBuffer(t.fragment),e.dataReady(e),e.process()},y.handleHeartbeat=function(e,t){var r=t.fragment,n=r.getByte(),i=r.getInt16(),a=r.getBytes(i);if(n===y.HeartbeatMessageType.heartbeat_request){if(e.handshaking||i>a.length)return e.process();y.queue(e,y.createRecord(e,{type:y.ContentType.heartbeat,data:y.createHeartbeat(y.HeartbeatMessageType.heartbeat_response,a)})),y.flush(e)}else if(n===y.HeartbeatMessageType.heartbeat_response){if(a!==e.expectedHeartbeatPayload)return e.process();e.heartbeatReceived&&e.heartbeatReceived(e,g.util.createBuffer(a))}e.process()};var o=1,u=2,n=3,c=4,p=5,i=6,f=7,h=8,m=1,_=2,C=3,B=4,k=5,A=6,e=y.handleUnexpected,t=y.handleChangeCipherSpec,r=y.handleAlert,b=y.handleHandshake,S=y.handleApplicationData,D=y.handleHeartbeat,T=[];T[y.ConnectionEnd.client]=[[e,r,b,e,D],[e,r,b,e,D],[e,r,b,e,D],[e,r,b,e,D],[e,r,b,e,D],[t,r,e,e,D],[e,r,b,e,D],[e,r,b,S,D],[e,r,b,e,D]],T[y.ConnectionEnd.server]=[[e,r,b,e,D],[e,r,b,e,D],[e,r,b,e,D],[e,r,b,e,D],[t,r,e,e,D],[e,r,b,e,D],[e,r,b,S,D],[e,r,b,e,D]];var x=y.handleHelloRequest,E=y.handleServerHello,w=y.handleCertificate,R=y.handleServerKeyExchange,H=y.handleCertificateRequest,I=y.handleServerHelloDone,q=y.handleFinished,L=[];L[y.ConnectionEnd.client]=[[e,e,E,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e],[x,e,e,e,e,e,e,e,e,e,e,w,R,H,I,e,e,e,e,e,e],[x,e,e,e,e,e,e,e,e,e,e,e,R,H,I,e,e,e,e,e,e],[x,e,e,e,e,e,e,e,e,e,e,e,e,H,I,e,e,e,e,e,e],[x,e,e,e,e,e,e,e,e,e,e,e,e,e,I,e,e,e,e,e,e],[x,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e],[x,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,q],[x,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e],[x,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e]];var M=y.handleClientHello,j=y.handleClientKeyExchange,F=y.handleCertificateVerify;L[y.ConnectionEnd.server]=[[e,M,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e],[e,e,e,e,e,e,e,e,e,e,e,w,e,e,e,e,e,e,e,e,e],[e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,j,e,e,e,e],[e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,F,e,e,e,e,e],[e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e],[e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,q],[e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e],[e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e,e]],y.generateKeys=function(e,t){var r=l,n=t.client_random+t.server_random;e.session.resuming||(t.master_secret=r(t.pre_master_secret,"master secret",n,48).bytes(),t.pre_master_secret=null),n=t.server_random+t.client_random;var i=2*t.mac_key_length+2*t.enc_key_length,a=e.version.major===y.Versions.TLS_1_0.major&&e.version.minor===y.Versions.TLS_1_0.minor;a&&(i+=2*t.fixed_iv_length);var s=r(t.master_secret,"key expansion",n,i),o={client_write_MAC_key:s.getBytes(t.mac_key_length),server_write_MAC_key:s.getBytes(t.mac_key_length),client_write_key:s.getBytes(t.enc_key_length),server_write_key:s.getBytes(t.enc_key_length)};return a&&(o.client_write_IV=s.getBytes(t.fixed_iv_length),o.server_write_IV=s.getBytes(t.fixed_iv_length)),o},y.createConnectionState=function(e){var t=e.entity===y.ConnectionEnd.client,r=function(){var e={sequenceNumber:[0,0],macKey:null,macLength:0,macFunction:null,cipherState:null,cipherFunction:function(e){return!0},compressionState:null,compressFunction:function(e){return!0},updateSequenceNumber:function(){4294967295===e.sequenceNumber[1]?(e.sequenceNumber[1]=0,++e.sequenceNumber[0]):++e.sequenceNumber[1]}};return e},n={read:r(),write:r()};if(n.read.update=function(e,t){return n.read.cipherFunction(t,n.read)?n.read.compressFunction(e,t,n.read)||e.error(e,{message:"Could not decompress record.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.decompression_failure}}):e.error(e,{message:"Could not decrypt record or bad MAC.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.bad_record_mac}}),!e.fail},n.write.update=function(e,t){return n.write.compressFunction(e,t,n.write)?n.write.cipherFunction(t,n.write)||e.error(e,{message:"Could not encrypt record.",send:!1,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.internal_error}}):e.error(e,{message:"Could not compress record.",send:!1,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.internal_error}}),!e.fail},e.session){var i=e.session.sp;switch(e.session.cipherSuite.initSecurityParameters(i),i.keys=y.generateKeys(e,i),n.read.macKey=t?i.keys.server_write_MAC_key:i.keys.client_write_MAC_key,n.write.macKey=t?i.keys.client_write_MAC_key:i.keys.server_write_MAC_key,e.session.cipherSuite.initConnectionState(n,e,i),i.compression_algorithm){case y.CompressionMethod.none:break;case y.CompressionMethod.deflate:n.read.compressFunction=s,n.write.compressFunction=a;break;default:throw new Error("Unsupported compression algorithm.")}}return n},y.createRandom=function(){var e=new Date,t=+e+6e4*e.getTimezoneOffset(),r=g.util.createBuffer();return r.putInt32(t),r.putBytes(g.random.getBytes(28)),r},y.createRecord=function(e,t){return t.data?{type:t.type,version:{major:e.version.major,minor:e.version.minor},length:t.data.length(),fragment:t.data}:null},y.createAlert=function(e,t){var r=g.util.createBuffer();return r.putByte(t.level),r.putByte(t.description),y.createRecord(e,{type:y.ContentType.alert,data:r})},y.createClientHello=function(e){e.session.clientHelloVersion={major:e.version.major,minor:e.version.minor};for(var t=g.util.createBuffer(),r=0;r<e.cipherSuites.length;++r){var n=e.cipherSuites[r];t.putByte(n.id[0]),t.putByte(n.id[1])}var i=t.length(),a=g.util.createBuffer();a.putByte(y.CompressionMethod.none);var s=a.length(),o=g.util.createBuffer();if(e.virtualHost){var c=g.util.createBuffer();c.putByte(0),c.putByte(0);var l=g.util.createBuffer();l.putByte(0),v(l,2,g.util.createBuffer(e.virtualHost));var u=g.util.createBuffer();v(u,2,l),v(c,2,u),o.putBuffer(c)}var p=o.length();0<p&&(p+=2);var d=e.session.id,f=d.length+1+2+4+28+2+i+1+s+p,h=g.util.createBuffer();return h.putByte(y.HandshakeType.client_hello),h.putInt24(f),h.putByte(e.version.major),h.putByte(e.version.minor),h.putBytes(e.session.sp.client_random),v(h,1,g.util.createBuffer(d)),v(h,2,t),v(h,1,a),0<p&&v(h,2,o),h},y.createServerHello=function(e){var t=e.session.id,r=t.length+1+2+4+28+2+1,n=g.util.createBuffer();return n.putByte(y.HandshakeType.server_hello),n.putInt24(r),n.putByte(e.version.major),n.putByte(e.version.minor),n.putBytes(e.session.sp.server_random),v(n,1,g.util.createBuffer(t)),n.putByte(e.session.cipherSuite.id[0]),n.putByte(e.session.cipherSuite.id[1]),n.putByte(e.session.compressionMethod),n},y.createCertificate=function(t){var e,r=t.entity===y.ConnectionEnd.client,n=null;t.getCertificate&&(e=r?t.session.certificateRequest:t.session.extensions.server_name.serverNameList,n=t.getCertificate(t,e));var i=g.util.createBuffer();if(null!==n)try{g.util.isArray(n)||(n=[n]);for(var a=null,s=0;s<n.length;++s){var o=g.pem.decode(n[s])[0];if("CERTIFICATE"!==o.type&&"X509 CERTIFICATE"!==o.type&&"TRUSTED CERTIFICATE"!==o.type){var c=new Error('Could not convert certificate from PEM; PEM header type is not "CERTIFICATE", "X509 CERTIFICATE", or "TRUSTED CERTIFICATE".');throw c.headerType=o.type,c}if(o.procType&&"ENCRYPTED"===o.procType.type)throw new Error("Could not convert certificate from PEM; PEM is encrypted.");var l=g.util.createBuffer(o.body);null===a&&(a=g.asn1.fromDer(l.bytes(),!1));var u=g.util.createBuffer();v(u,3,l),i.putBuffer(u)}n=g.pki.certificateFromAsn1(a),r?t.session.clientCertificate=n:t.session.serverCertificate=n}catch(e){return t.error(t,{message:"Could not send certificate list.",cause:e,send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.bad_certificate}})}var p=3+i.length(),d=g.util.createBuffer();return d.putByte(y.HandshakeType.certificate),d.putInt24(p),v(d,3,i),d},y.createClientKeyExchange=function(e){var t=g.util.createBuffer();t.putByte(e.session.clientHelloVersion.major),t.putByte(e.session.clientHelloVersion.minor),t.putBytes(g.random.getBytes(46));var r=e.session.sp;r.pre_master_secret=t.getBytes();var n=(t=e.session.serverCertificate.publicKey.encrypt(r.pre_master_secret)).length+2,i=g.util.createBuffer();return i.putByte(y.HandshakeType.client_key_exchange),i.putInt24(n),i.putInt16(t.length),i.putBytes(t),i},y.createServerKeyExchange=function(e){var t=g.util.createBuffer();return t},y.getClientSignature=function(e,t){var r=g.util.createBuffer();r.putBuffer(e.session.md5.digest()),r.putBuffer(e.session.sha1.digest()),r=r.getBytes(),e.getSignature=e.getSignature||function(t,e,r){var n=null;if(t.getPrivateKey)try{n=t.getPrivateKey(t,t.session.clientCertificate),n=g.pki.privateKeyFromPem(n)}catch(e){t.error(t,{message:"Could not get private key.",cause:e,send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.internal_error}})}null===n?t.error(t,{message:"No private key set.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.internal_error}}):e=n.sign(e,null),r(t,e)},e.getSignature(e,r,t)},y.createCertificateVerify=function(e,t){var r=t.length+2,n=g.util.createBuffer();return n.putByte(y.HandshakeType.certificate_verify),n.putInt24(r),n.putInt16(t.length),n.putBytes(t),n},y.createCertificateRequest=function(e){var t=g.util.createBuffer();t.putByte(1);var r=g.util.createBuffer();for(var n in e.caStore.certs){var i=e.caStore.certs[n],a=g.pki.distinguishedNameToAsn1(i.subject);r.putBuffer(g.asn1.toDer(a))}var s=1+t.length()+2+r.length(),o=g.util.createBuffer();return o.putByte(y.HandshakeType.certificate_request),o.putInt24(s),v(o,1,t),v(o,2,r),o},y.createServerHelloDone=function(e){var t=g.util.createBuffer();return t.putByte(y.HandshakeType.server_hello_done),t.putInt24(0),t},y.createChangeCipherSpec=function(){var e=g.util.createBuffer();return e.putByte(1),e},y.createFinished=function(e){var t=g.util.createBuffer();t.putBuffer(e.session.md5.digest()),t.putBuffer(e.session.sha1.digest());var r=e.entity===y.ConnectionEnd.client,n=e.session.sp,i=r?"client finished":"server finished";t=l(n.master_secret,i,t.getBytes(),12);var a=g.util.createBuffer();return a.putByte(y.HandshakeType.finished),a.putInt24(t.length()),a.putBuffer(t),a},y.createHeartbeat=function(e,t,r){void 0===r&&(r=t.length);var n=g.util.createBuffer();n.putByte(e),n.putInt16(r),n.putBytes(t);var i=n.length(),a=Math.max(16,i-r-3);return n.putBytes(g.random.getBytes(a)),n},y.queue=function(e,t){if(t){if(t.type===y.ContentType.handshake){var r=t.fragment.bytes();e.session.md5.update(r),e.session.sha1.update(r),r=null}var n;if(t.fragment.length()<=y.MaxFragment)n=[t];else{n=[];for(var i=t.fragment.bytes();i.length>y.MaxFragment;)n.push(y.createRecord(e,{type:t.type,data:g.util.createBuffer(i.slice(0,y.MaxFragment))})),i=i.slice(y.MaxFragment);0<i.length&&n.push(y.createRecord(e,{type:t.type,data:g.util.createBuffer(i)}))}for(var a=0;a<n.length&&!e.fail;++a){var s=n[a];e.state.current.write.update(e,s)&&e.records.push(s)}}},y.flush=function(e){for(var t=0;t<e.records.length;++t){var r=e.records[t];e.tlsData.putByte(r.type),e.tlsData.putByte(r.version.major),e.tlsData.putByte(r.version.minor),e.tlsData.putInt16(r.fragment.length()),e.tlsData.putBuffer(e.records[t].fragment)}return e.records=[],e.tlsDataReady(e)};var V=function(e){switch(e){case!0:return!0;case g.pki.certificateError.bad_certificate:return y.Alert.Description.bad_certificate;case g.pki.certificateError.unsupported_certificate:return y.Alert.Description.unsupported_certificate;case g.pki.certificateError.certificate_revoked:return y.Alert.Description.certificate_revoked;case g.pki.certificateError.certificate_expired:return y.Alert.Description.certificate_expired;case g.pki.certificateError.certificate_unknown:return y.Alert.Description.certificate_unknown;case g.pki.certificateError.unknown_ca:return y.Alert.Description.unknown_ca;default:return y.Alert.Description.bad_certificate}};for(var K in y.verifyCertificateChain=function(a,e){try{g.pki.verifyCertificateChain(a.caStore,e,function(e,t,r){V(e);var n=a.verify(a,e,t,r);if(!0!==n){if("object"==typeof n&&!g.util.isArray(n)){var i=new Error("The application rejected the certificate.");throw i.send=!0,i.alert={level:y.Alert.Level.fatal,description:y.Alert.Description.bad_certificate},n.message&&(i.message=n.message),n.alert&&(i.alert.description=n.alert),i}n!==e&&(n=function(e){switch(e){case!0:return!0;case y.Alert.Description.bad_certificate:return g.pki.certificateError.bad_certificate;case y.Alert.Description.unsupported_certificate:return g.pki.certificateError.unsupported_certificate;case y.Alert.Description.certificate_revoked:return g.pki.certificateError.certificate_revoked;case y.Alert.Description.certificate_expired:return g.pki.certificateError.certificate_expired;case y.Alert.Description.certificate_unknown:return g.pki.certificateError.certificate_unknown;case y.Alert.Description.unknown_ca:return g.pki.certificateError.unknown_ca;default:return g.pki.certificateError.bad_certificate}}(n))}return n})}catch(e){var t=e;("object"!=typeof t||g.util.isArray(t))&&(t={send:!0,alert:{level:y.Alert.Level.fatal,description:V(e)}}),"send"in t||(t.send=!0),"alert"in t||(t.alert={level:y.Alert.Level.fatal,description:V(t.error)}),a.error(a,t)}return!a.fail},y.createSessionCache=function(e,t){var i=null;if(e&&e.getSession&&e.setSession&&e.order)i=e;else{for(var r in(i={}).cache=e||{},i.capacity=Math.max(t||100,1),i.order=[],e)i.order.length<=t?i.order.push(r):delete e[r];i.getSession=function(e){var t=null,r=null;if(e?r=g.util.bytesToHex(e):0<i.order.length&&(r=i.order[0]),null!==r&&r in i.cache)for(var n in t=i.cache[r],delete i.cache[r],i.order)if(i.order[n]===r){i.order.splice(n,1);break}return t},i.setSession=function(e,t){if(i.order.length===i.capacity){var r=i.order.shift();delete i.cache[r]}r=g.util.bytesToHex(e);i.order.push(r),i.cache[r]=t}}return i},y.createConnection=function(n){var e=null;e=n.caStore?g.util.isArray(n.caStore)?g.pki.createCaStore(n.caStore):n.caStore:g.pki.createCaStore();var t=n.cipherSuites||null;if(null===t)for(var r in t=[],y.CipherSuites)t.push(y.CipherSuites[r]);var i=n.server?y.ConnectionEnd.server:y.ConnectionEnd.client,a=n.sessionCache?y.createSessionCache(n.sessionCache):null,s={version:{major:y.Version.major,minor:y.Version.minor},entity:i,sessionId:n.sessionId,caStore:e,sessionCache:a,cipherSuites:t,connected:n.connected,virtualHost:n.virtualHost||null,verifyClient:n.verifyClient||!1,verify:n.verify||function(e,t,r,n){return t},getCertificate:n.getCertificate||null,getPrivateKey:n.getPrivateKey||null,getSignature:n.getSignature||null,input:g.util.createBuffer(),tlsData:g.util.createBuffer(),data:g.util.createBuffer(),tlsDataReady:n.tlsDataReady,dataReady:n.dataReady,heartbeatReceived:n.heartbeatReceived,closed:n.closed,error:function(e,t){t.origin=t.origin||(e.entity===y.ConnectionEnd.client?"client":"server"),t.send&&(y.queue(e,y.createAlert(e,t.alert)),y.flush(e));var r=!1!==t.fatal;r&&(e.fail=!0),n.error(e,t),r&&e.close(!1)},deflate:n.deflate||null,inflate:n.inflate||null,reset:function(e){s.version={major:y.Version.major,minor:y.Version.minor},s.record=null,s.session=null,s.peerCertificate=null,s.state={pending:null,current:null},s.expect=(s.entity,y.ConnectionEnd.client,0),s.fragmented=null,s.records=[],s.open=!1,s.handshakes=0,s.handshaking=!1,s.isConnected=!1,s.fail=!(e||void 0===e),s.input.clear(),s.tlsData.clear(),s.data.clear(),s.state.current=y.createConnectionState(s)}};s.reset();return s.handshake=function(e){if(s.entity!==y.ConnectionEnd.client)s.error(s,{message:"Cannot initiate handshake as a server.",fatal:!1});else if(s.handshaking)s.error(s,{message:"Handshake already in progress.",fatal:!1});else{s.fail&&!s.open&&0===s.handshakes&&(s.fail=!1),s.handshaking=!0;var t=null;0<(e=e||"").length&&(s.sessionCache&&(t=s.sessionCache.getSession(e)),null===t&&(e="")),0===e.length&&s.sessionCache&&null!==(t=s.sessionCache.getSession())&&(e=t.id),s.session={id:e,version:null,cipherSuite:null,compressionMethod:null,serverCertificate:null,certificateRequest:null,clientCertificate:null,sp:{},md5:g.md.md5.create(),sha1:g.md.sha1.create()},t&&(s.version=t.version,s.session.sp=t.sp),s.session.sp.client_random=y.createRandom().getBytes(),s.open=!0,y.queue(s,y.createRecord(s,{type:y.ContentType.handshake,data:y.createClientHello(s)})),y.flush(s)}},s.process=function(e){var t,r,n,i,a=0;return e&&s.input.putBytes(e),s.fail||(null!==s.record&&s.record.ready&&s.record.fragment.isEmpty()&&(s.record=null),null===s.record&&(a=function(e){var t=0,r=e.input,n=r.length();if(n<5)t=5-n;else{e.record={type:r.getByte(),version:{major:r.getByte(),minor:r.getByte()},length:r.getInt16(),fragment:g.util.createBuffer(),ready:!1};var i=e.record.version.major===e.version.major;i&&e.session&&e.session.version&&(i=e.record.version.minor===e.version.minor),i||e.error(e,{message:"Incompatible TLS version.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.protocol_version}})}return t}(s)),s.fail||null===s.record||s.record.ready||(a=function(e){var t=0,r=e.input,n=r.length();n<e.record.length?t=e.record.length-n:(e.record.fragment.putBytes(r.getBytes(e.record.length)),r.compact(),e.state.current.read.update(e,e.record)&&(null!==e.fragmented&&(e.fragmented.type===e.record.type?(e.fragmented.fragment.putBuffer(e.record.fragment),e.record=e.fragmented):e.error(e,{message:"Invalid fragmented record.",send:!0,alert:{level:y.Alert.Level.fatal,description:y.Alert.Description.unexpected_message}})),e.record.ready=!0));return t}(s)),!s.fail&&null!==s.record&&s.record.ready&&(r=(t=s).record,n=r.type-y.ContentType.change_cipher_spec,i=T[t.entity][t.expect],n in i?i[n](t,r):y.handleUnexpected(t,r))),a},s.prepare=function(e){return y.queue(s,y.createRecord(s,{type:y.ContentType.application_data,data:g.util.createBuffer(e)})),y.flush(s)},s.prepareHeartbeatRequest=function(e,t){return e instanceof g.util.ByteBuffer&&(e=e.bytes()),void 0===t&&(t=e.length),s.expectedHeartbeatPayload=e,y.queue(s,y.createRecord(s,{type:y.ContentType.heartbeat,data:y.createHeartbeat(y.HeartbeatMessageType.heartbeat_request,e,t)})),y.flush(s)},s.close=function(e){if(!s.fail&&s.sessionCache&&s.session){var t={id:s.session.id,version:s.session.version,sp:s.session.sp};t.sp.keys=null,s.sessionCache.setSession(t.id,t)}s.open&&(s.open=!1,s.input.clear(),(s.isConnected||s.handshaking)&&(s.isConnected=s.handshaking=!1,y.queue(s,y.createAlert(s,{level:y.Alert.Level.warning,description:y.Alert.Description.close_notify})),y.flush(s)),s.closed(s)),s.reset(e)},s},g.tls=g.tls||{},y)"function"!=typeof y[K]&&(g.tls[K]=y[K]);g.tls.prf_tls1=l,g.tls.hmac_sha1=function(e,t,r){var n=g.hmac.create();n.start("SHA1",e);var i=g.util.createBuffer();return i.putInt32(t[0]),i.putInt32(t[1]),i.putByte(r.type),i.putByte(r.version.major),i.putByte(r.version.minor),i.putInt16(r.length),i.putBytes(r.fragment.bytes()),n.update(i.getBytes()),n.digest().getBytes()},g.tls.createSessionCache=y.createSessionCache,g.tls.createConnection=y.createConnection}var a,s="tls";if("function"!=typeof define){if("object"!=typeof module||!module.exports)return"undefined"==typeof forge&&(forge={}),i(forge);var r=!0;define=function(e,t){t(require,module)}}var n=define;define=function(e,t){return a="string"==typeof e?t.slice(2):e.slice(2),r?(delete define,n.apply(null,Array.prototype.slice.call(arguments,0))):(define=n,define.apply(null,Array.prototype.slice.call(arguments,0)))},define(["require","module","./asn1","./hmac","./md","./pem","./pki","./random","./util"],function(){(function(n,e){e.exports=function(e){var t=a.map(function(e){return n(e)}).concat(i);if((e=e||{}).defined=e.defined||{},e.defined[s])return e[s];e.defined[s]=!0;for(var r=0;r<t.length;++r)t[r](e);return e[s]}}).apply(null,Array.prototype.slice.call(arguments,0))})}();