var b = []
var paradas = []
var distanciaTotal;

var end

var teste = false;

function setTrue() {
	teste = true
}


function calculateRouteFromAtoB(platform, obj) {
	map.removeObjects(map.getObjects())
	if (obj != null) {
		map.removeObjects(map.getObjects())
		let a = obj[0] + "," + obj[1]
		b.push(a)
	}
	var router = platform.getRoutingService(null, 8),
		routeRequestParams = {
			transportMode: 'car',
			origin: positionInitial,
			'routingMode': 'fast',
			'via': new H.service.Url.MultiValueQueryParameter(b),
			destination: positionFinal,
			return: 'polyline,turnByTurnActions,actions,instructions,travelSummary'
		};
	paradas = []
	router.calculateRoute(
		routeRequestParams,
		onSuccess,
		(erro) => {
			alert('Can\'t reach the remote server');
		}
	);
	organizeIds()

}

function organizeIds() {

}

function onSuccess(result) {
	var route = result.routes[0];
	addLineWayToMap(route);
	addStopPointsToMap(route);

	resetClicks();

}

var platform = new H.service.Platform({
	apikey: 'Wr8ZoZ9PXtwp--2sereOLNUyW-5VsPN0TF3DnboogSM'
});

var defaultLayers = platform.createDefaultLayers();
function addLineWayToMap(route) {
	route.sections.forEach((section) => {
		let linestring = H.geo.LineString.fromFlexiblePolyline(section.polyline);

		let polyline = new H.map.Polyline(linestring, {
			style: {
				lineWidth: 5,
				strokeColor: 'rgba(253, 61, 57, 1)'
			}
		});

		map.addObject(polyline);
	});
}


function addStopPointsToMap(route) {
	distanciaTotal = 0;
	var svgMarkup = `<svg xmlns="http://www.w3.org/2000/svg" width="46" height="42" viewBox="0 0 46 42" fill="none">
<ellipse cx="22.8315" cy="21.1924" rx="22.8315" ry="20.7939" fill="#FD3D39"/>
<path d="M10.9473 27.5036C10.9473 28.741 11.5494 29.8518 12.4911 30.6251V33.128C12.4911 33.9013 13.1859 34.5341 14.035 34.5341H15.5789C16.428 34.5341 17.1228 33.9013 17.1228 33.128V31.7219H29.4737V33.128C29.4737 33.9013 30.1685 34.5341 31.0176 34.5341H32.5615C33.4106 34.5341 34.1054 33.9013 34.1054 33.128V30.6251C35.0471 29.8518 35.6492 28.741 35.6492 27.5036V13.4427C35.6492 8.5214 30.1222 7.81836 23.2982 7.81836C16.4743 7.81836 10.9473 8.5214 10.9473 13.4427V27.5036ZM16.3508 28.9097C15.0694 28.9097 14.035 27.9676 14.035 26.8006C14.035 25.6335 15.0694 24.6914 16.3508 24.6914C17.6322 24.6914 18.6666 25.6335 18.6666 26.8006C18.6666 27.9676 17.6322 28.9097 16.3508 28.9097ZM30.2457 28.9097C28.9643 28.9097 27.9299 27.9676 27.9299 26.8006C27.9299 25.6335 28.9643 24.6914 30.2457 24.6914C31.5271 24.6914 32.5615 25.6335 32.5615 26.8006C32.5615 27.9676 31.5271 28.9097 30.2457 28.9097ZM32.5615 20.4732H14.035V13.4427H32.5615V20.4732Z" fill="white"/>
</svg>`
		,
		dotIcon = new H.map.Icon(svgMarkup, {
			anchor: {
				x: 8,
				y: 8
			}
		}),
		group = new H.map.Group(),
		i,
		j;
	var ids = 1;
	route.sections.forEach((section) => {
		distanciaTotal += section.travelSummary.length
		let poly = H.geo.LineString.fromFlexiblePolyline(section.polyline).getLatLngAltArray();

		let actions = section.actions;
		let jaboto = false
		for (i = 0; i < actions.length; i += 1) {
			let action = actions[i];
			var marker = new H.map.Marker({
				lat: poly[action.offset * 3],
				lng: poly[action.offset * 3 + 1]
			}, {
				icon: dotIcon
			});
			marker.instruction = action.instruction;


			if ((paradas.length == 0 || (isInitialPosition && i == 0) || actions.length - 1 == i) && !jaboto) {
				marker.id = ids++;
				//	const json = await getLocation(marker.getGeometry().lat, marker.getGeometry().lng);  // command waits until completion
				let parada = {
					id: marker.id,
					nome: start(marker.getGeometry().lat, marker.getGeometry().lng),
					latitude: marker.getGeometry().lat,
					longitude: marker.getGeometry().lng
				}
				paradas.push(parada)
				tes.push(marker)
				//group.addObject(marker);
				jaboto == true
			}
		}
		group.addEventListener('tap', function(evt) {
			let lat = evt.target.getGeometry().lat;
			let lg = evt.target.getGeometry().lng;
			let html = `<img style="cursor:pointer" src='../layout/img/delete_icon.svg' onclick="overBubble(${evt.target.id},${lat},${lg})"><a style=";padding-left:5px"class='paradas'>Parada ${evt.target.id}</a>`
			dialogStopPoint(evt.target.getGeometry(), html);
		}, false);

		map.addObject(group);

	});
	let cord = [tes[tes.length-1].a.lat,tes[tes.length-1].a.lng]
		setMarkerOnMap(cord)
	console.log(tes)
}


function overBubble(id, lata, lgo) {
	let html1 = `<div style="text-align: center;"><img style="cursor:pointer"src='../layout/img/delete_icon.svg' onclick="removerParada(${id})"><a class='paradas'>Excluir Parada</a></div>`
	var marker = new H.geo.Point(lata, lgo);
	if (!bubble) {
		bubble = new H.ui.InfoBubble(marker,
			{
				content: html1

			});

		ui.addBubble(bubble);
	} else {
		bubble.setPosition(marker);
		bubble.setContent(html1);
		bubble.open();
	}
}
function removerParada(id) {

}

const start = async function(latitude, longitude) {
	let url = `https://revgeocode.search.hereapi.com/v1/revgeocode?at=${latitude},${longitude}&lang=pt-BR&apiKey=Wr8ZoZ9PXtwp--2sereOLNUyW-5VsPN0TF3DnboogSM`
	return fetch(url).then((response) => response.json())
		.then((body) => {
			return body.items[0].address.city + " - " + body.items[0].address.stateCode;
		})
}

function resetClicks() {
	isInitialPosition = false;
	isFinalPosition = false;
	teste = false;
}

function toMMSS(duration) {
	return Math.floor(duration / 60) + ' minutes ' + (duration % 60) + ' seconds.';
}