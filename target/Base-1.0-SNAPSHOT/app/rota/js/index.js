let b = [];
let paradas = [];
let distanciaTotal;
let end;

function calculateRouteFromAtoB(platform, obj) {
    if (positionInitial !== null && positionFinal !== null) {
        map.removeObjects(map.getObjects());
        if (obj != null) {
            let a = obj[0] + "," + obj[1];
            b.push(a);
        }

        let router = platform.getRoutingService(null, 8),
            routeRequestParams = {
                'transportMode': 'car',
                'origin': positionInitial,
                'routingMode': 'fast',
                'via': new H.service.Url.MultiValueQueryParameter(b),
                'destination': positionFinal,
                'lang': 'pt-BR',
                'return': 'polyline,turnByTurnActions,actions,instructions,travelSummary'
            };
        // diagnóstico leve para teste
        try { console.debug('routeRequestParams', routeRequestParams); } catch(e) {}
        router.calculateRoute(routeRequestParams, onSuccess, (erro) => {
            try { console.error('Routing error', erro); } catch(e) {}
            let msg = 'Não conseguiu conectar ao servidor';
            try {
                if (erro && (erro.message || erro.data || erro.name)) {
                    msg += `\nDetalhes: ${JSON.stringify({message: erro.message, name: erro.name, data: erro.data})}`;
                }
            } catch(e) {}
            alert(msg);
        });
    }
}

function onSuccess(result) {
    let route = result.routes[0];
    addLineWayToMap(route);
    addStopPointsToMap(route);
    resetClicks();
    if (typeof here !== 'undefined' && here && typeof here.centerLocation === 'function') {
        here.centerLocation();
    }
}

let platform = new H.service.Platform({
    apikey: 'Wr8ZoZ9PXtwp--2sereOLNUyW-5VsPN0TF3DnboogSM'
});

let defaultLayers = platform.createDefaultLayers();

function addLineWayToMap(route) {
    route.sections.forEach((section) => {
        let linestring = H.geo.LineString.fromFlexiblePolyline(section.polyline);

        let polyline = new H.map.Polyline(linestring, {
            style: {
                lineWidth: 4,
                strokeColor: 'rgba(22, 22, 63, 1)'
            }
        });

        map.addObject(polyline);
    });
}

function addStopPointsToMap(route) {
    distanciaTotal = 0;
    let svgMarkup = '<svg width="18" height="18" xmlns="http://www.w3.org/2000/svg"><circle cx="8" cy="8" r="8" fill="#eb152a" stroke="white" stroke-width="2" /></svg>';
    let dotIcon = new H.map.Icon(svgMarkup, {anchor: {x: 8, y: 8}});
    let group = new H.map.Group();
    let i;
    let index = 0;
    route.sections.forEach((section) => {
        distanciaTotal += section.travelSummary.length;
        let poly = H.geo.LineString.fromFlexiblePolyline(section.polyline).getLatLngAltArray();

        let actions = section.actions;
        for (let i = 0; i < actions.length; i += 1) {
            let action = actions[i];
            let marker = new H.map.Marker({
                lat: poly[action.offset * 3],
                lng: poly[action.offset * 3 + 1]
            }, {
                icon: dotIcon
            });
            marker.instruction = action.instruction;

            if (paradas.length == 0 || i == 0 || actions.length - 1 == i) {
                if (action.action == "depart") {
                    marker.id = index++;
                }
                group.addObject(marker);
            }
        }
        group.addEventListener('tap', function (evt) {
            let lat = evt.target.getGeometry().lat;
            let lng = evt.target.getGeometry().lng;
            let html = `
                        Parada ${evt.target.id}<br/>
                        <a href="javascript: overBubble(${evt.target.id},${lat},${lng})" class='paradas'>
                            <img style="cursor:pointer" src='../layout/img/delete_icon.svg'  alt="excluir"/>
                               Excluir a parada ${evt.target.id}?
                        </a>`;
            dialogStopPoint(evt.target.getGeometry(), html);
        }, false);

        map.addObject(group);
    });
}


function overBubble(id, lat, lng) {
    let html = `
                    Parada ${id}<br/>
                    <a href="javascript:js_removeParada(${paradas[id].id}, '${paradas[id].nome}')" class='paradas'>
                        <img style="cursor:pointer"src='../layout/img/delete_icon.svg'>
                            Clique para confirmar e excluir
                    </a>
                `;
    let marker = new H.geo.Point(lat, lng);
    if (!bubble) {
        bubble = new H.ui.InfoBubble(marker, {
            content: html
        });
        ui.addBubble(bubble);
    } else {
        bubble.setPosition(marker);
        bubble.setContent(html);
        bubble.open();
    }
}

const start = async function (latitude, longitude) {
    let url = `https://revgeocode.search.hereapi.com/v1/revgeocode?at=${latitude},${longitude}&lang=pt-BR&apiKey=Wr8ZoZ9PXtwp--2sereOLNUyW-5VsPN0TF3DnboogSM`;
    return fetch(url).then((response) => response.json())
        .then((body) => {
            return body.items[0].address.street + " - " + body.items[0].address.district + "/" + body.items[0].address.city;
        });
};

function resetClicks() {
    isInitialPosition = false;
    isFinalPosition = false;
    teste = false;
}

function toMMSS(duration) {
    return Math.floor(duration / 60) + ' minutes ' + (duration % 60) + ' seconds.';
}