$(function() {
    
	// 토큰 정보등을 가지고 returnUrl로 forward 한다.
    function sendToken(resultCode, resultMessage, secureToken, secureSessionId,
            returnUrl) {
        console.log("returnUrl : " + returnUrl);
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
            $id : $('#id'),
            $requestId : $('#requestId'),
            $code : $('#code'),
            $formlogin : $('#form-login'),
            $btnLogin : $('#btn-login'),
            $btnAuthComplete : $('#btn-auth-complete'),
            $btnRePush : $('#btn-re-push'),
            $btnRegist : $('#btn-regist')
        }
    };

    var LoginView = new ISP.View({
        login : function() {

        	var self = this;
        	
            var id = $('#id').val();
            var agentId = $('#agentId').val();

            if (id == undefined || id.length == 0) {
                alertErrorMessage(L[210000]);
                return;
            }

            resetErrorMessage();
            
            var action = "/authentication/uaf/requestUafAuth";
            props.elements.$formlogin.attr('action', action);
            props.elements.$formlogin.attr('method', 'post');
            props.elements.$formlogin.submit();

        },
        complete : function(isBlockFirstUser) {
        	
        	var self = this;
        	
        	var id = $('#id').val();
        	
        	var agentId = $('#agentId').val();
        	var requestId = $('#requestId').val();

        	var action = "/authentication/uaf/loginProcess";
            props.elements.$formlogin.attr('action', action);
            props.elements.$formlogin.attr('method', 'post');
            props.elements.$formlogin.submit();

        },
        openAuthModal : function(code) {
            
        	if(code) {
        		$('#div_auth_explanation2').show();
        		$('#div_auth_code').show();
                $('#authCode').val(code);
        	} else {
        		$('#div_auth_explanation2').hide();
        		$('#div_auth_code').hide();
                $('#authCode').val('');
        	}
            
            $('#auth-modal').modal({backdrop: 'static'});
            $('#auth-modal').modal('show');

        },
        appendEvents : function() {
            var self = this;
            var elements = props.elements;
            
            elements.$id.keypress(function(e) {
                if ( e.keyCode !== 13 ) return;
                self.login();
            });

            elements.$btnLogin.click(function() {
                self.login();
            });
            
            elements.$btnRegist.click(function() {
                var agentId = $('#agentId').val();
                var url = "/authentication/uaf/uafRegister.html?agentId=" + agentId;
            	$(location).attr('href',url);
            });
            
            elements.$btnAuthComplete.click(function() {
                self.complete(false);
            });
            
            elements.$btnRePush.click(function() {
            	self.login();
            });
            
        },
        init : function() {
        	
        	var self = this;
            var elements = props.elements;
            
            this.appendEvents();
            
            if(elements.$requestId.val() != '') {
            	self.openAuthModal(elements.$code.val());
                return;
            }
        }
    });
    LoginView.init();
});