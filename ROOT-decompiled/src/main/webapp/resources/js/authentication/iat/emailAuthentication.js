$(function() {

    var props = {
        constants : {},
        elements : {
            $formLogin : $('#form-login'),
            $userId : $('#userId'),
            $emailNumber : $("#email-number"),
            $btnExit : $("#btn-exit"),
            $agentId : $("#agentId"),
            $requestId :$("#requestId"),
            $btnConfirm :$("#btn-confirm"),
            $authCode:$("#authCode"),
        }
    };

    var iatLoginView = new ISP.View({
        confirm : function() {
            var id = props.elements.$userId.val();
            var authCode = props.elements.$authCode.val();
            if (id == undefined || id.length == 0) {
                alertErrorMessage(L[210000]);
                return;
            }
            if(authCode == undefined || authCode.length ==0){
                alertErrorMessage(L['IAT_EMAIL_인증번호_체크']);
                return;
            }
            props.elements.$formLogin.attr('action','/authentication/iat/email/loginProcess');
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
            elements.$btnConfirm.click(function() {
                self.confirm();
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