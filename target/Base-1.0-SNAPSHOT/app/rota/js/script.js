const APPID = '2kGAPOoIzGMBop259bzk';
const APPCODE = 'vlle8Os83Tjf-FqkoKae4g';
let localizacao = {};
let autosuggestXhr = null;


var Script = function () {
    $().ready(function () {
        $("form").validate();
    });
}();

$(function () {
    solicitarLocalizacao();

    $("#form").one("submit", function (e) {
        e.preventDefault();
        for (let i = 0; i < paradas.length; i++) {
            let val = paradas[i];

            let html = `
                    <input name="coordenadaDtos[${i}].id" value="${val.id}" type="hidden"/>
                    <input name="coordenadaDtos[${i}].nome" value="${val.nome}" type="hidden"/>
                    <input name="coordenadaDtos[${i}].latitude" value="${val.latitude.toFixed(11).replaceAll(".", ",")}" type="hidden"/>
                    <input name="coordenadaDtos[${i}].longitude" value="${val.longitude.toFixed(11).replaceAll(".", ",")}" type="hidden"/>
                `;
            $("#form").append(html);
        }
        $(this).append(`<input name="rota.distancia" value="${distanciaTotal}" type="hidden"/>`);
        setTimeout(function () {
            $("#form").submit();
        }, 500);
    });
    const debounce = function (fn, delay) {
        let t;
        return function () {
            const ctx = this, args = arguments;
            clearTimeout(t);
            t = setTimeout(function(){ fn.apply(ctx, args); }, delay);
        };
    };
    const handleSuggest = function (inputSelector, dropId, stop) {
        let query = $.trim($(inputSelector).val());
        if (query.length > 3) {
            here.autosuggest(dropId, query, stop);
        }
    };
    $("#dropdownMenuButton").on("keyup", debounce(function () { handleSuggest('#dropdownMenuButton', 'drop', -1); }, 350));
    $("#dropdownMenuButton2").on("keyup", debounce(function () { handleSuggest('#dropdownMenuButton2', 'drop2', 1); }, 350));
    $("#dropdownMenuButton3").on("keyup", debounce(function () { handleSuggest('#dropdownMenuButton3', 'drop3', 0); }, 350));
    $("#button_config").on("click", function () {
        here.centerLocation();
    });
    $("#button_iniciar").on("click", function () {
        if (setInitialPosition()) {
            changeCursor("url(../layout/img/gps_icon2.svg), auto");
        } else {
            changeCursor("");
        }
    });
    $("#button_finalizar").on("click", function () {
        if (setFinalPosition()) {
            changeCursor("url(../layout/img/gps_icon2.svg), auto");
        } else {
            changeCursor("");
        }
    });
    $("#button_parada").on("click", function () {
        if (setParada()) {
            changeCursor("url(../layout/img/gps_icon2.svg), auto");
        } else {
            changeCursor("");
        }
    });
});

let here = {
    autosuggest: function (id, query, stop) {
        let lat = localizacao.latitude;
        let lng = localizacao.longitude;

        // HERE Search v7 autosuggest endpoint with apiKey
        let url = `https://autosuggest.search.hereapi.com/v1/autosuggest`;
        if (autosuggestXhr) { try { autosuggestXhr.abort(); } catch(e) {} }
        autosuggestXhr = $.ajax({
            method: "GET",
            url: url,
            data: {
                'at': `${lat},${lng}`,
                'q': query,
                'lang': 'pt-BR',
                'apiKey': 'Wr8ZoZ9PXtwp--2sereOLNUyW-5VsPN0TF3DnboogSM'
            }
        }).done(function (data) {
            if (data && data.items && data.items.length > 0) {
                let html = '';
                $.each(data.items, function (index, item) {
                    if (!item.position) return;
                    const lat = item.position.lat;
                    const lng = item.position.lng;
                    const title = item.title || '';
                    const subtitle = (item.address && item.address.label) ? item.address.label : (item.vicinity || '');
                    html += `<a style="height:auto" href="javascript: here.pointOnMap(${lat},${lng}, ${stop},'${escape(title)}')" class="dropdown-item">
                                ${title}<br/>
                                ${subtitle}
                            </a>`;
                });
                $(`#${id}`).html(html);
            }
        }).always(function(){ autosuggestXhr = null; });
    },
    pointOnMapWithPromise: function (lat, lng, stop) {
        let http = start(lat, lng);
        Promise.resolve(http)
            .then(function (name) {
                here.pointOnMap(lat, lng, stop, name);
            })
            .catch(function(){
                here.pointOnMap(lat, lng, stop, `${lat}, ${lng}`);
            });
    },
    pointOnMap: function (lat, lng, stop, nome) {
        if (stop === -1) {
            positionInitial = lat + ',' + lng;
        } else if (stop === 1) {
            positionFinal = lat + ',' + lng;
        }

        setMarkerOnMap([lat, lng]);
        let marker = new H.map.Marker({
            lat: lat,
            lng: lng
        });
        map.setCenter(marker.getGeometry());

        let _id = new Date().getTime();
        let obj = {
            id: _id,
            latitude: lat,
            longitude: lng,
            nome: nome
        };
        switch (stop) {
            case -1:
                paradas.splice(0, 0, obj);
                break;
            case 1:
                paradas.push(obj);
                break;
            default:
                paradas.splice(paradas.length - 1, 0, obj);
                break;
        }

        let html = '';
        paradas.forEach((value, index) => {
            let icon = '';
            if (index == paradas.length - 1) {
                icon = `<i class="fas fa-circle" title="&Uacute;ltima parada"></i>`;
            } else if (index == 0) {
                icon = `<i class="far fa-circle" title="Primeira parada"></i>`;
            } else {
                icon = `<i class="fas fa-ellipsis-v" title="Parada"></i>`;
            }

            html += `
            <tr id="parada-${value.id}">
                <td class="text-center">${icon}</td>
                <td class="text-right">${index}</td>
                <td>${value.latitude}, ${value.longitude}</td>
                <td>${value.nome}</td>
                <td class="text-right">
                    <button type="button" class="btn btn-sm btn-outline-danger" onclick="js_removeParada(${value.id}, '${value.nome}');">
                        <i class="fas fa-trash-alt"></i> excluir
                    </button>
                </td>
            </tr>
            `;
        });
        $(".table").find("tbody").html(html);
        atualizarParadas();
    },
    centerLocation: function () {
        if (positionInitial !== null && positionFinal !== null) {
            let start = positionInitial.split(',');
            let end = positionFinal.split(',');

            let pos = midpoint(parseFloat(start[0]), parseFloat(start[1]), parseFloat(end[0]), parseFloat(end[1]));
            let marker = new H.map.Marker({
                lat: pos[0],
                lng: pos[1]
            });
            map.setCenter(marker.getGeometry());
            map.setZoom(13);
        }
    },
    adicionarParada: function (lat, lng) {
        if (isInitialPosition) {
            this.pointOnMapWithPromise(lat, lng, -1)
        } else if (isFinalPosition) {
            this.pointOnMapWithPromise(lat, lng, 1)
        } else {
            this.pointOnMapWithPromise(lat, lng, 0);
        }
    }
};

