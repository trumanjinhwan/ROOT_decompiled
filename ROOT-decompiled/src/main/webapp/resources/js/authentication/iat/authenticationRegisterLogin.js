$(function() {

    function loginProcess(agentId, userId, pw,authenticationType){
        let form = $(
            '<form action="/authentication/iat/saveSession.html" method="post">'
            + '<input type="hidden" name="agentId" value="' + agentId + '" />'
            + '<input type="hidden" name="userId" value="' + userId + '" />'
            + '<input type="hidden" name="pw" value="' + pw + '" />'
            + '<input type="hidden" name="authenticationType" value="' + authenticationType + '" />'
            + '<input type="hidden" name="returnUrl" value="authenticationRegister.html" />'
            + '</form>');
        $('body').append(form);
        form.submit();
    }

    var props = {
        constants : {},
        elements : {
            $formlogin : $('#formlogin'),
            $userId : $('#userId'),
            $pw:$("#pw"),
            $agentId:$("#agentId"),
            $btnConfirm : $('#btn-confirm'),
            $btnBack : $('#btn-back'),
            $authenticationType : $("#authenticationType")
        }
    };

    var iatLoginView = new ISP.View({
        login : function() {
            var id = props.elements.$userId.val();
            var pw = props.elements.$pw.val();
            var agentId = props.elements.$agentId.val();
            var authenticationType = props.elements.$authenticationType.val();

            if (id == undefined || id.length == 0) {
                // alert(L[210000]);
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
                        loginProcess(agentId, id, pw, authenticationType);
                    } else {
                        // alert(data.msg);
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
        exit : function() {
            props.elements.$formlogin.attr('action', '/authentication/iat/iatLogout.html');
            props.elements.$formlogin.submit();
        },
        appendEvents : function() {
            var self = this;
            var elements = props.elements;
            elements.$btnConfirm.click(function() {
                self.login();
            });
            elements.$btnBack.click(function() {
                self.exit();
            });
        },
        init : function() {
            this.appendEvents();
        }
    });
    iatLoginView.init();
});