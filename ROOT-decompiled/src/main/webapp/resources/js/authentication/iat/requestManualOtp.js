$(function() {
    var props = {
        constants : {},
        elements : {
            $formLogin : $('#form-login'),
            $userId : $('#userId'),
            $btnExit : $('#btn-exit'),
            $divEmailAuth : $('#div-email-auth'),
            $btnAgainManualOtpRegister : $('#btn-again-manual-otp-register'),
            $btnManualOtpRequest : $("#btn-manual-otp-request"),
        }
    };

    var iatLoginView = new ISP.View({
        confirm : function() {
            var id = props.elements.$userId.val();
            if (id == undefined || id.length == 0) {
                alertErrorMessage(L[210000]);
                return;
            }

            var url = "/authentication/iat/manualOtpAuthentication.html";
            props.elements.$formLogin.attr('action', url);
            props.elements.$formLogin.attr('method', 'post');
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
            elements.$btnAgainManualOtpRegister.click(function(){
                var url = "/authentication/iat/manualOtpRegisterIdentification.html";
                elements.$formLogin.attr('action', url);
                elements.$formLogin.attr('method', 'post');
                elements.$formLogin.submit();
            });
            elements.$btnManualOtpRequest.click(function(){
                self.confirm();
            });
            elements.$divEmailAuth.children('a').click(function(){
                var url = "/authentication/iat/emailRequest.html";
                elements.$formLogin.attr('action', url);
                elements.$formLogin.attr('method', 'post');
                elements.$formLogin.submit();
            });
            elements.$btnExit.click(function(){
                props.elements.$formLogin.attr('action', '/authentication/iat/iatLogout.html?agentId='
                    + $('#agentId').val());
                props.elements.$formLogin.submit();
            });
        },
        init : function() {
            this.appendEvents();
        }
    });
    iatLoginView.init();
});