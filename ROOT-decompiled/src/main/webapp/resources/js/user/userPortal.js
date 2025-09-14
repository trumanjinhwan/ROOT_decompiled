var authRegisterY ={
    "uaf" : L["IAT_인증수단_UAF_재등록"],
    "pin" : L["IAT_인증수단_PIN_재등록"],
    "pattern" : L["IAT_인증수단_PATTERN_재등록"],
    "otp" : L["IAT_인증수단_OTP_재등록"],
    "pki" : L["IAT_인증수단_PKI_재등록"],
    "qr" : L["IAT_인증수단_QR_재등록"]
}

var authRegisterN ={
    "uaf" : L["IAT_인증수단_UAF_미등록"],
    "pin" : L["IAT_인증수단_PIN_미등록"],
    "pattern" : L["IAT_인증수단_PATTERN_미등록"],
    "otp" : L["IAT_인증수단_OTP_미등록"],
    "pki" : L["IAT_인증수단_PKI_미등록"],
    "qr" : L["IAT_인증수단_QR_미등록"]
}

var authTitle ={
    "uaf" : L["IAT_인증수단_UAF"],
    "pin" : L["IAT_인증수단_PIN"],
    "pattern" : L["IAT_인증수단_PATTERN"],
    "otp" : L["IAT_인증수단_OTP"],
    "pki" : L["IAT_인증수단_PKI"],
    "qr" : L["IAT_인증수단_QR"]
}

