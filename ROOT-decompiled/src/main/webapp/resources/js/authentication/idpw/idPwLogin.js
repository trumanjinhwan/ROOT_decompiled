$(function() {

    var props = {
        constants : {},
        elements : {
            $pw : $('#pw'),
            $formlogin : $('#form-login'),
            $btnLogin : $('#btn-login'),
            $linkfindPassowrd : $('#link-find-password'),
            $visiblePassword : $('#visible-password'),
            $saveId : $("#save-id"),
            $id : $('#id')
        }
    };

    var LoginView = new ISP.View({
        login : function() {

            var id = $('#id').val();
            var pw = $('#pw').val();
            var agentId = $('#agentId').val();

            if (id == undefined || id.length == 0) {
                alert(L[210000])
                // alertErrorMessage();
                return;
            }
            if (pw == undefined || pw.length == 0) {
                alert(L[210001]);
                // alertErrorMessage(L[210001]);
                return;
            }

            var action = "/authentication/idpw/loginProcess";
            props.elements.$formlogin.attr('action', action);
            props.elements.$formlogin.attr('method', 'post');
            props.elements.$formlogin.submit();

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

            elements.$pw.keypress(function(e) {
                if ( e.keyCode !== 13 ) return;
                self.login();
            });

            elements.$btnLogin.click(function() {
                self.login();
            });

            elements.$visiblePassword.click(function() {
                elements.$pw.toggleClass('active');
                if(elements.$pw.hasClass('active')){
                    elements.$visiblePassword.attr('class','glyphicon glyphicon-eye-close form-control-feedback');
                    elements.$pw.attr('type','text');
                }else{
                    elements.$visiblePassword.attr('class','glyphicon glyphicon-eye-open form-control-feedback');
                    elements.$pw.attr('type','password');
                }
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
                    alert("공용으로 사용하는 PC에서 가급적 사용하지 마십시오.");
                    var userInputId = elements.$id.val();
                    setCookie("userInputId", userInputId, 7); // 7일 동안 쿠키 보관
                }else{ // ID 저장하기 체크 해제 시,
                    deleteCookie("userInputId");
                }
            });

        },
        init : function() {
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