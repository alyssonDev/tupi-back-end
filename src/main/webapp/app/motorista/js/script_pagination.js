var total;
var idMotorista;
function createPaginationHistory(qtd, id, idMoto) {
	idMotorista = idMoto
	let html = "";
	console.log('qtd>' + qtd)
	total = qtd;
	if (qtd > 0) {
		let modulo = parseInt(qtd / 10)
		modulo = modulo + 1;
		if (modulo == 0)
			modulo = 1
		for (let i = 0; i < modulo; i++) {
			html += `<li class="page-item"><a onClick="listJSONpaginacao(this.innerHTML)" class="page-link" >${i + 1}</a></li>`;
			if (i == 4) {
				if (modulo > 5) {
					html += `<li class="page-item"><a onClick="listJSONpaginacao(this.innerHTML)" class="page-link" >...</a></li>`;
				}
				break;
			}
		}
		document.getElementById(id).innerHTML = html
		listJSONpaginacao(1)
	}
}

function movePagination(pagina, id) {
	let html = "";
	let qtd = total;
	console.log(qtd)
	console.log(pagina + " >pag")
	console.log(id)
	if (qtd > 0) {
		let modulo = parseInt(qtd / 10)
		modulo = modulo + 1;
		console.log('mod>' + modulo)
		if (pagina > 2) {
			html += `<li class="page-item"><a onClick="listJSONpaginacao(this.innerHTML)" class="page-link" >...</a></li>`;
		}
		if (pagina > 1) {
			html += `<li class="page-item"><a onClick="listJSONpaginacao(this.innerHTML)" class="page-link" >${pagina - 1}</a></li>`;
		}
		for (let i = 0; i < modulo; i++) {
			let sum = i + parseInt(pagina)
			console.log(sum + " sum")
			console.log(modulo + " sum2")
			if (sum > modulo) {
				console.log('deu')
				break;
			}
			html += `<li class="page-item"><a onClick="listJSONpaginacao(this.innerHTML)" class="page-link" >${sum}</a></li>`;
			if (i == 4 || (pagina > 1 && i == 3)) {
				if (modulo >= 5 && sum < modulo) {
					html += `<li class="page-item"><a  class="page-link" >...</a></li>`;
				}
				break;
			}
		}
		document.getElementById(id).innerHTML = html
	}
}
function listJSONpaginacao(paginacao) {

	let html = ""

	console.log(paginacao)
	$.ajax({
		method: "POST",
		url: "listHistoricosJSON",
		data: {
			"limite": 10,
			"paginacao": paginacao,
			"idMoto": idMotorista
		},
		dataType: "json"
	}).done(function(json) {
		console.log(json)
		for (let i = 0; i < json.length; i++) {
			html += ` <div class="row" style="padding-bottom: 10px">
			<div class="col-4">
				<input value="${json[i].rota}" class="form-control" required="true" maxlength="11"  />
			</div>

			<div class="col-1">
				<input value="${json[i].paradas}" class="form-control" required="true" maxlength="11" />
			</div>

			<div class="col-1">
				<input value="${json[i].distancia}" class="form-control" required="true" maxlength="11" />
			</div>

			<div class="col-2">
				<input value="${json[i].lucro}" class="form-control" required="true" maxlength="11" />
			</div>

			<div class="col-2">
				<input value="${json[i]}" class="form-control" required="true" maxlength="11" />
			</div>

			<div class="col-2">
				<a class="form-control" name="json.value[i].mapa" required="true" maxlength="11" style="cursor: pointer;" onclick="window.location='mostrarMapa?viagem.id=${json[i].id_viagem}&motorista.id=${idMotorista}'">
				<img src="../layout/img/mapa_icon.svg"> Ver rota</a>
			</div>
			
		</div>`
		}
		document.getElementById("historicos").innerHTML = html
		movePagination(paginacao, 'paginationHistory')

	}).fail(function() {
		notify.error("Erro", "Imposs\u00edvel de estabelecer conex\u00e3o servidor");
	})
}

