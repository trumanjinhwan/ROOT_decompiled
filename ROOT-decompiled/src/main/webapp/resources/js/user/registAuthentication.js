$(function() {
    function commonAjaxSuccessCallback(message) {
        ISP.notify('success', message);
        setTimeout(function() {
            var url = location.href, idx = -1;
            if ( (idx = url.indexOf('#')) == -1 ) location.reload();
            else location.href = url.substr(0, idx);
        }, 1000);
    }
    
    var RegistAuthView = new ISP.View({
        model:new ISP.Model({}),
        elements : {
        	$btnVerifyPw : $('#btn-verify-pw'),
            $btnInsertOtp : $('#btn-insert-otp'),
            $btnInsertPki : $('#btn-insert-pki'),
            $btnInsertUaf : $('#btn-insert-uaf')
        },
        openVerifyPwModal : function(next) {

            this.clearVerifyPwModal();
            $('#verifyNext').val(next);
            
            // 창 제목 변경
            var verifyNext = $('#verifyNext').val();
            if (verifyNext == 'otp-test') {
                $('#verify-pw-modal-title').html(L['인증수단등록_OTP등록']);
            } else if (verifyNext == 'pki-insert') {
                $('#verify-pw-modal-title').html(L['인증수단등록_PKI등록']);
            } else if (verifyNext == 'uaf-insert') {
                $('#verify-pw-modal-title').html(L['인증수단등록_FIDO_UAF_등록']);
            }
            
            $('#verify-pw-modal').modal({backdrop: 'static'});
            $('#verify-pw-modal').modal('show');
            
        },
        clearVerifyPwModal : function() {
            $('#verifyNext').val('');
            $('#userPw').val('');
            $('#userId').val('');
        },
        verifyPw : function() {
            var self = this;

            var userId = $('#userId').val();
            var userPw = $('#userPw').val();
            var verifyNext = $('#verifyNext').val();

            if (userId == undefined || userId.length == 0) {
                ISP.notify('error', L[210000]);
                return;
            }
            
            if (userPw == undefined || userPw.length == 0) {
                ISP.notify('error', L[210001]);
                return;
            }

            $.ajax({
                url : '/user/registauthentication/verifyIdPw',
                type : 'POST',
                dataType : 'json',
                data : {
                    id : userId,
                    pw : userPw
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode;
                    var resultMessage = data.resultMessage;
                    var databaseMode = $('#databaseMode').val();
                    
                    
                    if (resultCode == "000000") {
                    	$('#verify-pw-modal').modal('hide');

                        if (verifyNext == 'otp-test') {
                            OtpRegisterView.openInsertOtpModal();

                        } else if (verifyNext == 'pki-insert') {
                        	
                        	if (databaseMode == 0 || databaseMode == 2 || databaseMode == 4) {
                                PkiRegisterView.getChallenge();
                                PkiRegisterView.regist();
                            } else {
                                if (confirm(L['사용자포털_PKI등록_외부연동페이지_이동']) == true) {
                                    var url = $('#pkiRegisterPageUrl').val();
                                    window.open(url);
                                }
                            }
                        	
                        } else if (verifyNext == 'uaf-insert') {
                            UafRegisterView.regist();
                        }
                        
                    } else if (resultCode == "000004") {
                        var agentId = $('#agentId').val();
                        location.href="/login.html?agentId=" + agentId;
                    } else {
                        ISP.notify('error', resultMessage);
                        return;
                    }
                }
            });
        },
        appendEvents: function(){
            var self = this;

            self.elements.$btnInsertOtp.click(function(){
                self.openVerifyPwModal('otp-test');
            });
            
            self.elements.$btnInsertPki.click(function(){
                self.openVerifyPwModal('pki-insert');
            });
            
            self.elements.$btnInsertUaf.click(function(){
                self.openVerifyPwModal('uaf-insert');
            });

            self.elements.$btnVerifyPw.click(function(){
                self.verifyPw();
            });

            $("input[name=userPw]").keypress(function(event){
                if(event.keyCode == 13){
                    self.verifyPw();
                }
            });
            
        },
        init : function(){
            this.appendEvents();
        }
    });
    
    var OtpRegisterView = new ISP.View({
        model:new ISP.Model({}),
        elements : {
            $btnVerifyOtpNumber : $('#btn-verify-otp'),
            $btnRegistOtp : $('#btn-regist-otp')
        },
        openInsertOtpModal : function() {
            
            $('#clientKey').val('');
            $('#serverKey').val('');
            $('#testOtpNumber').val('');
            
            $('#insert-otp-modal').modal({backdrop: 'static'});
            $('#insert-otp-modal').modal('show');
            
            this.generateServerKey();
        },
        generateServerKey : function() {
            
            $.ajax({
                url : '/authentication/otp/generateServerKey',
                type : 'POST',
                dataType : 'json',
                data : {},
                success : function(data) {
                    //console.log(data);
                    var resultCode = data.resultCode;
                    var resultMessage = data.resultMessage;
                    var serverKey = data.serverKey;

                    if (resultCode == "000000") {
                    	$('#verify-pw-modal').hide();
                        // 일련번호 설정
                        $('#serverKey').val(serverKey);
                        $('#div-otp-test').show();
                        $('#regist-otp-step').html(L['OTP등록_STEP2']);
                        $('#btn-test-otp').show();
                        return;
                    } else {
                        ISP.notify('error', resultMessage);
                        return;
                    }
                },
                error:function(xhr, msg, e){
                }
            });

        },
        verifyOtpNumber : function() {

            var clientKey = $('#clientKey').val();
            var serverKey = $('#serverKey').val();
            var testOtpNumber = $('#testOtpNumber').val();

            if (clientKey == undefined || clientKey.length == 0) {
                ISP.notify('error', L[230002]);
                return;
            }
            if (serverKey == undefined || serverKey.length == 0) {
                ISP.notify('error', L[230003]);
                return;
            }
            if (testOtpNumber == undefined || testOtpNumber.length == 0) {
                ISP.notify('error', L[230007]);
                return;
            }

            $.ajax({
                url : '/authentication/otp/verifyOtpNumber',
                type : 'POST',
                dataType : 'json',
                data : {
                    "clientKey" : clientKey,
                    "serverKey" : serverKey,
                    "otpNumber" : testOtpNumber
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode;
                    var resultMessage = data.resultMessage;

                    if (resultCode == "230006") {
                        $('#div-otp-test').hide();
                        $('#testOtpNumber').val("");
                        $('#otpTestFlag').val("true");
                        $('#clientKey').attr('disabled', 'disabled');
                        $('#regist-otp-step').html(L['OTP등록_STEP3']);
                        $('#btn-verify-otp').hide();
                        $('#btn-regist-otp').show();
                        return;
                    } else {
                        ISP.notify('error', resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                }
            });

        },
        regist : function() {
            var self = this;
            
            var clientKey = $('#clientKey').val();
            var testFlag = $('#otpTestFlag').val();
            
            if (clientKey == undefined || clientKey.length == 0) {
                ISP.notify('error', L[230002]);
                return;
            }
            if (testFlag != "true") {
                ISP.notify('error', L[230008]);
                return;
            }

            var userId = $('#userId').val();
            var clientKey = $('#clientKey').val();
            var serverKey = $('#serverKey').val();
            var userPw = $('#userPw').val();
            
            $.ajax({
                url : '/user/registauthentication/registerOtp',
                type : 'POST',
                dataType : 'json',
                data : {
                    "clientKey" : clientKey,
                    "serverKey" : serverKey,
                    "userId" : userId,
                    "userPw" : userPw
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode;
                    var resultMessage = data.resultMessage;

                    if (resultCode == "230010") {
                        commonAjaxSuccessCallback(resultMessage);
                    } else {
                        ISP.notify('error', resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                },
                complete : function() {
                    self.clearVerifyPwModal();
                }
            });

        },
        appendEvents : function() {
            var self = this;
            
            self.elements.$btnVerifyOtpNumber.click(function() {
                self.verifyOtpNumber();
            });
            
            $("input[name=testOtpNumber]").keypress(function(event){
                if(event.keyCode == 13){
                    self.verifyOtpNumber();
                }
            });
            
            self.elements.$btnRegistOtp.click(function() {
                self.regist();
            });
            
        },
        init : function() {
            this.appendEvents();

            $('#otpTestFlag').val(false);
            $('#btn-test-otp').hide();
            $('#btn-regist-otp').hide();
        }
    });
    
    var PkiRegisterView = new ISP.View({
        model:new ISP.Model({}),
        getChallenge : function() {
            var self = this;
            $.ajax({
                url : '/openapi/authentication/challenge/get',
                type : 'GET',
                dataType : 'json',
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode;
                    var resultMessage = data.resultMessage;
                    var resultData = data.resultData;
                    
                    if (resultCode == "000000") {
                        self.regist(resultData.challenge);
                    } else {
                        ISP.notify('error', resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                }
            });

        },
        regist : function(challenge) {
            var self = this;
            //var pageform = document.pkiform;
            
            var id = $('#userId').val();
            var pw = $('#userPw').val();
            
            if (id == undefined || id.length == 0) {
                ISP.notify('error', L[210000]);
                return;
            }
            if (pw == undefined || pw.length == 0) {
                ISP.notify('error', L[210001]);
                return;
            }
            
            var displayMediaTypes = ['HDD', 'USB'];
            if (webcrypto.pka.ui.setStorageType(displayMediaTypes) === false) {
                alert(L['PKI등록_저장매체설정실패']);
            }
            
            $('#btn-close-pki').click();

            // 인증서 선택 다이얼로그 오픈
            var caTypes = ['NPKI', 'EPKI', 'GPKI', 'PRIVATE'];
            var option = "%programdata%\\Penta Security Systems\\cert";

            var request = webcrypto.pka.ui.openCertSelectionBox(caTypes, "", option);
            request.onsuccess = function() {
                var req = webcrypto.pka.makeResponse(challenge);
                
                req.onerror = function(errMsg) {
                    alert('응답값 생성 실패 : ' + errMsg);
                    webcrypto.pka.finalize();
                };
                req.oncomplete = function(result) {
                    var response = result;
                    webcrypto.pka.finalize();
                    //pageform.submit();
                    
                    $.ajax({
                        url:'/user/registauthentication/registerPki',
                        type:'POST',
                        dataType:'json',
                        data : {
                            "challenge" : challenge,
                            "response" : response,
                            "id" : id,
                            "pw" : pw
                        },
                        success:function (data) {
                            console.log(data);
                            var resultCode = data.resultCode;
                            var resultMessage = data.resultMessage;
                            
                            if(resultCode == "000000") {
                                commonAjaxSuccessCallback(L['인증수단등록_PKI등록_성공']);
                            } else if(resultCode == "210003") {
                                ISP.notify('error', L[220018]);
                                return;
                            } else {
                                ISP.notify('error', resultMessage);
                                return;
                            }
                        },
                        error:function(xhr, msg, e){
                        },
                        complete : function() {
                            self.clearVerifyPwAndSecurityQnaModal();
                        }
                    });
                };
            };
        }
    });
    
    var UafRegisterView = new ISP.View({
        elements : {
            $requestId : '',
            $btnDeviceComplete : $('#btn-device-complete'),
            $btnUafComplete : $('#btn-uaf-complete'),
            $btnUafRePush : $('#btn-uaf-repush')
        },
        openRegistDeviceModal : function(authCode, qrCode, uri) {
            
            $('#authCode').val(authCode);

            if(qrCode != '') {
                $('#qrCode').attr('src', 'data:image/png;base64,' + qrCode);
                $('#divQrCode').show();
                $('#divUrl').hide();
            } else {
                $('#url').val(uri);
                $('#divQrCode').hide();
                $('#divUrl').show();
            }
            
            $('#regist-device-modal').modal({backdrop: 'static'});
            $('#regist-device-modal').modal('show');

        },
        openRegistUafModal : function() {
            
            $('#regist-uaf-modal').modal({backdrop: 'static'});
            $('#regist-uaf-modal').modal('show');
            
        },
        regist : function() {
            
            var self = this;
            
            var id = $('#userId').val();
            var pw = $('#userPw').val();

            if (id == undefined || id.length == 0) {
                ISP.notify('error', L[210000]);
                return;
            }
            if (pw == undefined || pw.length == 0) {
                ISP.notify('error', L[210001]);
                return;
            }
            
            $.ajax({
                url : '/user/registauthentication/registerUaf',
                type : 'POST',
                dataType : 'json',
                data : {
                    "id" : id,
                    "pw" : pw
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode
                    var resultMessage = data.resultMessage

                    if (resultCode == "280009") {

                        self.elements.$requestId = data.requestId;
                        self.openRegistDeviceModal(data.authCode, data.qrCode, data.uri);
                        
                        return;
                    } else if(resultCode == "280021") {  
                        
                        self.elements.$requestId = data.requestId;
                        self.openRegistUafModal();
                        
                        return;
                    } else {
                        ISP.notify('error', resultMessage);
                        return;
                    }
                },
                error:function(xhr, msg, e){
                }
            });

        },
        complete : function() {
            
            var self = this;
            var id = $('#userId').val();
            var requestId = self.elements.$requestId;
            var url ="";
            
            $.ajax({
                url : "/authentication/uaf/getUafRegResult",
                type : 'POST',
                dataType : 'json',
                data:{
                    id : id,
                    requestId : requestId
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode
                    var resultMessage = data.resultMessage

                    if (resultCode == "280016") {
                        commonAjaxSuccessCallback(L['인증수단등록_UAF_등록_성공']);
                        return;
                    } else {
                        ISP.notify('error', resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                }
            });

        },
        appendEvents : function() {
            var self = this;

            self.elements.$btnDeviceComplete.click(function() {
                self.complete();
            });
            
            self.elements.$btnUafComplete.click(function() {
                self.complete("uaf-insert");
            });
            
            self.elements.$btnUafRePush.click(function() {
                self.regist();
            });
            
        },
        init : function() {
            this.appendEvents();
        }
    });
    
    RegistAuthView.init();
    OtpRegisterView.init();
    UafRegisterView.init();
    
});