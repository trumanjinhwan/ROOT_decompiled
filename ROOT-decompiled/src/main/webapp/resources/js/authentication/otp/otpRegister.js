$(function() {

    $('select').select2({ minimumResultsForSearch : Infinity });

    // 토큰 정보등을 가지고 returnUrl로 forward 한다.
    function sendToken(resultCode, resultMessage, secureToken, secureSessionId,
            returnUrl) {
        //console.log("returnUrl : " + returnUrl);
        var form = $('<form action="' + returnUrl + '" method="post">'
                + '<input type="hidden" name="resultCode" value="' + resultCode
                + '" />' + '<input type="hidden" name="resultMessage" value="'
                + resultMessage + '" />'
                + '<input type="hidden" name="secureToken" value="' + secureToken
                + '" />' + '<input type="hidden" name="secureSessionId" value="'
                + secureSessionId + '" />' + '</form>');

        $('body').append(form);
        form.submit();
    }

    var props = {
        constants : {},
        elements : {
            $formRegister : $('#form-register'),
            $btnTest : $('#btn-test'),
            $btnVerifyOtpNumber : $('#btn-verifyOtpNumber'),
            $testOtpNumber : $('#testOtpNumber'),
            $clientKey : $('#clientKey'),
            $btnRegist : $('#btn-regist'),
            $visiblePassword : $('#visible-password')
        }
    };

    var RegisterView = new ISP.View({
        generateServerKey : function() {
            
            resetErrorMessage();

            $.ajax({
                url : '/authentication/otp/generateServerKey',
                type : 'POST',
                dataType : 'json',
                data : {},
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode
                    var resultMessage = data.resultMessage
                    var serverKey = data.serverKey

                    if (resultCode == "000000") {
                        // 일련번호 설정
                        $('#serverKey').val(serverKey);
                        //$('#clientKey').attr("disabled","disabled");
                        $('#divOtpNumberTest').show();
                        $('#otp_step').html(L['OTP등록_STEP2']);
                        $('#div_btn-generateServerKey').hide();
                        $('#div_btn-test').show();
                        return;
                    } else {
                        alertErrorMessage(resultMessage);
                        return;
                    }
                },
                error:function(xhr, msg, e){
                }
            });

        },
        test : function() {

            var clientKey = $('#clientKey').val();
            var serverKey = $('#serverKey').val();

            resetErrorMessage();

            if (clientKey == undefined || clientKey.length == 0) {
                alertErrorMessage(L[230002]);
                return;
            }
            if (serverKey == undefined || serverKey.length == 0) {
                alertErrorMessage(L[230003]);
                return;
            }

            $('#divOtpNumberTest').show();

        },
        verifyOtpNumber : function() {

            var clientKey = $('#clientKey').val();
            var serverKey = $('#serverKey').val();
            var testOtpNumber = $('#testOtpNumber').val();

            //console.log(clientKey);
            //console.log(serverKey);
            //console.log(testOtpNumber);

            resetErrorMessage();

            if (clientKey == undefined || clientKey.length == 0) {
                alertErrorMessage(L[230002]);
                return;
            }
            if (serverKey == undefined || serverKey.length == 0) {
                alertErrorMessage(L[230003]);
                return;
            }
            if (testOtpNumber == undefined || testOtpNumber.length == 0) {
                alertErrorMessage(L[230007]);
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
                    //console.log(data);
                    var resultCode = data.resultCode
                    var resultMessage = data.resultMessage

                    if (resultCode == "230006") {
                        //alertSuccessMessage(resultMessage);
                        $('#divOtpNumberTest').hide();
                        $('#testOtpNumber').val("");
                        $('#testFlag').val("true");
                        $('#clientKey').attr('disabled', 'disabled');
                        $('#otp_step').html(L['OTP등록_STEP3']);
                        $('#div_btn-test').hide();
                        $('#div_btn-regist').show();
                        return;
                    } else {
                        alertErrorMessage(resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                }
            });

        },
        regist : function() {
            
            var clientKey = $('#clientKey').val();
            var testFlag = $('#testFlag').val();
            //console.log("testFlag : " + testFlag);

            resetErrorMessage();
            
            if (clientKey == undefined || clientKey.length == 0) {
                alertErrorMessage(L[230002]);
                return;
            }
            if (testFlag != "true") {
                alertErrorMessage(L[230008]);
                return;
            }

            var agentId = $('#agentId').val();
            var clientKey = $('#clientKey').val();
            var serverKey = $('#serverKey').val();

            $.ajax({
                url : '/authentication/otp/registerProcess',
                type : 'POST',
                dataType : 'json',
                data : {
                    "clientKey" : clientKey,
                    "serverKey" : serverKey,
                    "agentId" : agentId,
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode
                    var resultMessage = data.resultMessage

                    if (resultCode == "230010") {
                        // returnURL로 이동하기
                        //alert(resultMessage);
                        sendToken(resultCode, resultMessage, '', '',
                                data.returnUrl);
                    } else {
                        alertErrorMessage(resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                }
            });

        },
        appendEvents : function() {
            var self = this;
            var elements = props.elements;

            elements.$btnRegist.click(function() {
                self.regist();
            });

            elements.$btnTest.click(function() {
                self.test();
            });
            
            elements.$testOtpNumber.keydown(function(e) {
                if ( e.keyCode !== 13 ) return;
                self.verifyOtpNumber();
            });

            elements.$btnVerifyOtpNumber.click(function() {
                self.verifyOtpNumber();
            });
            
            // 공백 입력 막음
            elements.$testOtpNumber.keydown(function(e) {
                if(e.which == 32){
                    return false;
                }
            });

            elements.$visiblePassword.click(function() {
                elements.$testOtpNumber.toggleClass('active');
                if(elements.$testOtpNumber.hasClass('active')){
                    elements.$visiblePassword.attr('class','glyphicon glyphicon-eye-close form-control-feedback');
                    elements.$testOtpNumber.attr('type','text');
                }else{
                    elements.$visiblePassword.attr('class','glyphicon glyphicon-eye-open form-control-feedback');
                    elements.$testOtpNumber.attr('type','password');
                }
            });

            elements.$testOtpNumber.bind('paste', function() {
                var OtpNumberEle = this;
                setTimeout(function () {
                    var value = $(OtpNumberEle).val();
                    if(value.length > 0){
                        elements.$testOtpNumber.val(value.replace(/ /g, ''));
                    }
                }, 100);
            });
        },
        init : function() {
            this.appendEvents();
            this.generateServerKey();
            
            $('#testFlag').val(false);
            //$('#divOtpNumberTest').hide();
            //$('#div_btn-test').hide();
            $('#div_btn-regist').hide();
            
        }
    });

    RegisterView.init();
});