// removed unused getPormisse()

function changeCursor(img) {
    $('#map').css("cursor", img);
}

function verificarParadas(event) {
    if (paradas === null || paradas.length < 1) {
        event.preventDefault();
        swal("Aten\u00e7\u00e3o", "Rotas vazias ser\u00e3o apenas ignoradas", 'warning', {
            buttons: {
                cancel: "OK"
            }
        }).then(() => {
            window.location = "listRota";
        });
    }
}

function setMarkerOnMap(coordinate) {
    let svgMarkup = `<svg width="18" height="18" xmlns="http://www.w3.org/2000/svg">
                        <circle cx="8" cy="8" r="8" fill="#CB4040" stroke="white" stroke-width="2" />
                     </svg>`;
    let dotIcon = new H.map.Icon(svgMarkup, { anchor: {x: 8, y: 8} });
    let group = new H.map.Group();

    let marker = new H.map.Marker({ lat: coordinate[0], lng: coordinate[1]}, { icon: dotIcon });
    group.addObject(marker);
    group.addEventListener('tap', function (evt) {
        map.setCenter(evt.target.getGeometry());
        dialogStopPoint(evt.target.getGeometry(), evt.target.instruction);
    }, false);

    map.addObject(group);
}

function solicitarLocalizacao() {
    let options = {
        enableHighAccuracy: true,
        timeout: 6000,
        maximumAge: 0
    };

    function success(pos) {
        let crd = pos.coords;
        localizacao.latitude = crd.latitude;
        localizacao.longitude = crd.longitude;
        let marker = new H.map.Marker({
            lat: parseFloat(localizacao.latitude),
            lng: parseFloat(localizacao.longitude)
        });

        map.setCenter(marker.getGeometry());
    }

    function error(err) {
        console.log(err);
        swal("Aten\u00e7\u00e3o", "Para utilizar a funcionalidade de cadastrar e alterar as rotas \u00e9 necess\u00e1rio que a localiza\u00e7\u00e3o do seu navegador esteja ativa.", 'warning', {
            buttons: {
                cancel: "OK"
            }
        }).then(() => {
            window.location = "listRota";
        });
    }

    navigator.geolocation.getCurrentPosition(success, error, options);
}

function removerParada(id) {
    let filtered = paradas.filter(function (value, index, arr) {
        console.log(id + ' == ' + value.id);
        return value.id !== id;
    });
    console.log(filtered);
    for (let i = 0; i < filtered.length; i++) {
        filtered[i].index = i + 1
    }
    paradas = filtered;
    atualizarParadas();

    if (bubble) {
        bubble.close();
    }
}

function js_removeParada(id, nome) {
    swal("Remover?", `Deseja o registro ${nome}?`, 'warning', {
        buttons: {
            cancel: "N\u00e3o",
            catch: {text: "Sim", value: "sim"}
        }
    }).then((value) => {
        switch (value) {
            case "sim":


                $.ajax({
                    method: "POST",
                    url: 'deleteParada',
                    data: {
                        'parada.id': id
                    }
                }).done(function (data, textStatus, jqXHR) {

                    console.log(textStatus);
                    console.log(jqXHR);

                    if (jqXHR.status == 200) {
                        if (data.jsonReturn.success) {
                            removerParada(id);
                            notify.success('Sucesso', 'Registro removido');
                            $(`#parada-${id}`).remove();
                        } else {
                            notify.error('Erro', data.jsonReturn.mensagem);
                        }
                    } else {
                        notify.error('Erro', 'Erro interno do servidor');
                    }

                }).fail(function () {
                    swal('Aten\u00e7\u00e3o', 'Erro ao tentar remover a parada, favor tente novamente.', 'warning');
                });

                break;
            default:
                break;
        }
    });
}

function atualizarParadas() {

    if (paradas.length > 0) {
        if (paradas.length === 1) {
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

    // centralização agora ocorre ao final do cálculo de rota (onSuccess)
}

function midpoint(lat1, lng1, lat2, lng2) {
    return [(lat1 + lat2) / 2, (lng1 + lng2) / 2];
}