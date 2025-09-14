$(function() {

    $('select').select2({ minimumResultsForSearch : Infinity });
    
    // 토큰 정보등을 가지고 returnUrl로 forward 한다.
	function loginPage(agentId) {
        var form = $('<form action="/authentication/otp/otpLogin.html" method="post">'
                + '<input type="hidden" name="agentId" value="' + agentId
                + '" />' + '</form>');
        $('body').append(form);
        form.submit();
    }

    var props = {
        constants : {},
        elements : {
            $securityAnswer : $('#securityAnswer'),
            $btnVerify : $('#btn-verify'),
            $btnCancel : $('#btn-cancel'),
            $btnLogin : $('#btn-login')
        }
    };

    var LoginView = new ISP.View({
        getTemporaryOtpNumber : function() {
            var userId = $('#userId').val();
            var userPw = $('#userPw').val();
            var securityQuestion = $('#securityQuestion').val();
            var securityAnswer = $('#securityAnswer').val();

            resetErrorMessage();

            if (userPw == undefined || userPw.length == 0) {
                alertErrorMessage(L[210001]);
                return;
            }
            if (securityQuestion == undefined || securityQuestion.length == 0) {
                alertErrorMessage(L[320021]);
                return;
            }
            if (securityAnswer == undefined || securityAnswer.length == 0) {
                alertErrorMessage(L[320020]);
                return;
            }

            $.ajax({
                url : '/authentication/otp/getTemporaryOtpNumber',
                type : 'POST',
                dataType : 'json',
                data : {
                    userId : userId,
                    userPw : userPw,
                    securityQuestion : securityQuestion,
                    securityAnswer : securityAnswer
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode;
                    var resultMessage = data.resultMessage;

                    if (resultCode == "000000") {
                    	$('#verify-pw-and-security-qna').hide();
                        $('#temp-otp-number-title').html(L["임시OTP발급_타이틀"]);

                        $('#tempOtpNumberCnt').html(data.tempOtpNumberCnt);
                        $('#tempOtpNumber').val(data.tempOtpNumber);

                        $('#div-btn-login').attr("class", "col-xs-offset-5 col-xs-7");
                        $('#btn-login').html(L["임시OTP발급_OTP로그인바로가기"]);

                        $('#temp-otp-number-fail').hide();
                        $('.temp-otp-number-success').show();
                        $('#div-btn-login').show();
                    } else if(resultCode == "230021") {
                        $('#temp-otp-number-title').html(L["임시OTP발급실패_타이틀"]);

                        $('#div-btn-login').attr("class", "col-xs-offset-8 col-xs-4");
                        $('#btn-login').html(L["임시OTP발급실패_확인_버튼"]);

                        $('#temp-otp-number-fail').show();
                        $('.temp-otp-number-success').hide();
                        $('#div-btn-login').show();
                        
                    } else {
                    	alertErrorMessage(resultMessage);
                    }

                    return;
                }
            });
        },
        appendEvents : function() {
            var self = this;
            var elements = props.elements;
            
            elements.$securityAnswer.keypress(function(e) {
                if ( e.keyCode !== 13 ) return;
                self.getTemporaryOtpNumber();
            });

            elements.$btnVerify.click(function() {
                self.getTemporaryOtpNumber();
            });

            elements.$btnLogin.click(function() {
            	var agentId = $('#agentId').val();
            	loginPage(agentId);
            });

            elements.$btnCancel.click(function() {
            	var agentId = $('#agentId').val();
            	loginPage(agentId);
            });
        },
        init : function() {
            this.appendEvents();

            $('#temp-otp-number-title').html(L["사용자포털_비밀번호찾기_타이틀_확인"]);

            $('#temp-otp-number-fail').hide();
            $('.temp-otp-number-success').hide();
            $('#div-btn-login').hide();
        }
    });

    LoginView.init();

});