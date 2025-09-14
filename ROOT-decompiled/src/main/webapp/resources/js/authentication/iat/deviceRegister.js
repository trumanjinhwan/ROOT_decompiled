$(function() {

    var props = {
        constants : {},
        elements : {
            $requestInfoForm : $('#requestInfoForm'),
            $requestId : $('#requestId'),
            $userId : $('#userId'),
            $btnConfirm : $('#btn-confirm'),
            $btnExit : $('#btn-exit'),
            $btnAppStoreLink : $("#btn-app-store-link"),
            $btnPopupClose :$("#btn-popup-close"),
            $authPop : $("#auth-pop"),
        }
    };

    var DeviceRegisterView = new ISP.View({

        confirm : function() {
            $.ajax({
                url : '/authentication/iat/deviceRegisterCheck',
                type : 'POST',
                dataType : 'json',
                data : {
                    "requestId" : props.elements.$requestId.val(),
                    "userId" : props.elements.$userId.val()
                 },
                success : function(data) {
                    if(data.code == "SUCCESS") {
                        props.elements.$requestInfoForm.attr('action','/authentication/iat/typeSelectionScreen.html');
                        props.elements.$requestInfoForm.submit();
                    } else {
                        // alert(data.msg);
                        alertErrorMessage(data.msg);
                    }
                },
                error : function(xhr, msg, e) {
                    // alert(msg);
                    alertErrorMessage(msg);
                }
            });
        },

        exit : function() {
            props.elements.$requestInfoForm.attr('action', '/authentication/iat/iatLogout.html?agentId='
                + $('#agentId').val());
            props.elements.$requestInfoForm.submit();
        },

        appendEvents : function() {
            var self = this;
            var elements = props.elements;

            elements.$btnConfirm.click(function() {
                self.confirm();
            });

            elements.$btnExit.click(function() {
                self.exit();
            })
            elements.$btnAppStoreLink.click(function(){
                elements.$authPop.addClass('active');
            });
            elements.$btnPopupClose.click(function(){
                elements.$authPop.removeClass('active');
            });
        },

        init : function() {
            this.appendEvents();
        }
    });
    DeviceRegisterView.init();
});