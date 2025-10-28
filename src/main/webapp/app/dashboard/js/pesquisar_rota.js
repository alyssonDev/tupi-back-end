/* global swal, map, H, paradas */

let localizacao = {}
async function pesquisarRota(elemento, ondeBota) {
    let str = elemento.value;
    let url = `https://places.ls.hereapi.com/places/v1/autosuggest?q=${str}&tf=plain&at=${localizacao.longitude}%2c${localizacao.latitude}&lang=pt-BR&apiKey=Wr8ZoZ9PXtwp--2sereOLNUyW-5VsPN0TF3DnboogSM`;
    var response = await fetch(url);
    var body = await response.json();
    let html = "";
    for (let i = 0; i < body.results.length && i < 8; i++) {
        html += `<a style="height:auto" onClick="configurarRota();changeInput(this)" latitude="${body.results[i].position[0]}" longitude="${body.results[i].position[1]}" class="dropdown-item">${body.results[i].title} <br/> ${body.results[i].vicinity.replaceAll("<br/>", " ")}</a>`
    }
    document.getElementById(ondeBota).innerHTML = html;
    elemento.click();
}
function changeInput(elemento) {
    elemento.parentElement.previousElementSibling.value = elemento.innerHTML.replaceAll('<br>', '');
    elemento.parentElement.previousElementSibling.setAttribute('latitude', elemento.getAttribute('latitude'));
    elemento.parentElement.previousElementSibling.setAttribute('longitude', elemento.getAttribute('longitude'));
}
function configurarRota() {
    let eleInicial = document.getElementById('dropdownMenuButton');
    let eleFinal = document.getElementById('dropdownMenuButton2');
    let marker;
    if (eleInicial.getAttribute('latitude') != null && eleInicial.getAttribute('latitude').length > 0) {
        if (eleFinal.getAttribute('latitude') != null && eleFinal.getAttribute('latitude').length > 0) {
            let point = midpoint(eleInicial.getAttribute('latitude'), eleInicial.getAttribute('longitude'), eleFinal.getAttribute('latitude'), eleFinal.getAttribute('longitude'))

            marker = new H.map.Marker({
                lat: parseFloat(point[0]),
                lng: parseFloat(point[1])
            });

        } else {
            let point = [];
            point.push(eleInicial.getAttribute('latitude'));
            point.push(eleInicial.getAttribute('longitude'));
            marker = new H.map.Marker({
                lat: parseFloat(point[0]),
                lng: parseFloat(point[1])
            });
        }
        let lg = {};
        map.setCenter(marker.getGeometry());
    } else if (eleFinal.getAttribute('latitude') != null && eleFinal.getAttribute('latitude').length > 0) {
        if (eleInicial.getAttribute('latitude') != null && eleInicial.getAttribute('latitude').length > 0) {
            let point = midpoint(eleInicial.getAttribute('latitude'), eleInicial.getAttribute('longitude'), eleFinal.getAttribute('latitude'), eleFinal.getAttribute('longitude'))
            marker = new H.map.Marker({
                lat: parseFloat(point[0]),
                lng: parseFloat(point[1])
            });

        } else {
            let point = [];
            point.push(eleFinal.getAttribute('latitude'));
            point.push(eleFinal.getAttribute('longitude'));
            marker = new H.map.Marker({
                lat: parseFloat(point[0]),
                lng: parseFloat(point[1])
            });
        }
        map.setCenter(marker.getGeometry());
    }
}
function midpoint(lat1, long1, lat2, long2, per) {
    per = 1;
    return [lat1 + (lat2 - lat1) * per, long1 + (long2 - long1) * per];
}
function solicitarLocalizacao() {
    function success(pos) {
        var crd = pos.coords;
        localizacao.latitude = crd.latitude;
        localizacao.longitude = crd.longitude;
        let marker = new H.map.Marker({
            lat: parseFloat(localizacao.latitude),
            lng: parseFloat(localizacao.longitude)
        });
        map.setCenter(marker.getGeometry());
    }
    function error(err) {
        swal("Aten\u00e7\u00e3o", "Para utilizar essa se\u00e7\u00e3o do painel \u00e9 necess\u00e1rio que voc\u00ea permita a permiss\u00e3o de obter localiza\u00e7\u00e3o atrav\u00e9s do seu navegador.", 'warning', {
            buttons: {
                cancel: "OK"
            }
        }).then(() => {
            window.location = "listRota";
        });
    }
    navigator.geolocation.getCurrentPosition(success, error, {
        enableHighAccuracy: true,
        timeout: 5000,
        maximumAge: 0
    });
}
function removerParada(id) {
    let filtered = paradas.filter(function (value, index, arr) {
        return value.id != id;
    });
    for (let i = 0; i < filtered.length; i++) {
        filtered[i].id = i + 1;
    }
    paradas = filtered;
    atualizarParadas();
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
        b = [];
        for (let i = 1; i < paradas.length - 1; i++) {
            b.push(paradas[i].latitude + "," + paradas[i].longitude);
        }

        calculateRouteFromAtoB(platform, null);
    } else {
        map.removeObjects(map.getObjects());
    }
}