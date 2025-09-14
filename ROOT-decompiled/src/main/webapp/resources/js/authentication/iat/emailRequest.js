$(function() {

    var props = {
        constants : {},
        elements : {
            $formLogin : $('#form-login'),
            $userId : $('#userId'),
            $btnEmailAuthenticationRequest : $("#btn-email-authentication-request"),
            $agentId : $("#agentId"),
            $btnExit : $("#btn-exit"),
            $requestId : $("#requestId"),
        }
    };

    var iatLoginView = new ISP.View({
        confirm : function() {
            var id = props.elements.$userId.val();
            if (id == undefined || id.length == 0) {
                alertErrorMessage(L[210000]);
                return;
            }
            var url = "/authentication/iat/emailAuthentication.html";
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
            elements.$btnEmailAuthenticationRequest.click(function() {
                var userId = elements.$userId.val();
                $.ajax({
                    url : '/authentication/iat/email/requestAuthentication',
                    type : 'POST',
                    dataType : 'json',
                    data : {
                        "userId" : userId
                    },
                    success : function(data) {
                        if(data.code == "000000") {
                            elements.$requestId.val(data.requestId);
                            self.confirm();
                        }else{
                            console.log("getAuthenticationResultFail");
                        }
                    },
                    error : function(xhr, msg, e) {
                        clearInterval(AUTHENTICATION_RESULT_TIMER);
                        // alertErrorMessage(L[250010]);
                    }
                });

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