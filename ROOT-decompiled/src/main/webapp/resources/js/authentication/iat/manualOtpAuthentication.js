$(function() {

    var props = {
        constants : {},
        elements : {
            $formLogin : $('#form-login'),
            $userId : $('#userId'),
            $otpNumber : $("#otp-number"),
            $btnExit : $("#btn-exit"),
            $manualOtpAgainRegister : $("#manual-otp-again-register"),
            $requestId : $("#requestId"),
            $agentId : $("#agentId"),
            $btnConfirm : $("#btn-confirm"),
        }
    };

    var iatLoginView = new ISP.View({
        confirm : function() {
            var id = props.elements.$userId.val();
            if (id == undefined || id.length == 0) {
                alertErrorMessage(L[210000]);
                return;
            }
            props.elements.$formLogin.attr('action','/authentication/iat/manualotp/loginProcess');
            props.elements.$formLogin.submit();
        },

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
            elements.$btnConfirm.click(function(){
                self.confirm();
            });
            elements.$btnExit.click(function(){
                props.elements.$formLogin.attr('action', '/authentication/iat/iatLogout.html?agentId='
                    + $('#agentId').val());
                props.elements.$formLogin.submit();
            });
            elements.$manualOtpAgainRegister.click(function(){
                elements.$formLogin.attr('action', '/authentication/iat/manualOtpRegisterIdentification.html');
                elements.$formLogin.attr('method', 'post');
                elements.$formLogin.submit();
            });

        },

        init : function() {
            this.appendEvents();
        }

    });
    iatLoginView.init();
});