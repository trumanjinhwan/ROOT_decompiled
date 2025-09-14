$(window).load(function () {

    var systemId = $('#systemId').val();
    var ssoLogged = $('#ssoLogged').val();
    var command = $('#command').val();
    var secureToken = $('#secureToken').val();
    var secureSessionId = $('#secureSessionId').val();

    var sapAccountInfo = null;

    var executeSap = new ISP.View({
        getSapInfo : function(publicKey){
            $.ajax({
                url: '/sap/Info',
                type: 'GET',
                async: false,
                dataType: 'json',
                data: {
                    systemId: systemId,
                    command: command,
                    publicKey: publicKey,
                    secureToken : secureToken,
                    secureSessionId : secureSessionId
                },
                success: function (jsonData) {
                    sapAccountInfo = jsonData;

                    var sapAccountInfoLength = sapAccountInfo.length;
                    if (sapAccountInfoLength == 0) {
                        alert(L[910002]);
                        executeSap.closeWindow();

                    } else if (sapAccountInfoLength == 1) {
                        executeSap.renderTable(sapAccountInfo);
                        executeSap.LauncherSAPGUI(sapAccountInfoLength - 1);

                    } else if (sapAccountInfoLength > 1) {
                        executeSap.renderTable(sapAccountInfo);
                    }
                },
                error: function (xhr, msg, e) {
                    alert(L[910010]);
                    executeSap.closeWindow();
                }
            });
        },
        getPublicKeyFromISignWA : function(){

            var req = webcrypto.e2e.GetLocalServerPubKey();

            req.onerror = function (errMsg) {
                window.alert('failed to Get PublicKey : ' + errMsg);
            };
            req.oncomplete = function (result) {
                executeSap.getSapInfo(result);
            };
        },
        renderTable: function (sapAccounts) {
            var sapAccountTable = $('#sapAccount-list-table');

            for (var i = 0; i < sapAccounts.length; i++) {

                if (sapAccounts[i].memo == null) {
                    sapAccounts[i].memo = "";
                }

                var number = i + 1;

                sapAccountTable.append("<tr>" +
                    "<td><input type=\"checkbox\" name=\"sapAccount_CheckBox\" value=" + number + "></td>" +
                    "<td>" + number + "</td>" +
                    "<td>" + sapAccounts[i].userId + "</td>" +
                    "</tr>");
            }

            $('input[type=checkbox]').click(function () {
                $('input[type=checkbox]').prop("checked", false);
                $(this).prop("checked", true);
            });

            $('#sapAccount-list-table').DataTable({
                paging: true,
                filter: false,
                info: false,
                bLengthChange: false,
                pageLength: 5
            });
        },
        LauncherSAPGUI: function (listCount) {
            var req = webcrypto.e2e.LaunchSAPGUI_HybridEncrypt(sapAccountInfo[listCount].encData);
            req.onerror = function (errMsg) {
                window.alert('LauncherSAPGUI failed : ' + errMsg);
            };
            req.oncomplete = function () {
                executeSap.closeWindow();
            };
        },
        appendEvents: function () {

            $('#btn-select-sapId').click(function () {
                var arrayNumber = $('input:checkbox[name="sapAccount_CheckBox"]:checked').val();
                if (arrayNumber > -1) {
                    executeSap.LauncherSAPGUI(arrayNumber - 1);
                } else {
                    alert(L[910003]);
                }
            });
        },
        init: function () {
            this.appendEvents();
            this.getPublicKeyFromISignWA();
        },
        closeWindow: function () {
            window.close();
        }
    });

    var intervalId = setInterval(function () {
        if (isignWALoadResult == true) {
            if (systemId == null || systemId == "") {
                alert(L[910000]);
                executeSap.closeWindow();
                return;
            }

            if (ssoLogged == null || ssoLogged == "false") {
                alert(L[910001]);
                executeSap.closeWindow();
                return;
            }

            executeSap.init();
            clearInterval(intervalId);
        }
    }, 500)
});