$(function() {
    
	$('select').select2({ minimumResultsForSearch : Infinity });
	
    var props = {
        constants : {},
        elements : {
            $otp : $('#otp'),
            $formlogin : $('#form-login'),
            $btnLogin : $('#btn-login-idotp'),
            $linkRegisterOtp : $('#link-register-otp'),
            $visiblePassword : $('#visible-password')
        }
    };

    var LoginView = new ISP.View({
        login : function() {

            var id = $('#id').val();
            var otp = $('#otp').val();
            var agentId = $('#agentId').val();
            var otpType = $('#otpType').val();

            if (id == undefined || id.length == 0) {
                alertErrorMessage(L[210000]);
                return;
            }
            if (otp == undefined || otp.length == 0) {
                alertErrorMessage(L[210001]);
                return;
            }

            var action = "/authentication/idotp/loginProcess";
            props.elements.$formlogin.attr('action', action);
            props.elements.$formlogin.attr('method', 'post');
            props.elements.$formlogin.submit();

        },
        appendEvents : function() {
            var self = this;
            var elements = props.elements;

            elements.$otp.keypress(function(e) {
                if ( e.keyCode !== 13 ) return;
                self.login();
            });

            elements.$btnLogin.click(function() {
                self.login();
            });

            elements.$visiblePassword.click(function() {
                elements.$otp.toggleClass('active');
                if(elements.$otp.hasClass('active')){
                    elements.$visiblePassword.attr('class','glyphicon glyphicon-eye-close form-control-feedback');
                    elements.$otp.attr('type','text');
                }else{
                    elements.$visiblePassword.attr('class','glyphicon glyphicon-eye-open form-control-feedback');
                    elements.$otp.attr('type','password');
                }
            });

            elements.$linkRegisterOtp.click(function () {
                var agentId = $('#agentId').val();
                var url = "/authentication/idotp/idOtpRegister.html?&agentId=" + agentId;
                $(location).attr('href',url);
            });
        },
        init : function() {
            this.appendEvents();
        }
    });
    LoginView.init();
});