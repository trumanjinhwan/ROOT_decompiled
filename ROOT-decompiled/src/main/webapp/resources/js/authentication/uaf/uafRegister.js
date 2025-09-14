$(function() {
	
	function loginPage(agentId) {
        var form = $('<form action="/login.html" method="post">'
                + '<input type="hidden" name="agentId" value="' + agentId
                + '" />' + '</form>');
        $('body').append(form);
        form.submit();
    }
	
    var props = {
        constants : {},
        elements : {
            $requestId : '',
            $pw : $('#pw'),
            $formRegist : $('#form-regist'),
            $btnRegist : $('#btn-regist'),
            $btnLogin : $('#btn-login'),
            $btnDeviceComplete : $('#btn-device-complete'),
            $btnUafComplete : $('#btn-uaf-complete'),
            $btnRePush : $('#btn-re-push')
        }
    };

    var registerView = new ISP.View({
        regist : function() {
        	
        	var self = this;
        	
            var id = $('#id').val();
            var pw = $('#pw').val();
            var agentId = $('#agentId').val();

            if (id == undefined || id.length == 0) {
                alertErrorMessage(L[210000]);
                return;
            }
            if (pw == undefined || pw.length == 0) {
                alertErrorMessage(L[210001]);
                return;
            }
            
            resetErrorMessage();
            
            $.ajax({
                url : '/authentication/uaf/requestUafReg',
                type : 'POST',
                dataType : 'json',
                data : {
                    "id" : id,
                    "pw" : pw,
                    "agentId" : agentId
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode
                    var resultMessage = data.resultMessage

                    if (resultCode == "280009") {

                    	props.elements.$requestId = data.requestId;
                        self.openRegistDeviceModal(data.authCode, data.qrCode, data.uri);
                        
                        return;
                    } else if(resultCode == "280021") {  
                    	
                    	props.elements.$requestId = data.requestId;
                    	self.openRegistUafModal();
                    	
                        return;
                    } else {
                        alertErrorMessage(resultMessage);
                        return;
                    }
                },
                error:function(xhr, msg, e){
                }
            });

        },
        openRegistDeviceModal : function(authCode, qrCode, uri) {
            
            $('#authCode').val(authCode);
            
            if(qrCode != '') {
            	$('#qrCode').attr('src', 'data:image/png;base64,' + qrCode);
            	$('#divQrCode').show();
            	$('#divUrl').hide();
            } else {
            	$('#url').val(uri);
            	$('#divQrCode').hide();
            	$('#divUrl').show();
            }
            
            $('#regist-device-modal').modal({backdrop: 'static'});
            $('#regist-device-modal').modal('show');

        },
        openRegistUafModal : function() {
            
            $('#regist-uaf-modal').modal({backdrop: 'static'});
            $('#regist-uaf-modal').modal('show');
            
        },
        complete : function() {

        	var id = $('#id').val();
        	var agentId = $('#agentId').val();
        	var requestId = props.elements.$requestId;

            $.ajax({
                url : '/authentication/uaf/getUafRegResult',
                type : 'POST',
                dataType : 'json',
                data:{
                	id : id,
                	agentId : agentId,
                	requestId : requestId
                },
                success : function(data) {
                    console.log(data);
                    var resultCode = data.resultCode
                    var resultMessage = data.resultMessage

                    if (resultCode == "280016") {
                    	loginPage(agentId);
                        return;
                    } else {
                        ISP.notify('error', resultMessage);
                        return;
                    }
                },
                error : function(xhr, msg, e) {
                }
            });

        },
        appendEvents : function() {
            var self = this;
            var elements = props.elements;
            
            elements.$pw.keypress(function(e) {
                if ( e.keyCode !== 13 ) return;
                self.regist();
            });

            elements.$btnRegist.click(function() {
                self.regist();
            });

            elements.$btnDeviceComplete.click(function() {
                self.complete();
            });
            
            elements.$btnUafComplete.click(function() {
                self.complete();
            });
            
            elements.$btnRePush.click(function() {
            	self.regist();
            });
            
            elements.$btnLogin.click(function() {
                var agentId = $('#agentId').val();
                var url = "/login.html?agentId=" + agentId;
            	$(location).attr('href',url);
            });
            
        },
        init : function() {
            this.appendEvents();
        }
    });
    
    registerView.init();
});