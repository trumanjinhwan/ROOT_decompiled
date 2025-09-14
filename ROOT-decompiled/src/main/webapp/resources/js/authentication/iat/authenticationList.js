$(function() {

    let AUTHENTICATION_RESULT_TIMER;
    let AUTHENTICATION_RESULT_TIMER_START = true;

    function otpAuthenticate(agentId, userId,requestId,otpNumber) {
        let form = $(
            '<form action="/authentication/iat/otp/loginProcess" method="post">'
            + '<input type="hidden" name="agentId" value="' + agentId + '" />'
            + '<input type="hidden" name="userId" value="' + userId + '" />'
            + '<input type="hidden" name="requestId" value="' + requestId + '" />'
            + '<input type="hidden" name="otpNumber" value="' + otpNumber + '" />'
            + '</form>');
        $('body').append(form);
        form.submit();
    }
    function appAuthenticate(agentId, userId,requestId) {
        let form = $(
            '<form action="/authentication/iat/app/loginProcess" method="post">'
            + '<input type="hidden" name="agentId" value="' + agentId + '" />'
            + '<input type="hidden" name="userId" value="' + userId + '" />'
            + '<input type="hidden" name="requestId" value="' + requestId + '" />'
            + '</form>');
        $('body').append(form);
        form.submit();
    }
    function deviceAgainRegisterPage(agentId, userId){
        let form = $(
            '<form action="/authentication/iat/deviceRegisterIdentification.html" method="post">'
            + '<input type="hidden" name="agentId" value="' + agentId + '" />'
            + '<input type="hidden" name="userId" value="' + userId + '" />'
            + '</form>');
        $('body').append(form);
        form.submit();
    }
    function initPage(agentId, userId){
        let form = $(
            '<form action="/authentication/iat/iatLogout.html" method="post">'
            + '<input type="hidden" name="agentId" value="' + agentId + '" />'
            + '<input type="hidden" name="userId" value="' + userId + '" />'
            + '</form>');
        $('body').append(form);
        form.submit();
    }

    function appAuthenticateResult(userId,agentId,requestId){
        $.ajax({
            url : '/authentication/iat/app/getAuthenticationResult',
            type : 'POST',
            dataType : 'json',
            data : {
                "requestId" : requestId
            },
            success : function(data) {
                if(data.code == "SUCCESS") {
                    clearInterval(AUTHENTICATION_RESULT_TIMER);
                    $("#btn-app-authentication").trigger("click");
                }else{
                    console.log("getAuthenticationResultFail");
                }
            },
            error : function(xhr, msg, e) {
                clearInterval(AUTHENTICATION_RESULT_TIMER);
                // alertErrorMessage(L[250010]);
            }
        });
    }

    var props = {
        constants : {},
        elements : {
            $userId : $('#userId'),
            $agentId : $('#agentId'),
            $formLogin :$("#form-login"),
            $btnOtpAuthenticate :$("#btn-otp-authenticate"),
            $requestId :$("#requestId"),
            $otpNumber : $("#otp-number"),
            $btnAppAuthentication : $("#btn-app-authentication"),
            $labelRequestAuthentication :$("#label-request-authentication"),
            $labelOtpAuthentication : $("#label-otp-authentication"),
            $labelQrAuthentication : $("#label-qr-authentication"),
            $labelManualAuthentication : $("#label-manual-authentication"),
            $authenticationResultCycle : $("#authenticationResultCycle"),
            $authenticationResultCnt : $("#authenticationResultCnt"),
        }
    };
    var iatLoginView = new ISP.View({
        appendEvents : function() {
            var self = this;
            var elements = props.elements;
            if(elements.$userId.val() == ""){
                elements.$userId.prop('readonly',false);
            }
            elements.$userId.keypress(function(event){
                if(event.keyCode == 13){
                    self.confirm();
                }
            });
            elements.$btnOtpAuthenticate.click(function(){
                let otpNumber = elements.$otpNumber.val();
                let userId = elements.$userId.val();
                let agentId = elements.$agentId.val();
                let requestId = elements.$requestId.val();

                if (otpNumber === undefined || otpNumber.length === 0) {
                    // alert(L[230007]);
                    alertErrorMessage(L['IAT_OTP_OTP번호_체크']);
                    return;
                }
                otpAuthenticate(agentId, userId,requestId,otpNumber);
            });

            elements.$btnAppAuthentication.click(function(){
                let userId = elements.$userId.val();
                let agentId = elements.$agentId.val();
                let requestId = elements.$requestId.val();
                appAuthenticate(agentId, userId,requestId);
            });

            $("input[name=btn-exit]").click(function(){
                initPage(elements.$agentId.val(), elements.$userId.val());
            });
            $("input[name=btn-again-device-register]").click(function(){
                deviceAgainRegisterPage(elements.$agentId.val(), elements.$userId.val());
            });
            elements.$labelManualAuthentication.click(function(){
                self.setIntervalStart();
            });
            elements.$labelRequestAuthentication.click(function(){
                self.setIntervalStart();
            })
            elements.$labelOtpAuthentication.click(function(){
                self.setIntervalStop();
            })
            elements.$labelQrAuthentication.click(function(){
                self.setIntervalStart();
            })
        },
        setIntervalStart : function(){
            let userId = props.elements.$userId.val();
            let agentId = props.elements.$agentId.val();
            let requestId = props.elements.$requestId.val();
            let cnt = 0;
            let runCycle = Number(props.elements.$authenticationResultCycle.val()) * 1000;
            let limitCycle = Number(props.elements.$authenticationResultCnt.val());
            AUTHENTICATION_RESULT_TIMER_START = true;
            if(AUTHENTICATION_RESULT_TIMER == undefined){
                AUTHENTICATION_RESULT_TIMER = setInterval(function(){
                    if(cnt == limitCycle){
                        AUTHENTICATION_RESULT_TIMER_START = false;
                    }
                    if(AUTHENTICATION_RESULT_TIMER_START){
                        appAuthenticateResult(userId,agentId,requestId);
                    }else{
                        clearInterval(AUTHENTICATION_RESULT_TIMER);
                    }
                    cnt = cnt + 1;
                },runCycle);
            }
        },
        setIntervalStop: function(){
            clearInterval(AUTHENTICATION_RESULT_TIMER);
            AUTHENTICATION_RESULT_TIMER = undefined;
        },
        setLabel: function(){
            var elements = props.elements;
            $.each(modelAuthenticationList,function(index,value){
                if(value.toLowerCase() == "otp"){
                    elements.$labelOtpAuthentication.show();
                }else if(value.toLowerCase() =="qr"){
                    elements.$labelQrAuthentication.show();
                }
            });
        },
        init : function() {
            this.appendEvents();
            this.setIntervalStart();
            this.setLabel();
        }

    });
    iatLoginView.init();
});