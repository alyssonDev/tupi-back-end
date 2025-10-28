/* global notify, idMotorista */

var Script = function () {
    $().ready(function () {
        $("form").validate();
    });
}();

function redirecionar() {
    console.log(idMotorista)
    console.log(documento_id)
    $.ajax({
        method: "POST",
        url: "persistComentarioJSON",
        data: {
            "documento.id": documento_id,
            "comentario": document.getElementById('story').value,
            "motorista.id": idMotorista,
        },
        dataType: "json"
    }).done(function (json) {
        console.log("done")
        console.log(json)

        window.location = "prepareMotoristaSolicitante?motorista.id=" + idMotorista
        notify.success("Comentário de reprovação enviado");
        notify.error("Documento reprovado");


    }).fail(function () {
        notify.error("Erro", "Imposs\u00edvel de estabelecer conex\u00e3o servidor");
    })
}



$(function () {
    $("[name='motorista.CpfMask']").on("blur", function () {
        var cpf = $("[name='motorista.cpfFormat']").val();
        isCPF(cpf);
    });
    $("[name='motorista.date']").on("blur", function () {
        var date = $("[name='motorista.date']").val();
        isBday(date);
    });
    $("[name='motorista.telefone']").on("blur", function () {
        var telefone = $("[name='motorista.telefone']").val();
        isTel(telefone);
    });
    $("[name='motorista.rg']").on("blur", function () {
        var rg = $("[name='motorista.rg']").val();
        isRg(rg);
    });


});

function isCPF(cpf) {
    cpf = cpf.replaceAll(".", "");
    cpf = cpf.replace("-", "");
    var teste = TestaCPF(cpf);
    if (teste == false) {
        notify.error("Cpf invalido, digite um cpf valido.");
        $("[name='motorista.cpfFormat']").val("");
    }
}

function isBday(date) {
    date = date.replaceAll("/", "");
    var teste = TestaBday(date);
    if (teste == false) {
        notify.error("data invalida");
        $("[name='motorista.date']").val("");
    }
}

function isTel(telefone) {
    telefone = telefone.replaceAll("-", "");
    telefone = telefone.replaceAll("(", "");
    telefone = telefone.replaceAll(")", "");
}

function isRg(rg) {
    rg = rg.replaceAll(".", "");
    var teste = TestaRg(rg);
    if (teste == false) {
        notify.error("campo nulo");
        $("[name='motorista.rg']");
    }
}


function TestaCPF(strCPF) {
    var Soma;
    var Resto;
    Soma = 0;
    if (strCPF == "00000000000")
        return false;
    for (i = 1; i <= 9; i++)
        Soma = Soma + parseInt(strCPF.substring(i - 1, i)) * (11 - i);
    Resto = (Soma * 10) % 11;
    if ((Resto == 10) || (Resto == 11))
        Resto = 0;
    if (Resto != parseInt(strCPF.substring(9, 10)))
        return false;
    Soma = 0;
    for (i = 1; i <= 10; i++)
        Soma = Soma + parseInt(strCPF.substring(i - 1, i)) * (12 - i);
    Resto = (Soma * 10) % 11;
    if ((Resto == 10) || (Resto == 11))
        Resto = 0;
    if (Resto != parseInt(strCPF.substring(10, 11)))
        return false;
    return true;
}

function TestaRg(strRG) {
    var num;
    if (strRG == null || strRG == "00000000000")
        return false;
    if (strRG != null)
        return true;
}


