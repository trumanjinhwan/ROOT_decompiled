$(function() {
    var props = {
        constants : {},
        elements:{
            $formSend : $('#form-send'),
            $secureToken : $('#secureToken'),
            $secureSessionId : $('#secureSessionId'),
            $system_Id : $('#system_Id'),
            $command : $('#command'),
            $sapMode : $('#sapMode'),
        }
    };

    var loadToken = new ISP.View({

        loadToken : function (){

            var keyArray = ["isignplus_cs_login_state", "isignplus_cs_secure_token", "isignplus_cs_secure_session_id"];
            var req = webcrypto.addon.getValueForPredefinedKeyList(keyArray);
            req.onerror = function(errMsg, resultSet) {
                console.log("error");
                //check(resultSet[keyArray[0]], resultSet[keyArray[1]], resultSet[keyArray[2]] );
                //errMsg에 대한 다국어 지원이 필요함.
                if(errMsg == '허용되지 않은 도메인입니다.') {
                    location.href = "/error.html?resultCode=000013";
                } else {
                    alert(errMsg);
                }
            };

            req.oncomplete = function(resultSet) {
                console.log("success");
                loadToken.check(resultSet[keyArray[0]], resultSet[keyArray[1]], resultSet[keyArray[2]] );
            };
        },

        check : function(state, token, sessionId) {
            if (state === '2') { //LS Login
                if (token) {
                    props.elements.$secureToken.val(token);
                }

                if (sessionId) {
                    props.elements.$secureSessionId.val(sessionId);
                }
            }

            props.elements.$formSend.attr('action', '/sap/sapExecute.html');
            props.elements.$formSend.attr('method', 'post');
            props.elements.$formSend.submit();
        },

        init: function () {
            this.loadToken();
        }
    });
    var intervalId = setInterval(function () {
        if (isignWALoadResult == true) {
            loadToken.init();
            clearInterval(intervalId);
        }
    }, 500)
});

