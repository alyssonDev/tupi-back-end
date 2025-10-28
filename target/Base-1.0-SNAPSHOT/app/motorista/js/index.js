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
				lineDash: [ 2,2],
				lineWidth: 4,
				strokeColor: 'rgba(22, 22, 63, 1)'
			}
		});

		map.addObject(polyline);
	});
}


function addStopPointsToMap(route) {
	distanciaTotal = 0;
	var svgMarkup = '<svg width="18" height="18" ' +
		'xmlns="http://www.w3.org/2000/svg">' +
		'<circle cx="8" cy="8" r="8" ' +
		'fill="#CB4040" stroke="white" stroke-width="2" />' +
		'</svg>',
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


		}
		group.addEventListener('tap', function(evt) {
			let lat = evt.target.getGeometry().lat;
			let lg = evt.target.getGeometry().lng;
			let html = `<img style="cursor:pointer" src='../layout/img/delete_icon.svg' onclick="overBubble(${evt.target.id},${lat},${lg})"><a style=";padding-left:5px"class='paradas'>Parada ${evt.target.id}</a>`
			dialogStopPoint(evt.target.getGeometry(), html);
		}, false);

		map.addObject(group);

	});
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