$(function() {



    var props = {
        constants : {},
        elements : {
            $requestInfoForm : $('#requestInfoForm'),
            $userId : $('#userId'),
            $btnConfirm : $('#btn-confirm'),
            $saveId : $("#save-id"),

        }
    };

    var iatLoginView = new ISP.View({
        confirm : function() {
            var id = props.elements.$userId.val();
            if (id == undefined || id.length == 0) {
                alertErrorMessage(L[210000]);
                return;
            }
            props.elements.$requestInfoForm.attr('action','/authentication/iat/typeSelectionScreen.html');
            props.elements.$requestInfoForm.submit();
        },

        appendEvents : function() {
            var self = this;
            var elements = props.elements;

            var userInputId = getCookie("userInputId");//저장된 쿠기값 가져오기
            elements.$userId.val(userInputId);

            if(elements.$userId.val() != ""){
                elements.$saveId.attr("checked", true); // ID 저장하기를 체크 상태로 두기.
            }

            elements.$userId.keypress(function(event){
                if(event.keyCode == 13){
                    self.confirm();
                }
            });

            elements.$btnConfirm.click(function() {
                self.confirm();
            });

            /*아이디 쿠키 저장 관련 기능 추가 */
            elements.$userId.keyup(function(){
                if(elements.$saveId.is(":checked")){ // ID 저장하기를 체크한 상태라면,
                    var userInputId = elements.$userId.val();
                    setCookie("userInputId", userInputId, 7); // 7일 동안 쿠키 보관
                }
            });
            /*아이디 쿠키 저장 관련 기능 추가 */
            elements.$saveId.change(function(){ // 체크박스에 변화가 발생시
                if(elements.$saveId.is(":checked")){ // ID 저장하기 체크했을 때,
                    alert("공용으로 사용하는 PC에서 가급적 사용하지 마십시오.");
                    var userInputId = elements.$userId.val();
                    setCookie("userInputId", userInputId, 7); // 7일 동안 쿠키 보관
                }else{ // ID 저장하기 체크 해제 시,
                    deleteCookie("userInputId");
                }
            });

        },

        init : function() {
            this.appendEvents();
        }

    });
    iatLoginView.init();
});