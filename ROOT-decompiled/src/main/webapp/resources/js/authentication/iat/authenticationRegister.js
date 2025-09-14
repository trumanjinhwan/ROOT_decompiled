var authTitle ={
    "uaf" : L["IAT_인증수단_UAF"],
    "pin" : L["IAT_인증수단_PIN"],
    "pattern" : L["IAT_인증수단_PATTERN"],
    "otp" : L["IAT_인증수단_OTP"],
    "pki" : L["IAT_인증수단_PKI"],
    "qr" : L["IAT_인증수단_QR"]
}

$(function() {
    // function loginPage() {
    //     props.elements.$formRegister.attr('action', '/authentication/iat/authenticationList.html');
    //     props.elements.$formRegister.submit();
    // }
    //
    // function authContinuePage() {
    //     props.elements.$formRegister.attr('action', '/authentication/iat/authenticationRegisterContinue');
    //     props.elements.$formRegister.submit();
    // }

    function setAuthTitle(pAuth){
        $("#register-title").text(authTitle[pAuth] + " " + L["IAT_인증수단등록"]);
        $("#pop-register-content").html(setAuthBatchTitle(pAuth));
    }

    function setAuthBatchTitle(pAuth){
        L['IAT_인증수단팝업_가이드1'].replace("{0}",authTitle[pAuth.toLowerCase()]);
        return L['IAT_인증수단팝업_가이드1'].replace("{0}",authTitle[pAuth.toLowerCase()]);
    }

    let props = {
        constants : {},
        elements : {
            $requestIdTemp : '',
            $btnRegistrationResult : $('#btn-registrationResult'),
            $agentId : $('#agentId').val(),
            $userId : $('#userId').val(),
            $qrCode : $('#qrCode'),
            $btnBack : $('#btn-back'),
            $authenticationType : $('#authenticationType'),
            $modalAuthRegister : $("#authentication-register-modal"),
            $modalBtnExit : $("#btn-modal-exit"),
            $modalBtnAuthContinue : $("#btn-modal-authContinue"),
            $formRegister : $("#form-register"),
            $authPop : $("#authPop"),
            $btnPopupClose :$("#btn-popup-close")
        }
    };

    let RegisterView = new ISP.View({
        registrationResult : function() {

            resetErrorMessage();

            var authenticationType = props.elements.$authenticationType.val();
            var url = "/authentication/iat/" + authenticationType.toLowerCase() + "/getRegistrationResult";
            $.ajax({
                url : url,
                type : 'POST',
                dataType : 'json',
                data : {
                    agentId : props.elements.$agentId,
                    userId : props.elements.$userId,
                    requestId : props.elements.$requestIdTemp
                },
                success : function(data) {
                    if (data.code === "SUCCESS" || data.resultCode === "000000") {
                        //alert(L[230010]);
                        RegisterContinueModalView.openModalCheck();
                    } else {
                        // alert(data.resultMessage);
                        alertErrorMessage(data.resultMessage);
                    }
                },
                error : function(request){
                    // alert(request.responseText);
                    alertErrorMessage(request.responseText);
                }
            });

        },
        requestRegistration : function() {
        	var authenticationType = props.elements.$authenticationType.val();
            var url = "/authentication/iat/" + authenticationType.toLowerCase() + "/requestRegistration";
            $.ajax({
                url : url,
                type : 'POST',
                dataType : 'json',
                data : {
                    agentId : props.elements.$agentId,
                    userId : props.elements.$userId
                },
                success : function(data) {
                    if (data.code === "SUCCESS" || data.resultCode === "000000") {
                        props.elements.$qrCode.attr('src', 'data:image/png;base64,' + data.registerQr);
                        props.elements.$requestIdTemp = data.requestId;
                    } else {
                        // alert(data.resultMessage);
                        alertErrorMessage(data.resultMessage);
                    }
                },
                error : function(request){
                    // alert(request.responseText);
                    alertErrorMessage(request.responseText);
                }
            });
        },
        appendEvents : function() {
            let self = this;
            let elements = props.elements;

            elements.$btnRegistrationResult.click(function() {
                self.registrationResult();
            });

            elements.$btnBack.click(function () {
                // RegisterContinueModalView.openModal();
                props.elements.$formRegister.attr('action', '/authentication/iat/iatLogout.html');
                props.elements.$formRegister.submit();
            });

            elements.$btnPopupClose.click(function(){
                props.elements.$formRegister.attr('action', '/authentication/iat/authenticationList.html');
                props.elements.$formRegister.submit();
            });

        },
        init : function() {
            this.appendEvents();
            this.requestRegistration();

        }
    });

    var RegisterContinueModalView = new ISP.View({
        openModal : function(){
            props.elements.$modalAuthRegister.modal({backdrop: 'static'});
            props.elements.$modalAuthRegister.modal('show');
        },
        openModalCheck : function(){
            var url = "/authentication/iat/authenticationContinue"
            $.ajax({
                url : url,
                type : 'POST',
                dataType : 'json',
                data : {
                    agentId : props.elements.$agentId,
                    userId : props.elements.$userId
                },
                success : function(data) {
                    if (data.code === "exist") {
                        props.elements.$authenticationType.val(data.authenticationType);
                        props.elements.$authPop.addClass('active');
                    }else if(data.code ==="notExist"){
                        props.elements.$formRegister.attr('action', '/authentication/iat/authenticationList.html');
                        props.elements.$formRegister.submit();
                    }else{
                        // alert(data.resultMessage);
                        alertErrorMessage(data.resultMessage);
                    }
                },
                error : function(request){
                    // alert(request.responseText);
                    alertErrorMessage(request.responseText);
                }
            });
        },
        appendEvents : function(){
            let self = this;
            let elements = props.elements;
            elements.$modalBtnExit.click(function() {
                // props.elements.$modalAuthRegister.modal('hide');
                props.elements.$formRegister.attr('action', '/authentication/iat/authenticationList.html');
                props.elements.$formRegister.submit();
            });

            elements.$modalBtnAuthContinue.click(function () {
                // props.elements.$modalAuthRegister.modal('hide');
                props.elements.$formRegister.attr('action', '/authentication/iat/authenticationRegister.html');
                props.elements.$formRegister.submit();
            });
        },
        init : function(){
            this.appendEvents();
        }
    });
    setAuthTitle($('#authenticationType').val());
    RegisterView.init();
    RegisterContinueModalView.init();

});