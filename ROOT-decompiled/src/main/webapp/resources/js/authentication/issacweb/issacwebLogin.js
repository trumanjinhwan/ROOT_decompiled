$(function() {

    /*아이디 쿠키 저장 관련 기능 추가 */
    function setCookie(cookieName, value, exdays){
        var exdate = new Date();
        exdate.setDate(exdate.getDate() + exdays);
        var cookieValue = escape(value) + ((exdays==null) ? "" : "; expires=" + exdate.toGMTString());
        document.cookie = cookieName + "=" + cookieValue;
    }

    function deleteCookie(cookieName){
        var expireDate = new Date();
        expireDate.setDate(expireDate.getDate() - 1);
        document.cookie = cookieName + "= " + "; expires=" + expireDate.toGMTString();
    }

    function getCookie(cookieName) {
        cookieName = cookieName + '=';
        var cookieData = document.cookie;
        var start = cookieData.indexOf(cookieName);
        var cookieValue = '';
        if(start != -1){
            start += cookieName.length;
            var end = cookieData.indexOf(';', start);
            if(end == -1)end = cookieData.length;
            cookieValue = cookieData.substring(start, end);
        }
        return unescape(cookieValue);
    }
    /*아이디 쿠키 저장 관련 기능 추가 END */



 // 개발팀 서버 공개키
    var pubkey1 = 'MIGIAoGAeBZCbkJVAE1oaUiBOC/ToeE5dCpK64E9jYS8+8+wQvXbSOdPkcJTuUxs/ypW9vaqkabE37c9RVRcbXIcqoQaQ1zvv946rgpF4cV57MfbA+gudGSK+bSkTgx9bAvY3qVrkbWWS1l1u2xYwBPsYl4SltsOROpq1t/hdCQbYKLGr+MCAwEAAQA=';
    // 지원팀 서버 공개키
    var pubkey2 = 'MIGIAoGAcLXicXHD1eDSIL3D3JLb4xsQ7ooPlbKfVQ8Dg2kyWw4sGkAxPXex29fpc/RSjzRwRmCWTMZwT+r6ArMb4YgIBTzBmy/lBYWsFozwJ/meTQojBNPM+bAdp2aYSwoxsmZ8B1PyAnPDtWGzckB01YB3ZeKGmUpvKdqSYRrLuti4Y50CAwEAAQ==';

    var encrypt_header = "encrypt_";
    var double_header = "double_";

    var keyname1 = 'Sample1';
    var keyname2 = 'Sample2';
    var keyname3 = 'Sample3';
    var keyname4 = 'Sample4';

    function issacweb_escape(msg){
        var i;
        var ch;
        var encMsg = '';
        var tmp_msg = String(msg);

        for (i = 0; i < tmp_msg.length; i++) {
            ch = tmp_msg.charAt(i);

            if (ch == ' ')
                encMsg += '%20';
            else if (ch == '%')
                encMsg += '%25';
            else if (ch == '&')
                encMsg += '%26';
            else if (ch == '+')
                encMsg += '%2B';
            else if (ch == '=')
                encMsg += '%3D';
            else if (ch == '?')
                encMsg += '%3F';
            else if (ch == '|')
                encMsg += '%7C';
            else
                encMsg += ch;
        }
        return encMsg;
    }
    
    var props = {
        constants : {},
        elements:{
            $pw : $('#pw'),
            $formlogin : $('#form-login'),
            $btnLogin : $('#btn-login'),
            $linkfindPassowrd : $('#link-find-password'),
            $saveId : $("#save-id"),
            $id : $('#id')
        }
    };
    
    
    var LoginView = new ISP.View({
    	login : function() {
           
    		var id = $('#id').val();
            var pw = $('#pw').val();
            
            if (id == undefined || id.length == 0) {
            	alertErrorMessage(L[210000]);
                return;
            }
            if (pw == undefined || pw.length == 0) {
            	alertErrorMessage(L[210001]);
                return;
            }
            
            var message = issacweb_escape('id') + "=" + issacweb_escape(id);
            message += "&" + issacweb_escape('pw') + "=" + issacweb_escape(pw);
            
            // public key 얻기
            $.ajax({
                url : '/openapi/authentication/publickey/get',
                type : 'GET',
                dataType : 'json',
                success : function(data) {
                	console.log(data);
                    var resultCode = data.resultCode
                    var resultMessage = data.resultMessage
                    
                    if (resultCode == "000000") {
                    	
                    	var publicKey = data.resultData.publicKey;
                    	var timeStamp = data.resultData.timeStamp;

                        //공개키 획득 성공 시 추가적으로 타임스탬프 값을
                        //issacwebdata 에 구성한다.
                    	message += "&" + issacweb_escape('timeStamp') + "=" + issacweb_escape(timeStamp);
                    	
                        try{
                        	var reqHybridEnc = webcrypto.e2e.hybridEncrypt(keyname1, message, 
                                    'UTF-8', 'SEED', publicKey, 'RSAES-OAEP', 'RSA-SHA1');
                            
                            reqHybridEnc.onerror = function(errMsg) { alert(errMsg); };
                            reqHybridEnc.oncomplete = function(result) {
                                
                                if(result === "") {
                                	alertErrorMessage("issacweb_data is null");
                                    return;
                                }
                                
                                var agentId = $('#agentId').val();
                                var userId = $('#userId').val();
                                var issacwebData = result;
                                
                                var action = "/authentication/issacweb/loginProcess";
                                var form = $('<form action=' + action + ' method="post">'
                                    + '<input type="hidden" name="agentId" value="' + agentId + '" />'
                                    + '<input type="hidden" name="userId" value="' + userId + '" />'
                                    + '<input type="hidden" name="issacwebData" value="' + issacwebData + '" />'
                                    + '</form>');
                                $('body').append(form);
                                form.submit();
                            };
                        }catch(e){
                            if (e.message) {
                                alert(e.message);
                            } else {
                                alert(e);
                            }
                        }
                        
                    } else {
                    	alertErrorMessage(resultMessage);
                        return;
                    }
                }
            });
            
        },
        appendEvents : function() {
            var self = this;
            var elements = props.elements;

            var userInputId = getCookie("userInputId");//저장된 쿠기값 가져오기
            elements.$id.val(userInputId);

            if(elements.$id.val() != ""){ // 그 전에 ID를 저장해서 처음 페이지 로딩
                // 아이디 저장하기 체크되어있을 시,
                elements.$saveId.attr("checked", true); // ID 저장하기를 체크 상태로 두기.
            }

            elements.$pw.keydown(function(e) {
                if ( e.keyCode !== 13 ) return;
                self.login();
            });
            
            elements.$btnLogin.click(function() {
                self.login();
            });
            
            elements.$linkfindPassowrd.click(function() {
            	var agentId = $('#agentId').val();
            	var url = "/password/userId.html?&agentId=" + agentId;
            	$(location).attr('href',url);
            });

            /*아이디 쿠키 저장 관련 기능 추가 */
            elements.$id.keyup(function(){
                if(elements.$saveId.is(":checked")){ // ID 저장하기를 체크한 상태라면,
                    var userInputId = elements.$id.val();
                    setCookie("userInputId", userInputId, 7); // 7일 동안 쿠키 보관
                }
            });
            /*아이디 쿠키 저장 관련 기능 추가 */
            elements.$saveId.change(function(){ // 체크박스에 변화가 발생시
                if(elements.$saveId.is(":checked")){ // ID 저장하기 체크했을 때,
                    var userInputId = elements.$id.val();
                    setCookie("userInputId", userInputId, 7); // 7일 동안 쿠키 보관
                }else{ // ID 저장하기 체크 해제 시,
                    deleteCookie("userInputId");
                }
            });

        },
        init: function () {
            this.appendEvents();
            
            //$('input[name=id]').focus();
            
            var databaseMode = $('#databaseMode').val();
            if (databaseMode == 1 || databaseMode == 2 || databaseMode == 4) {
            	$('#link-find-password').hide();
            }
        }
    });
    LoginView.init();
});