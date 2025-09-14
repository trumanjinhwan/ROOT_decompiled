$(function() {

    function loginProcess(agentId, userId, pw){
        let form = $(
            '<form action="/authentication/iat/saveSession.html" method="post">'
            + '<input type="hidden" name="agentId" value="' + agentId + '" />'
            + '<input type="hidden" name="userId" value="' + userId + '" />'
            + '<input type="hidden" name="pw" value="' + pw + '" />'
            + '<input type="hidden" name="returnUrl" value="manualOtpRegister.html" />'
            + '</form>');
        $('body').append(form);
        form.submit();
    }

    var props = {
        constants : {},
        elements : {
            $userId : $('#userId'),
            $agentId : $('#agentId'),
            $btnConfirm : $('#btn-confirm'),
            $authPop : $("#auth-pop"),
            $btnAppStoreLink : $("#btn-app-store-link"),
            $btnPopupClose :$("#btn-popup-close"),
            $formLogin :$("#form-login"),
            $btnExit :$("#btn-exit"),
            $pw :$("#pw"),
        }
    };

    var iatLoginView = new ISP.View({
        confirm : function() {
            var id = props.elements.$userId.val();
            var pw = props.elements.$pw.val();
            var agentId = props.elements.$agentId.val();
            if (id == undefined || id.length == 0) {
                alertErrorMessage(L[210000]);
                return;
            }
            if (pw == undefined || pw.length == 0) {
                // alert(L[210001]);
                alertErrorMessage(L[210001]);
                return;
            }
            $.ajax({
                url : '/authentication/iat/verifyIdPw',
                type : 'POST',
                dataType : 'json',
                data : {
                    "userId" : id,
                    "pw" : pw,
                    "agentId" : agentId
                },
                success : function(data) {
                    if(data.resultCode == "000000") {
                        loginProcess(agentId,id,pw);
                    } else {
                        // alert(L[320011]);
                        // alertErrorMessage(L[320011]);
                        alertErrorMessage(L[data.resultCode]);
                    }
                },
                error : function(xhr, msg, e) {
                    // alert(L[250010]);
                    alertErrorMessage(L[250010]);
                }
            });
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
            elements.$btnAppStoreLink.click(function(){
                elements.$authPop.addClass('active');
            });
            elements.$btnPopupClose.click(function(){
                elements.$authPop.removeClass('active');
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