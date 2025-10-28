


var Script = function() {
	$().ready(function() {
		//$("form").validate();
	});
}();


$(function() {
	$("[name='passageiro.CpfMask']").on("blur", function() {
		var cpf = $("[name='passageiro.CpfMask']").val();
		isCPF(cpf);
	});
	$("[name='passageiro.date']").on("blur", function() {
		var date = $("[name='passageiro.date']").val();
		isBday(date);
	});
	$("[name='passageiro.telefone']").on("blur", function() {
		var telefone = $("[name='passageiro.telefone']").val();
		isTel(telefone);
	});


});

function isCPF(cpf){
	cpf = cpf.replaceAll(".", "");
	cpf = cpf.replace("-","");
	var teste = TestaCPF(cpf);
	if(teste == false){
		notify.error("Cpf invalido, digite um cpf valido.");
		$("[name='passageiro.CpfMask']").val("");
	}
}

function isBday(date){
	date = date.replaceAll("/", "");
	var teste = TestaBday(date);
	if(teste == false){
		notify.error("data invalida");
		$("[name='motorista.date']").val("");
	}
}

function isTel(telefone){
	telefone = telefone.replaceAll("-", "");
	telefone = telefone.replaceAll("()", "");
}


function TestaCPF(strCPF) {
    var Soma;
    var Resto;
    Soma = 0;
  if (strCPF == "00000000000") return false;
  for (i=1; i<=9; i++) Soma = Soma + parseInt(strCPF.substring(i-1, i)) * (11 - i);
  Resto = (Soma * 10) % 11;
    if ((Resto == 10) || (Resto == 11))  Resto = 0;
    if (Resto != parseInt(strCPF.substring(9, 10)) ) return false;
  Soma = 0;
    for (i = 1; i <= 10; i++) Soma = Soma + parseInt(strCPF.substring(i-1, i)) * (12 - i);
    Resto = (Soma * 10) % 11;
    if ((Resto == 10) || (Resto == 11))  Resto = 0;
    if (Resto != parseInt(strCPF.substring(10, 11) ) ) return false;
    return true;
}

