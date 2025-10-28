let motoristaClicado;
function atualizarPosicacaoMotorista(data) {
	let obj = JSON.parse(data);
	if (motoristaClicado != null && motoristaClicado == obj.id_motorista) {

		console.log(obj)
		b.push(positionFinal)
		positionFinal = obj.posicaoAtual.latitude + "," + obj.posicaoAtual.longitude
		calculateRouteFromAtoB(platform, null)
		
	}
	//	calculateRouteFromAtoB(platform, null)
}

function selectLocation(id) {
	motoristaClicado = id;
	let motoristaOnline = document.getElementById("selectDriverButton")
	$.ajax({
		method: "POST",
		url: "LocalizaocaoMotoristaJSON",
		data: {
			"motorista.id": id
		},
		dataType: "json"
	}).done(function(json) {
		console.log("done")
		console.log(json)
		console.log(json.length)
		let parada;
		for (let i = 0; i < json.length; i++) {
			console.log(json[i])
			console.log(json[i][0])
			parada = {
				id: i + 1,
				latitude: json[i][0],
				longitude: json[i][1]
			}
			paradas.push(parada);
			console.log(paradas)
		}
		console.log("andetes")
		atualizarParadas()
	}).fail(function() {
		notify.error("Erro", "Imposs\u00edvel de estabelecer conex\u00e3o servidor");
	})
}

function atualizarParadas() {
	if (paradas.length > 0) {
		if (paradas.length == 1) {
			positionInitial = paradas[0].latitude + "," + paradas[0].longitude;
			positionFinal = paradas[0].latitude + "," + paradas[0].longitude;
		} else {
			positionInitial = paradas[0].latitude + "," + paradas[0].longitude;
			positionFinal = paradas[paradas.length - 1].latitude + "," + paradas[paradas.length - 1].longitude;
		}
		b = []
		for (let i = 1; i < paradas.length - 1; i++) {
			b.push(paradas[i].latitude + "," + paradas[i].longitude)
		}

		calculateRouteFromAtoB(platform, null)
		console.log(paradas)
		
	} else {
		map.removeObjects(map.getObjects())
	}
}



