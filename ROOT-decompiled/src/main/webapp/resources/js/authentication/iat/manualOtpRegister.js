$(function() {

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
            $otpNumberTestValue : $("#otp-number-test-value"),
            $requestId :$("#requestId"),
        }
    };

    var iatLoginView = new ISP.View({
        confirm : function() {
            var id = props.elements.$userId.val();
            var otpNumber = props.elements.$otpNumberTestValue.val();
            var requestId = props.elements.$requestId.val();
            if (id == undefined || id.length == 0) {
                alertErrorMessage(L[210000]);
                return;
            }
            if (otpNumber == undefined || otpNumber.length == 0) {
                alertErrorMessage(L['IAT_OTP_OTP번호_체크']);
                return;
            }
            $.ajax({
                url : "/authentication/iat/manualotp/register",
                type : 'POST',
                dataType : 'json',
                data : {
                    "requestId" : requestId,
                    "otpNumber" : otpNumber,
                    "userId" : id,
                },
                success : function(data) {
                    if(data.code == "SUCCESS") {
                        props.elements.$formLogin.attr('action','/authentication/iat/typeSelectionScreen.html');
                        props.elements.$formLogin.submit();
                    } else {
                        // alert(data.msg);
                        alertErrorMessage(L['331000']);
                    }
                },
                error : function(xhr, msg, e) {
                    // alert(msg);
                    alertErrorMessage(msg);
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