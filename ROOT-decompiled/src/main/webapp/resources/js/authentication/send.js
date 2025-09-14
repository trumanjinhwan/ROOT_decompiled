$(function() {
    
    function passwordChange(agentId, userId) {
        if (externalPasswordChangePageUrl != null 
                && externalPasswordChangePageUrl != "") {
            window.location.replace(externalPasswordChangePageUrl);
        } else {
            var form = $('<form action="/password/passwordChange.html" method="post">' +
                    '<input type="hidden" name="agentId" value="' + agentId + '" />' +
                    '<input type="hidden" name="userId" value="' + userId + '" />' +
                    '</form>');
            $('body').append(form);
            form.submit();
        }
        
    }
    
    function duplicationLoginProcess(isLogin) {
    	
    	var form = $('<form action="/duplicationLoginProcess" method="post">' +
                '<input type="hidden" name="isLogin" value="' + isLogin + '" />' +
                '</form>');
        $('body').append(form);
        form.submit();
    }
    
    function requestUafAuth(agentId, userId, requestId, code) {
    	var form = $('<form action="/authentication/uaf/uafLogin.html" method="post">' +
                '<input type="hidden" name="agentId" value="' + agentId + '" />' +
                '<input type="hidden" name="userId" value="' + userId + '" />' +
                '<input type="hidden" name="requestId" value="' + requestId + '" />' +
                '<input type="hidden" name="code" value="' + code + '" />' +
                '</form>');
        $('body').append(form);
        form.submit();
    }
    
    var resultCode = $('#resultCode').val();
    var resultMessage = $('#resultMessage').val();
    var id = $('#userId').val();
    var agentId = $('#agentId').val();
    var externalPasswordChangePageUrl = $('#externalPasswordChangePageUrl').val();
    var formActionUrl =  $('#form-send').attr('action');
    var requestId = $('#requestId').val();
    var code = $('#code').val();
    
    console.log(resultCode);
    
    if (resultCode != null && resultCode != "") {
        
        if (resultCode == "000000") {
            $('#form-send').submit();
        } else if (resultCode == "210010") {
            if(confirm(resultMessage) == true) {
                passwordChange(agentId, id);
                //window.history.back();
            } else {
                $('#resultCode').val("000000");
                $('#form-send').submit();
            }
        } else if (resultCode == "210002" || resultCode == "210011") {
            alert(resultMessage);
            passwordChange(agentId, id);
        } else if (resultCode == "270000") {
            alert(resultMessage);
        } else if (resultCode == "500001") {
            if(confirm(resultMessage) == true) {
            	duplicationLoginProcess("true");
                return;
            } else {
            	duplicationLoginProcess("false");
                return;
            }
        } else if (resultCode == "200005") {    
            // 첫번째 인증 받지 않은 경우
        	var action = "/login.html?agentId=" + agentId;
        	$('#form-send').attr('action', action);
            $('#form-send').submit();
        } else if (resultCode == "280018" || resultCode == "280031") {
            // UAF 미등록
        	if(confirm(L['UAF_로그인_인증_FIDO등록']) == true) {
                var action = "/authentication/uaf/uafRegister.html?agentId=" + agentId;
                $('#form-send').attr('action', action);
                $('#form-send').submit();
                return;
            } else {
                var action = "/login.html?agentId=" + agentId;
                $('#form-send').attr('action', action);
                $('#form-send').submit();
                return;
            }
        } else {
            alert(resultMessage);
            //window.history.back();
            var action = "/login.html?agentId=" + agentId;
            if(formActionUrl.length > 0) {
            	action =  formActionUrl;
            }
            
            $('#form-send').attr('action', action);
            $('#form-send').submit();
            return;
        }
    }
});