$(function() {
    function commonAjaxSuccessCallback(message) {
        ISP.notify('success', message);
        setTimeout(function() {
            var url = location.href, idx = -1;
            if ( (idx = url.indexOf('#')) == -1 ) location.reload();
            else location.href = url.substr(0, idx);
        }, 1000);
    }

    $('select').select2({ minimumResultsForSearch : Infinity });

    function authenticateName(pAuthType , pRegister){
        if(pRegister){
            return authRegisterY[pAuthType.toLowerCase()];
        }else{
            return authRegisterN[pAuthType.toLowerCase()];
        }
    }

    function setAuthTitle(pAuth){
        return authTitle[pAuth.toLowerCase()] + " " + L["사용자포털_IAT_인증수단등록"];
    }

    function setAuthBatchTitle(pAuth){
        L['IAT_인증수단팝업_가이드1'].replaceAll("{0}",authTitle[pAuth.toLowerCase()]);
        return L['IAT_인증수단팝업_가이드1'].replaceAll("{0}",authTitle[pAuth.toLowerCase()]);
    }


    var AuthTypeView = new ISP.View({
        model:new ISP.Model({}),
        elements : {
            $btnChangePassword : $('#btn-change-password'),
            $btnSavePassword : $('#btn-save-password'),
            $btnInsertSecurityQna : $('#btn-insert-security-qna'),
            $btnUpdateSecurityQna : $('#btn-update-security-qna'),
            $btnSaveSecurityQna : $('#btn-save-security-qna'),
            $btnVerifyPwAndSecurityQna : $('#btn-verify-pw-and-security-qna'),
            $btnOtpTemporaryNumberSendEmail : $('#btn-temp-otp-send'),
            $btnOtpTemporaryNumber : $('#btn-temp-otp'),
            $btnResetOtpTemporaryNumber : $('#btn-reset-temp-otp-number'),
            $btnChangeOtp : $('#btn-change-otp'),
            $btnInsertPki : $('#btn-insert-pki'),
            $btnUpdatePki : $('#btn-update-pki'),
            $btnInsertUaf : $('#btn-insert-uaf'),
            $btnRemoveUaf : $('#btn-remove-uaf'),
            $btnRemoveUafDevice : $('#btn-remove-uaf-device'),
            $linkLogout : $('#link-logout'),
            $btnRegisterIat : $('#btn-register-iat')



        },
        openChangePasswordModal : function() {
            $('#pw').val('');
            $('#newPw').val('');
            $('#rePw').val('');
            
            $('#change-password-modal').modal({backdrop: 'static'});
            $('#change-password-modal').modal('show');
        },
        clearVerifyPwAndSecurityQnaModal : function() {
            $('#verifyNext').val('');
            $('#userPw').val('');
            $('#securityQuestion option:nth(0)').prop("selected", true).change();
            $('#securityAnswer').val('');
        },
        openVerifyPwAndSecurityQnaModal : function(next) {
            // 보안 질문/답변 등록 여부 확인
            var securityQna = $('#securityQna').val();
            // 등록 안되어있으면 먼저 등록해야 함
            if(securityQna == 'false') {
                alert(L[320022]);
                this.openChangeSecurityQnaModal('insert');
            } else {
                this.clearVerifyPwAndSecurityQnaModal();
                $('#verifyNext').val(next);
                
                // 보안 질문/답변 확인 창 제목 변경
                var isDefaultOtp = $('#isDefaultOtp').val();
                var verifyNext = $('#verifyNext').val();
                // if (verifyNext == 'otp-test' && isDefaultOtp == '1') {
                //     $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_OTP등록']);
                // } else if (verifyNext == 'otp-test' && isDefaultOtp == '0') {
                //     $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_OTP변경']);
                // } else if (verifyNext == 'otp-reset-temp-otp-number') {
                //     $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_임시OTP재발급_타이틀']);
                // } else if (verifyNext == 'otp-show-temp-otp-number') {
                //     $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_임시OTP재발급_임시OTP번호']);
                // } else if (verifyNext == 'pki-insert') {
                //     $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_PKI등록_타이틀_등록']);
                // } else if (verifyNext == 'pki-update') {
                //     $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_PKI등록_타이틀_변경']);
                // } else if (verifyNext == 'uaf-insert') {
                //     $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_UAF_등록_타이틀']);
                // } else if (verifyNext == 'uaf-remove') {
                //     $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_UAF_UAF삭제_타이틀']);
                // } else if (verifyNext == 'uaf-device-remove') {
                //     $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_UAF_device삭제_타이틀']);
                // } else {
                //     $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_비밀번호찾기_타이틀_확인']);
                // }

                if(verifyNext =='iat'){
                    $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_IAT등록_타이틀_등록']);
                } else if (verifyNext == 'pki-insert') {
                    $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_PKI등록_타이틀_등록']);
                } else if (verifyNext == 'pki-update') {
                    $('#verify-pw-and-security-qna-modal-title').html(L['사용자포털_PKI등록_타이틀_변경']);
                }
                $('#verify-pw-and-security-qna-modal').modal({backdrop: 'static'});
                $('#verify-pw-and-security-qna-modal').modal('show');
            }
        },
        verifyPwAndSecurityQna : function() {
            var self = this;

            var userPw = $('#userPw').val();
            var verifyNext = $('#verifyNext').val();
            var securityQuestion = $('#securityQuestion option:selected').val();
            var securityAnswer = $('#securityAnswer').val();

            if (userPw == undefined || userPw.length == 0) {
                ISP.notify('error', L[320019]);
                return;
            }

            if (securityQuestion == undefined || securityQuestion.length == 0) {
                ISP.notify('error', L[320021]);
                return;
            }
            
            if (securityAnswer == undefined || securityAnswer.length == 0) {
                ISP.notify('error', L[320020]);
                return;
            }

            $.ajax({
                url : '/user/portal/verifyPwAndSecurityQna',
                type : 'POST',
                dataType : 'json',
                data : {
                    userPw : userPw,
                    securityQuestion : securityQuestion,
                    securityAnswer : securityAnswer
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode;
                    var resultMessage = data.resultMessage;

                    var databaseMode = $('#databaseMode').val(); 
                    
                    if (resultCode == "000000") {
                        $('#verify-pw-and-security-qna-modal').modal('hide');
                        if(verifyNext =='iat'){
                            IatRegisterView.iatDeviceCheck();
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

                        } else if (verifyNext == 'pki-update') {

                            if (databaseMode == 0 || databaseMode == 2 || databaseMode == 4) {
                                PkiRegisterView.getChallenge();
                                PkiRegisterView.regist();
                            } else {
                                if (confirm(L['사용자포털_PKI등록_외부연동페이지_이동']) == true) {
                                    var url = $('#pkiRegisterPageUrl').val();
                                    window.open(url);
                                }
                            }
                        }
                        // if (verifyNext == 'otp-test') {
                        //     OtpRegisterView.openChangeOtpModal();
                        // } else if (verifyNext == 'otp-reset-temp-otp-number') {
                        //     self.resetTempOtpNumber();
                        // } else if (verifyNext == 'otp-show-temp-otp-number') {
                        //     self.showTempOtpNumber();
                        // } else if (verifyNext == 'pki-insert') {
                        //
                        // 	if (databaseMode == 0 || databaseMode == 2 || databaseMode == 4) {
                        //         PkiRegisterView.getChallenge();
                        //         PkiRegisterView.regist();
                        //     } else {
                        //         if (confirm(L['사용자포털_PKI등록_외부연동페이지_이동']) == true) {
                        //             var url = $('#pkiRegisterPageUrl').val();
                        //             window.open(url);
                        //         }
                        //     }
                        //
                        // } else if (verifyNext == 'pki-update') {
                        //
                        // 	if (databaseMode == 0 || databaseMode == 2 || databaseMode == 4) {
                        //         PkiRegisterView.getChallenge();
                        //         PkiRegisterView.regist();
                        //     } else {
                        //         if (confirm(L['사용자포털_PKI등록_외부연동페이지_이동']) == true) {
                        //             var url = $('#pkiRegisterPageUrl').val();
                        //             window.open(url);
                        //         }
                        //     }
                        //
                        // } else if (verifyNext == 'uaf-insert') {
                        //     UafRegisterView.regist();
                        // } else if (verifyNext == 'uaf-remove') {
                        //     UafRegisterView.remove('uaf-remove');
                        // } else if (verifyNext == 'uaf-device-remove') {
                        //     UafRegisterView.remove('uaf-device-remove');
                        // }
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
        openChangeSecurityQnaModal : function(mode) {
            $('#securityQnaPw').val('');
            $('#securityQnaMode').val(mode);
            $('#nowSecurityQuestion option:nth(0)').prop("selected", true).change();
            $('#nowSecurityAnswer').val('');
            $('#newSecurityQuestion option:nth(0)').prop("selected", true).change();
            $('#newSecurityAnswer').val('');

            if(mode == 'update') {
                $('#now-security-qna').show();
                $('#change-security-qna-modal-title').html(L['사용자포털_비밀번호찾기_타이틀_변경']);
            } else {
                $('#now-security-qna').hide();
                $('#change-security-qna-modal-title').html(L['사용자포털_비밀번호찾기_타이틀_등록']);
            }

            $('#change-security-qna-modal').modal({backdrop: 'static'});
            $('#change-security-qna-modal').modal('show');
            
        },
        openTempOtpModal : function(tempOtpNumber, enableEmailSend) {
            $('#temp_otp').html(tempOtpNumber);

            var email = $('#email').val();

            if(enableEmailSend && email) {
                $('#btn-temp-otp-send').show();
            } else {
                $('#btn-temp-otp-send').hide();
            }

            $('#temp-otp-modal').modal({backdrop: 'static'});
            $('#temp-otp-modal').modal('show');
        },
        showTempOtpNumber : function() {
            var self = this;

            var userPw = $('#userPw').val();
            var securityQuestion = $('#securityQuestion option:selected').val();
            var securityAnswer = $('#securityAnswer').val();

            $.ajax({
                url:'/user/portal/getTemporaryOtpNumberList',
                method:'POST',
                data:{
                    userPw : userPw,
                    securityQuestion : securityQuestion,
                    securityAnswer : securityAnswer
                },
                success : function(data) {
                    var resultCode = data.resultCode;
                    var resultMessage = data.resultMessage;
                    var tempOtpNumber = data.tempOtpNumber;
                    var enableEmailSend = data.enableEmailSend;

                    if (resultCode == "000000") {
                        self.openTempOtpModal(tempOtpNumber, enableEmailSend);
                    } else if (resultCode == "000004") {
                        var agentId = $('#agentId').val();
                        location.href="/login.html?agentId=" + agentId;
                    } else {
                        ISP.notify('error', resultMessage);
                    }
                },
                complete : function() {
                    self.clearVerifyPwAndSecurityQnaModal();
                }
            });
        },
        resetTempOtpNumber : function() {
            var self = this;

            var userPw = $('#userPw').val();
            var securityQuestion = $('#securityQuestion option:selected').val();
            var securityAnswer = $('#securityAnswer').val();
            
            $.ajax({
                url:'/user/portal/resetTempOtpNumber',
                method:'POST',
                data:{
                    userPw : userPw,
                    securityQuestion : securityQuestion,
                    securityAnswer : securityAnswer
                },
                success : function(data) {
                    var resultCode = data.resultCode;
                    var resultMessage = data.resultMessage;
                    var tempOtpNumber = data.tempOtpNumber;
                    var enableEmailSend = data.enableEmailSend;

                    if (resultCode == "230017") {
                        $('#count-temp-otp').html(5);
                        self.openTempOtpModal(tempOtpNumber, enableEmailSend);
                        
                        self.elements.$btnOtpTemporaryNumber.attr('disabled', false);
                        
                    } else if (resultCode == "000004") {
                        var agentId = $('#agentId').val();
                        location.href="/login.html?agentId=" + agentId;
                    } else {
                        ISP.notify('error', resultMessage);
                    }
                },
                complete : function() {
                    self.clearVerifyPwAndSecurityQnaModal();
                }
            });
        },
        sendEmail : function() {

            $.ajax({
                url:'/user/portal/sendTemporaryOtpNumberEmail',
                method:'POST',
                data:{}
            }).success(function(data){
                var resultCode = data.resultCode
                var resultMessage = data.resultMessage

                if (resultCode == "230018") {
                    commonAjaxSuccessCallback(resultMessage);
                } else if (resultCode == "000004") {
                    var agentId = $('#agentId').val();
                    location.href="/login.html?agentId=" + agentId;
                } else {
                    ISP.notify('error', resultMessage);
                }
            });
        },
        changePassword : function() {
            var userId = $('#userId').val();
            var pw = $('#pw').val();
            var newPw = $('#newPw').val();
            var rePw = $('#rePw').val();

            if (pw == undefined || pw.length == 0) {
                ISP.notify('error', L[320007]);
                return;
            }
            if (newPw == undefined || newPw.length == 0) {
                ISP.notify('error', L[320008]);
                return;
            }
            if (rePw == undefined || rePw.length == 0) {
                ISP.notify('error', L[320009]);
                return;
            }

            $.ajax({
                url : '/password/passwordChangeProcess',
                type : 'POST',
                dataType : 'json',
                data:{
                    userId : userId,
                    pw : pw,
                    newPw : newPw,
                    rePw : rePw
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode
                    var resultMessage = data.resultMessage

                    if (resultCode == "320000") {
                        commonAjaxSuccessCallback(resultMessage);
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
        changeSecurityQna : function() {
            var self = this;
            
            var securityQnaPw = $('#securityQnaPw').val();
            var nowSecurityQuestion = $("#nowSecurityQuestion option:selected").val();
            var nowSecurityAnswer = $('#nowSecurityAnswer').val();
            var newSecurityQuestion = $("#newSecurityQuestion option:selected").val();
            var newSecurityAnswer = $('#newSecurityAnswer').val();
            var mode = $('#securityQnaMode').val();

            if (securityQnaPw == undefined || securityQnaPw.length == 0) {
                ISP.notify('error', L[320019]);
                return;
            }
            
            if (mode == 'update' && (nowSecurityQuestion == undefined || nowSecurityQuestion.length == 0)) {
                ISP.notify('error', L[320021]);
                return;
            }
            
            if (mode == 'update' && (nowSecurityAnswer == undefined || nowSecurityAnswer.length == 0)) {
                ISP.notify('error', L[320020]);
                return;
            }
            
            if (newSecurityQuestion == undefined || newSecurityQuestion.length == 0) {
                ISP.notify('error', L[320028]);
                return;
            }

            if (newSecurityAnswer == undefined || newSecurityAnswer.length == 0) {
                ISP.notify('error', L[320027]);
                return;
            }

            $.ajax({
                url : '/user/portal/saveSecurityQna',
                type : 'POST',
                dataType : 'json',
                data:{
                    securityQnaPw : securityQnaPw,
                    nowSecurityQuestion : nowSecurityQuestion,
                    nowSecurityAnswer : nowSecurityAnswer,
                    newSecurityQuestion : newSecurityQuestion,
                    newSecurityAnswer : newSecurityAnswer
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode;
                    var resultMessage = data.resultMessage;

                    if (resultCode == "000000") {
                        if(mode == 'update') {
                            commonAjaxSuccessCallback(L[320017]);
                        } else {
                            commonAjaxSuccessCallback(L[320016]);
                        }
                        return;
                    } else if (resultCode == "000004") {
                        var agentId = $('#agentId').val();
                        location.href="/login.html?agentId=" + agentId;
                    } else {
                        ISP.notify('error', resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                }
            });

        },
        appendEvents: function(){
            var self = this;

            self.elements.$btnResetOtpTemporaryNumber.click(function(){
                var tempOtpCount = $('#tempOtpCount').val();
                if(tempOtpCount != 0) {
                    if(confirm(L['사용자포털_임시OTP_재발급경고']) == false) {
                        return;
                    }
                }

                self.openVerifyPwAndSecurityQnaModal('otp-reset-temp-otp-number');
            });

            self.elements.$btnOtpTemporaryNumber.click(function(){
                self.openVerifyPwAndSecurityQnaModal('otp-show-temp-otp-number');
            });

            self.elements.$btnOtpTemporaryNumberSendEmail.click(function(){
                self.sendEmail();
            });

            self.elements.$btnChangePassword.click(function(){
                
            	var databaseMode = $('#databaseMode').val();
                if (databaseMode == 0 || databaseMode == 3) {
                    self.openChangePasswordModal();
                } else {
                    if (confirm(L['사용자포털_비밀번호변경_외부연동페이지_이동']) == true) {
                        var url = $('#passwordChangePageUrl').val();
                        window.open(url);
                    }
                }
                
            });

            self.elements.$btnSavePassword.click(function(){
                self.changePassword();
            });

            $("input[name=rePw]").keypress(function(event){
                if(event.keyCode == 13){
                    self.changePassword();
                }
            });

            self.elements.$btnInsertSecurityQna.click(function(){
                self.openChangeSecurityQnaModal('insert');
            });

            self.elements.$btnUpdateSecurityQna.click(function(){
                if(confirm(L['사용자포털_비밀번호찾기_변경경고']) == false) {
                    return;
                }
                self.openChangeSecurityQnaModal('update');
            });

            self.elements.$btnSaveSecurityQna.click(function(){
                self.changeSecurityQna();
            });

            $("input[name=newSecurityAnswer]").keypress(function(event){
                if(event.keyCode == 13){
                    self.changeSecurityQna();
                }
            });

            self.elements.$btnVerifyPwAndSecurityQna.click(function(){
                self.verifyPwAndSecurityQna();
            });

            $("input[name=securityAnswer]").keypress(function(event){
                if(event.keyCode == 13){
                    self.verifyPwAndSecurityQna();
                }
            });

            self.elements.$btnChangeOtp.click(function(){
                var mode = $('#isDefaultOtp').val();
                if(mode == 0) {
                    if(confirm(L['사용자포털_OTP등록_변경경고']) == false) {
                        return;
                    }
                }
                self.openVerifyPwAndSecurityQnaModal('otp-test');
            });

            self.elements.$btnRegisterIat.click(function(){
                self.openVerifyPwAndSecurityQnaModal('iat');
            });

            self.elements.$btnInsertPki.click(function(){
                self.openVerifyPwAndSecurityQnaModal('pki-insert');
            });

            self.elements.$btnUpdatePki.click(function(){
                if(confirm(L['사용자포털_PKI등록_변경경고']) == false) {
                    return;
                }
                self.openVerifyPwAndSecurityQnaModal('pki-update')
            });
            
            self.elements.$btnInsertUaf.click(function(){
                self.openVerifyPwAndSecurityQnaModal('uaf-insert');
            });
            
            self.elements.$btnRemoveUaf.click(function(){
            	if(confirm(L['사용자포털_UAF_삭제_경고']) == false) {
                    return;
                }
                self.openVerifyPwAndSecurityQnaModal('uaf-remove');
            });
            
            self.elements.$btnRemoveUafDevice.click(function(){
            	if(confirm(L['사용자포털_UAF_device삭제_경고']) == false) {
                    return;
                }
                self.openVerifyPwAndSecurityQnaModal('uaf-device-remove');
            });

            self.elements.$linkLogout.click(function(){
                var agentId = $('#agentId').val();
                location.href="/logout?agentId=" + agentId;
            });
        },
        init : function(){
            this.appendEvents();
            
            // 비밀번호 찾기 질문/답변 등록 여부 확인
            var securityQna = $('#securityQna').val();
            var type = $('#type').val();
            if(type == "OAUTH"){
                alert(L[300004]);
                $("#auth-div").hide();
                $("#service-div").hide();
            }

            // 등록 안되어있으면 먼저 등록해야 함
            if(securityQna == 'false' && type == "GENERAL") {
                alert(L[320022]);
                this.openChangeSecurityQnaModal('insert');
            }
            
            // IDPW 인증이 외부DB, LDAP 사용이지만 비밀번호 변경 외부 화면이 설정되지 않은 경우 버튼을 비활성화 한다. 
            var databaseMode = $('#databaseMode').val();
            

        	// IDPW 인증이 외부DB, LDAP 사용이지만 비밀번호 변경 외부 화면이 설정되지 않은 경우 버튼을 비활성화 한다. 
            if(databaseMode == '1' || databaseMode == '2' || databaseMode == '4') {
            	var passwordChangePageUrl = $('#passwordChangePageUrl').val();
            	
            	if(!passwordChangePageUrl) {
            		this.elements.$btnChangePassword.attr('disabled', true);
            	}
            }
            
            // PKI 인증이 외부DB 사용이지만 PKI 등록 외부 화면이 설정되지 않은 경우 버튼을 비활성화 한다. 
            if(databaseMode == '1' || databaseMode == '3') {
            	var pkiRegisterPageUrl = $('#pkiRegisterPageUrl').val();
            	
            	if(!pkiRegisterPageUrl) {
            		this.elements.$btnInsertPki.attr('disabled', true);
            	}
            }
        }
    });
    
    var ServiceListView = new ISP.View({
        loadData : function() {
            var sid = $('#sid').val();
            $.getJSON('/user/portal/service/list/' + sid).success($.proxy(this.renderTable, this));
        },
        renderTable : function(serviceList) {
            var targetEl = elements.$ServiceTable.find('tbody').empty();
            _.forEach(serviceList, function(v) {
                var resourceAddBtn;

                if(v.shortCutUrl) {
                    var resourceAddBtn = $('<button />').attr({
                        'class':'btn btn-xs btn-success',
                        'type':'button'
                    })
                    .append($('<i class="fa fa-share">'))
                    .append($('<span>').text(' ' + L['사용자포털_바로가기']));
                    
                    resourceAddBtn.click(function(e) {
                        window.open(v.shortCutUrl, '_blank');
                    })
                }
                
                var tempAuthType = "";
                if(v.dispAuthType != null && v.dispAuthType != undefined){
                    if (v.dispAuthType.indexOf('IDPW') != -1){
                    	tempAuthType = v.dispAuthType.replace('IDPW', 'ID/PW');
                    } else if (v.dispAuthType.indexOf('KERBEROS') != -1){
                    	tempAuthType = v.dispAuthType.replace('KERBEROS', 'Kerberos');   	
    				}else if (v.dispAuthType.indexOf('IDOTP') != -1){
    					tempAuthType = v.dispAuthType.replace('IDOTP', 'ID/OTP');  
    				}else{
                        tempAuthType = v.dispAuthType;
                    }
    				v.dispAuthType = tempAuthType;
                }
                
                var tr = $('<tr/>')
                    .append($('<td/>').append(v.name))
                    .append($('<td/>').append(v.dispAuthType))
                    .append($('<td/>').text(v.serviceType))
                    .append($('<td/>').css('text-align', 'center').append(resourceAddBtn));
                targetEl.append(tr);
            });
        },
        init : function() {
            this.loadData();
        }
    });
    
    var OtpRegisterView = new ISP.View({
        model:new ISP.Model({}),
        elements : {
            $btnVerifyOtpNumber : $('#btn-verify-otp'),
            $btnRegistOtp : $('#btn-regist-otp')
        },
        openChangeOtpModal : function() {
            var mode = $('#isDefaultOtp').val();
            
            $('#clientKey').val('');
            $('#serverKey').val('');
            $('#testOtpNumber').val('');
            
            if(mode == '1') {
                $('#change-otp-modal-title').html(L['사용자포털_OTP등록_타이틀_등록']);
            } else {
                $('#change-otp-modal-title').html(L['사용자포털_OTP등록_타이틀_변경']);
            }
            
            $('#change-otp-modal').modal({backdrop: 'static'});
            $('#change-otp-modal').modal('show');
            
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

            var clientKey = $('#clientKey').val();
            var serverKey = $('#serverKey').val();
            var userPw = $('#userPw').val();
            var securityQuestion = $('#securityQuestion option:selected').val();
            var securityAnswer = $('#securityAnswer').val();
            
            $.ajax({
                url : '/user/portal/registerOtp',
                type : 'POST',
                dataType : 'json',
                data : {
                    "clientKey" : clientKey,
                    "serverKey" : serverKey,
                    "userPw" : userPw,
                    "securityQuestion" : securityQuestion,
                    "securityAnswer" : securityAnswer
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
                    self.clearVerifyPwAndSecurityQnaModal();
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
            
            var pw = $('#userPw').val();
            var securityQuestion = $('#securityQuestion option:selected').val();
            var securityAnswer = $('#securityAnswer').val();
            
            if (pw == undefined || pw.length == 0) {
                ISP.notify('error', L[210001]);
                return;
            }
            
            if (securityQuestion == undefined || securityQuestion.length == 0) {
                ISP.notify('error', L[320021]);
                return;
            }
            
            if (securityAnswer == undefined || securityAnswer.length == 0) {
                ISP.notify('error', L[320020]);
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
                        url:'/user/portal/registerPki',
                        type:'POST',
                        dataType:'json',
                        data : {
                            "challenge" : challenge,
                            "response" : response,
                            "pw" : pw,
                            "securityQuestion" : securityQuestion,
                            "securityAnswer" : securityAnswer
                        },
                        success:function (data) {
                            console.log(data);
                            var resultCode = data.resultCode;
                            var resultMessage = data.resultMessage;
                            
                            if(resultCode == "000000") {
                                commonAjaxSuccessCallback(L['사용자포털_PKI등록_성공']);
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
            $btnRemoveComplete : $('#btn-uaf-remove-complete'),
            $btnDeviceComplete : $('#btn-device-complete'),
            $btnUafComplete : $('#btn-uaf-complete'),
            $btnUafRePush : $('#btn-uaf-repush'),
            $btnUafRemoveRePush : $('#btn-uaf-remove-repush')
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
        openRemoveUafModal : function() {
            
            $('#remove-uaf-modal').modal({backdrop: 'static'});
            $('#remove-uaf-modal').modal('show');
            
        },
        regist : function() {
            
            var self = this;
            
            var pw = $('#userPw').val();
            var securityQuestion = $('#securityQuestion option:selected').val();
            var securityAnswer = $('#securityAnswer').val();

            if (pw == undefined || pw.length == 0) {
                ISP.notify('error', L[210001]);
                return;
            }
            if (securityQuestion == undefined || securityQuestion.length == 0) {
                ISP.notify('error', L[320021]);
                return;
            }
            if (securityAnswer == undefined || securityAnswer.length == 0) {
                ISP.notify('error', L[320020]);
                return;
            }
            
            $.ajax({
                url : '/user/portal/registerUaf',
                type : 'POST',
                dataType : 'json',
                data : {
                    "pw" : pw,
                    "securityQuestion" : securityQuestion,
                    "securityAnswer" : securityAnswer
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
        remove : function(mode) {
            
            var self = this;
            
            var pw = $('#userPw').val();
            var securityQuestion = $('#securityQuestion option:selected').val();
            var securityAnswer = $('#securityAnswer').val();

            if (pw == undefined || pw.length == 0) {
                ISP.notify('error', L[210001]);
                return;
            }
            if (securityQuestion == undefined || securityQuestion.length == 0) {
                ISP.notify('error', L[320021]);
                return;
            }
            if (securityAnswer == undefined || securityAnswer.length == 0) {
                ISP.notify('error', L[320020]);
                return;
            }
            
            var url ="";
            if(mode == 'uaf-remove') {
                url ="/user/portal/removeUaf";
            } else if(mode == 'uaf-device-remove') {
                url ="/user/portal/removeUafDevice";
            } else {
                url ="/user/portal/removeUaf";
            }
            
            $.ajax({
                url : url,
                type : 'POST',
                dataType : 'json',
                data : {
                    "pw" : pw,
                    "securityQuestion" : securityQuestion,
                    "securityAnswer" : securityAnswer
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode
                    var resultMessage = data.resultMessage

                    if (resultCode == "280028") {

                        self.elements.$requestId = data.requestId;
                        self.openRemoveUafModal();
                        return;
                        
                    } else if (resultCode == "280033") {  
                        commonAjaxSuccessCallback(resultMessage);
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
        complete : function(mode) {
            
            var self = this;
            var id = $('#userId').val();
            var requestId = self.elements.$requestId;
            var url ="";

            if(mode == 'uaf-insert') {
                url ="/authentication/uaf/getUafRegResult";
            } else if(mode == 'uaf-remove') {
                url ="/authentication/uaf/getUafDeregResult";
            } else {
                url ="/authentication/uaf/getUafRegResult";
            }
            
            $.ajax({
                url : url,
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
                        commonAjaxSuccessCallback(L['사용자포털_UAF_등록_성공']);
                        return;
                    } else if (resultCode == "280033") {
                            commonAjaxSuccessCallback(L['사용자포털_UAF_삭제_성공']);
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
            
            self.elements.$btnUafRePush.click(function() {
                self.regist();
            });
            
            self.elements.$btnUafComplete.click(function() {
                self.complete("uaf-insert");
            });
            
            self.elements.$btnUafRemoveRePush.click(function() {
                self.remove("uaf-remove");
            });
            
            self.elements.$btnRemoveComplete.click(function() {
                self.complete("uaf-remove");
            });
            
        },
        init : function() {
            this.appendEvents();
        }
    });



    var IatRegisterView = new ISP.View({
        elements : {
            $iatModalType : $('#iat-modal-type'),
            $iatModalDivDeviceRegister : $('#iat-modal-div-device-register'),
            $iatModalDivAuthRegister : $('#iat-modal-div-auth-register'),
            $iatModalDivAuthenticationList : $('#iat-modal-div-authenticationList'),
            $iatModalDivAuthContinue : $("#iat-modal-div-auth-continue"),
            $iatModalDivDeviceCheck : $("#iat-modal-div-device-check"),
            $divAuthTypeList :  $('#divAuthTypeList'),
            $iatModalRequestId : $('#iat-modal-request-id'),
            $btnIatConfirm : $('#btn-iat-confirm'),
            $btnIatDeviceRegister : $('#btn-iat-device-register'),
            $authType : $(".authType"),
            $userId : $("#userId"),
            $iatModalAuthenticationType : $("#iat-modal-authentication-type"),
            $iatModalAuthenticationList : $("#iat-modal-authenticationList"),
            $iatModalGuideDeviceRegister : $("#iat-modal-guide-device-register"),
            $iatModalGuideAuthRegister : $("#iat-modal-guide-auth-register"),
            $iatModalGuideAuthenticationList : $("#iat-modal-guide-authenticationList"),
            $btnIatDeviceRegisterCancel : $("#btn-iat-device-register-cancel")
        },
        iatDeviceCheck : function(){
            this.iatDivClear();
            var params ={};
            params.userId =  this.elements.$userId.val();
            $.ajax({
                url : '/openapi/iat/deviceCheck',
                type : 'POST',
                contentType: "application/json",
                dataType : 'json',
                data:JSON.stringify(params),
                success : function(data) {
                    if(data.code == "SUCCESS"){
                        IatRegisterView.iatAuthenticationList();
                    }else if(data.code == "IAT_DEVICE_REGISTOR_NOTFOUND"){
                        let dataUI = {}
                        dataUI.title = L['IAT_통합기기등록_타이틀'];
                        dataUI.contents = L['IAT_기기등록_로그인_가이드1'];
                        dataUI.btn = L['IAT_기기등록'];
                        dataUI.type= "device-check";
                        IatRegisterView.modalContentsChange(dataUI);
                        IatRegisterView.openRegisterIatModal();
                    }else{
                        ISP.notify('error', data.resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                    ISP.notify('error', xhr.responseJSON.resultMessage);
                    return;
                }
            });
        },
        iatDeviceRegister : function(){
            var params ={};
            params.userId = this.elements.$userId.val();
            params.requestId = this.elements.$iatModalRequestId.val();
            $.ajax({
                url : '/openapi/iat/deviceQrRequest',
                type : 'POST',
                contentType: "application/json",
                dataType : 'json',
                data:JSON.stringify(params),
                success : function(data) {
                    if(data.code =="SUCCESS"){
                        let dataUI = {}
                        dataUI.title = L['IAT_통합기기등록_타이틀'];
                        dataUI.btn = L['IAT_확인'];
                        dataUI.type= "device-register";
                        dataUI.registerQr = data.registerQr;
                        dataUI.requestId = data.requestId;
                        IatRegisterView.modalContentsChange(dataUI);
                    }else{
                        ISP.notify('error', data.msg);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                    ISP.notify('error', xhr.responseJSON.resultMessage);
                    return;
                }
            });
        },
        iatDeviceRegisterResult : function(){
            var params = {};
            params.userId = this.elements.$userId.val();
            params.requestId = this.elements.$iatModalRequestId.val();
            $.ajax({
                url : '/openapi/iat/deviceQrResult',
                type : 'POST',
                contentType: "application/json",
                dataType : 'json',
                data:JSON.stringify(params),
                success : function(data) {
                    if(data.code =="SUCCESS"){
                        IatRegisterView.iatAuthenticationList();
                    }else{
                        ISP.notify('error', data.msg);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                    ISP.notify('error', xhr.responseJSON.resultMessage);
                    return;
                }
            });
        },
        iatAuthenticationList : function(){
            var params = {};
            params.userId=this.elements.$userId.val();
            $.ajax({
                url : '/openapi/iat/authenticationList',
                type : 'POST',
                contentType: "application/json",
                dataType : 'json',
                data:JSON.stringify(params),
                success : function(data) {
                    if(data.code == "SUCCESS"){
                        let dataUI = {}
                        dataUI.title = L['사용자포털_IAT_인증수단등록'];
                        dataUI.btn = L['IAT_확인'];
                        dataUI.type= "authenticationList";
                        dataUI.authenticationTypeList = data.authenticationTypeList;
                        IatRegisterView.modalContentsChange(dataUI);
                        IatRegisterView.openRegisterIatModal();
                    }else{
                        ISP.notify('error', data.resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                    ISP.notify('error', xhr.responseJSON.resultMessage);
                    return;
                }
            });
        },
        iatAuthenticationRegister : function(authenticationType){
            this.elements.$iatModalAuthenticationType.val(authenticationType);
            var params = {};
            params.userId = this.elements.$userId.val();
            params.authenticationType = this.elements.$iatModalAuthenticationType.val();

            $.ajax({
                url : '/openapi/iat/authenticationRegister',
                type : 'POST',
                contentType: "application/json",
                dataType : 'json',
                data:JSON.stringify(params),
                success : function(data) {
                    if(data.resultCode=="000000"){
                        let dataUI = {};
                        dataUI.registerQr = data.registerQr;
                        dataUI.requestId = data.requestId;
                        dataUI.title = setAuthTitle($("#iat-modal-authentication-type").val());
                        dataUI.btn = L['IAT_확인'];
                        dataUI.type= "auth-register";
                        IatRegisterView.modalContentsChange(dataUI);
                    }else{
                        ISP.notify('error', data.resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                    ISP.notify('error', xhr.responseJSON.resultMessage);
                    return;
                }
            });
        },
        iatAuthenticationRegisterResult : function(){
            var params = {};
            params.userId = this.elements.$userId.val();
            params.authenticationType = this.elements.$iatModalAuthenticationType.val();
            params.requestId = this.elements.$iatModalRequestId.val();
            $.ajax({
                url : '/openapi/iat/authenticationRegisterResult',
                type : 'POST',
                contentType: "application/json",
                dataType : 'json',
                data:JSON.stringify(params),
                success : function(data) {
                    if(data.code =="SUCCESS"){
                        let dataUI = {};
                        dataUI.title = L['IAT_인증수단일괄등록_타이틀'];
                        dataUI.contents = setAuthBatchTitle($("#iat-modal-authentication-type").val());
                        dataUI.btn = L['IAT_다른인증수단계속등록'];
                        dataUI.cancelBtn =L['IAT_해당인증수단만등록'];
                        dataUI.type= "auth-continue";
                        IatRegisterView.modalContentsChange(dataUI);
                    }else{
                        ISP.notify('error', data.resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                    ISP.notify('error', xhr.responseJSON.resultMessage);
                    return;
                }
            });
        },
        openRegisterIatModal : function() {
            $('#iat-modal').modal({backdrop: 'static'});
            $('#iat-modal').modal('show');
        },
        modalContentsChange : function(dataUI){
            IatRegisterView.iatDivClear();
            $("#iat-modal-type").val(dataUI.type);
            $("#iat-modal-title").html(dataUI.title);
            $('#btn-iat-device-register').html(dataUI.btn);

            if(dataUI.type =="device-check" || dataUI.type =="auth-continue"){
                $("#iat-modal-"+dataUI.type).html(dataUI.contents);
                if(dataUI.type =="auth-continue"){
                    $("#btn-iat-device-register-cancel").html(dataUI.cancelBtn);
                }
            }else if(dataUI.type == "authenticationList"){
                $('#btn-iat-device-register').hide();
                let authList = dataUI.authenticationTypeList;
                let authBtn = "<button class='authType btn btn-authtype-style' id='btn-$1' type='button'>$1 인증 ($2)</button>";
                $.grep(authList , function(data,index){
                    if(data.authenticationType !="EMAIL"){
                        let authType = data.authenticationType;
                        var resisteryn = data.registered;
                        $("#btn-"+authType).attr('disabled',false);
                        $("#btn-"+authType).text(authenticateName(authType , resisteryn));
                    }
                });
            }else{
                $("#iat-modal-request-id").val(dataUI.requestId);
                $("#iat-qrCode-"+dataUI.type).attr('src', 'data:image/png;base64,' + dataUI.registerQr);
            }
            $("#iat-modal-div-"+dataUI.type).show();
            $("#iat-modal-guide-"+dataUI.type).show();
        },
        iatDivClear : function(){
            this.elements.$iatModalDivDeviceRegister.hide();
            this.elements.$iatModalDivAuthRegister.hide();
            this.elements.$iatModalDivAuthContinue.hide();
            this.elements.$iatModalDivAuthenticationList.hide();
            this.elements.$iatModalDivDeviceCheck.hide();
            this.elements.$btnIatDeviceRegister.show();
            this.elements.$iatModalGuideDeviceRegister.hide();
            this.elements.$iatModalGuideAuthRegister.hide();
            this.elements.$iatModalGuideAuthenticationList.hide();
            this.elements.$btnIatDeviceRegisterCancel.html(L['사용자포털_취소']);
        },
        appendEvents : function() {
            var self = this;
            self.elements.$btnIatDeviceRegister.click(function() {
                var modalType = self.elements.$iatModalType.val();
                if(modalType == "device-check"){
                    IatRegisterView.iatDeviceRegister();
                }else if(modalType == "device-register"){
                    IatRegisterView.iatDeviceRegisterResult();
                }else if(modalType == "auth-register"){
                    IatRegisterView.iatAuthenticationRegisterResult();
                }else if(modalType =="auth-continue"){
                    IatRegisterView.iatAuthenticationList();
                }
            });
            $(document).on("click",".authType",function(){
                var authenticationType = $(this).attr('id').substr(4);
                IatRegisterView.iatAuthenticationRegister(authenticationType);
            });
        },
        init : function() {
            this.appendEvents();
        }
    });
    var elements = {
            $ServiceTable:$('#service-list-table')    
        };

    AuthTypeView.init();
    ServiceListView.init();
    IatRegisterView.init();
    // OtpRegisterView.init();
    // UafRegisterView.init();
});