function concultaCepViaAjax() {
    const cep = document.querySelector("#cep")
    const showData = (result) => {
        for (const campo in result) {
            if (document.querySelector("#" + campo)) {
                document.querySelector("#" + campo).value = result[campo]
            }
        }
    }


    cep.addEventListener("blur", (e) => {
        let search = cep.value.replace("-", "")

        const options = {
            method: 'GET',
            mode: 'cors',
            cache: 'default'
        }

        //como vai ser consultada uma url remota o ideal é passar alguns parametros que nesse caso é o cors: pra dizer que se está trabalhando com servidores diferentes
        fetch(`https://viacep.com.br/ws/${search}/json/`, options)
                //se der certo
                .then(response => {
                    response.json()
                            .then(data => showData(data))
                })
                //se der errado
                .catch(e => console.log('Deu Erro:' + e, message))

    })
}
var documento_id;
function mudancaStatus(id, aprovado) {
    let html = "";
    documento_id = id;

    $.ajax({
        method: "POST",
        url: "persistMotoristaJSON",
        data: {
            "documento.id": id,
            "aprovado": aprovado,
            "motorista.id": idMotorista
        },
        dataType: "json"
    }).done(function (json) {

        let btLiberar = document.getElementById("botao_liberar");

        if (json.liberado == "true" || json.liberado == true) {
            if (btLiberar !== null) {
                btLiberar.style.type = "submit";
                btLiberar.style.backgroundColor = "#51BE35";
                btLiberar.style.cursor = "pointer";
                btLiberar.setAttribute("onClick", "aprovarMotorista(true," + idMotorista + ")");
            }
        }
        if (aprovado) {
            notify.success("Documento aprovado");
            document.getElementById("img_status_" + id).setAttribute('src', '../layout/img/aprovado_icon.svg');
        } else {
            notify.error("Documento reprovado");
            document.getElementById("img_status_" + id).setAttribute('src', '../layout/img/reprova_icon.svg');
            if (btLiberar !== null) {
                btLiberar.setAttribute("onClick", "aprovarMotorista(false," + idMotorista + ")");
                btLiberar.style.backgroundColor = "#ADADAD";
                btLiberar.style.cursor = "not-allowed";
            }
        }

    }).fail(function () {
        notify.error("Erro", "Imposs\u00edvel de estabelecer conex\u00e3o servidor");
    });
}

var documento_id;
function mudancaStatusBack(id, aprovado) {
    documento_id = id
    let html = "";
    $.ajax({
        method: "POST",
        url: "persistMotoristaJSON",
        data: {
            "documento.id": id,
            "aprovado": aprovado,
            "motorista.id": idMotorista
        },
        dataType: "json"
    }).done(function (json) {
        let btLiberar = document.getElementById("botao_liberar");

        if (json.liberado == "true" || json.liberado == true) {
            if (btLiberar !== null) {
                btLiberar.style.type = "submit";
                btLiberar.style.backgroundColor = "#51BE35";
                btLiberar.style.cursor = "pointer";
                btLiberar.setAttribute("onClick", "aprovarMotorista(true," + idMotorista + ")");
            }
        }
        if (aprovado) {
            document.getElementById("img_status_" + id).setAttribute('src', '../layout/img/aprovado_icon.svg');
            notify.success("Documento aprovado");
        } else {
            document.getElementById("img_status_" + id).setAttribute('src', '../layout/img/reprova_icon.svg');
            html += `<div>.......</div>`;
        }
        document.getElementById("campoExplicacao").innerHTML = html;

    }).fail(function () {
        notify.error("Erro", "Imposs\u00edvel de estabelecer conex\u00e3o servidor");
    });
}





/** 
 */
function exibirFoto(caminho) {
    document.getElementById("frame").setAttribute('href', caminho)//troca de caminho
    document.getElementById("framePhoto").setAttribute('src', caminho)//troca de caminho
}

function aprovarMotorista(aprovar, id) {
    if (aprovar) {
        $("form").submit();
    } else {
        swal('Aten\u00e7\u00e3o', 'Voc\u00ea precisa aprovar todos os documentos para realizar a aprova\u00e7\u00e3o do motorista.', 'warning');
    }
}

var comentariosDoc
function pegar(coment) {
    comentariosDoc = coment
}


var document_id
function mostrarComentario(id) {
    document.getElementById("coment").innerHTML = ""
    document_id = id

    //document.getElementById("coment").innerHTML = '<strong>Id do documento:</strong>&nbsp'+id 



    for (let i = 0; i < comentariosDoc.length; i++) {

        console.log(id)

        if (id == comentariosDoc[i].documento_id) {
            document.getElementById("coment").innerHTML += `<div class="form-control" style="margin-top: 13px;height: 51px;background-color: #16163f; color:white !important;;">
				
				<strong>Coment&aacute;rio:</strong>&nbsp${comentariosDoc[i].comentario}<br>
				<strong>Data de envio:</strong>&nbsp${comentariosDoc[i].created_at}
				
			</div>`



            //'<br><strong>Coment&aacute;rio:</strong>&nbsp'+comentariosDoc[i].comentario+'&nbsp<br><strong>Data de envio:</strong>&nbsp'+comentariosDoc[i].created_at
        }
    }

}





// Create template for download button


// Choose what buttons to display by default
//$.fancybox.defaults.buttons = [
//	'slideShow',
//	'fullScreen',
//	'thumbs',
//	'download',
//	'close'
//];

// Update download link source
//$('[data-fancybox]').fancybox({
//	beforeShow: function(instance, current) {
//		$('.fancybox-download').attr('href', current.src);
//	}
//});

function clickButtonJs() {
    document.getElementById("clickButton").setAttribute('src', '../layout/img/dot_icon.svg')
}




