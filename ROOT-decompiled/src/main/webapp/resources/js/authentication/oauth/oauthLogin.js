$(function() {

    var props = {
        constants : {},
        elements : {
            $formRegister : $('#form-register'),
            $password : $('#password'),
            $Repassword : $('#re-password'),
            $btnRegist : $('#btn-Regist'),
            $visiblePassword : $('#visible-password'),
            $visibleRePassword : $('#visible-re-password')
        }
    };

    var LoginView = new ISP.View({

        Regist : function() {
            var action = "/authentication/oauth2/naver/loginProcess";
            props.elements.$formRegister.attr('action', action);
            props.elements.$formRegister.attr('method', 'post');
            props.elements.$formRegister.submit();

        },

        appendEvents : function() {
            var self = this;
            var elements = props.elements;

            elements.$btnRegist.click(function () {
                self.Regist();
            });

            elements.$visiblePassword.click(function() {
                elements.$password.toggleClass('active');
                if(elements.$password.hasClass('active')){
                    elements.$visiblePassword.attr('class','glyphicon glyphicon-eye-close form-control-feedback');
                    elements.$password.attr('type','text');
                }else{
                    elements.$visiblePassword.attr('class','glyphicon glyphicon-eye-open form-control-feedback');
                    elements.$password.attr('type','password');
                }
            });

            elements.$visibleRePassword.click(function() {
                elements.$Repassword.toggleClass('active');
                if(elements.$Repassword.hasClass('active')){
                    elements.$visibleRePassword.attr('class','glyphicon glyphicon-eye-close form-control-feedback');
                    elements.$Repassword.attr('type','text');
                }else{
                    elements.$visibleRePassword.attr('class','glyphicon glyphicon-eye-open form-control-feedback');
                    elements.$Repassword.attr('type','password');
                }
            });

        },
        init : function() {
            alert("회원가입을 완료해야 서비스를 이용 할 수 있습니다.")
            this.appendEvents();

        }
    });
    LoginView.init();

});