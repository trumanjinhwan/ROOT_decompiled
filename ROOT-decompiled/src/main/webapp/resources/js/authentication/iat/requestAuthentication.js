$(function() {

    var props = {
        constants : {},
        elements : {
            $formLogin : $('#form-login'),
            $userId : $('#userId'),
            $btnConfirm : $('#btn-confirm'),
            $btnAuthRequest: $('#btn-auth-request'),
            $btnExit : $('#btn-exit'),
            $btnAgainDeviceRegister : $('#btn-again-device-register'),
            $divEmailAuth : $('#div-email-auth'),
            $authenticationList :$("#authenticationList"),
        }
    };

    var iatLoginView = new ISP.View({
        confirm : function() {
            var id = props.elements.$userId.val();
            if (id == undefined || id.length == 0) {
                alertErrorMessage(L[210000]);
                return;
            }
            var url = "/authentication/iat/authenticationList.html";
            props.elements.$authenticationList.val(modelAuthenticationList);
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
            elements.$btnAuthRequest.click(function(){
                self.confirm();
            });
            elements.$btnAgainDeviceRegister.click(function(){
                var url = "/authentication/iat/deviceRegisterIdentification.html";
                elements.$formLogin.attr('action', url);
                elements.$formLogin.attr('method', 'post');
                elements.$formLogin.submit();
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