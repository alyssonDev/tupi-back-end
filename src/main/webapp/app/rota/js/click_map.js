let isParada = false;
let isInitialPosition = false;
let isFinalPosition = false;
var positionInitial = null;
var positionFinal = null;

function setInitialPosition() {
    isInitialPosition = !isInitialPosition;
    return isInitialPosition;
}
function setFinalPosition() {
    isFinalPosition = !isFinalPosition;
    return isFinalPosition;
}
function setParada() {
    isParada = !isParada;
    return isParada;
}

function setUpClickListener(map) {
    map.addEventListener('tap', function (evt) {
        if (isParada || isInitialPosition || isFinalPosition) {
            let coord = map.screenToGeo(evt.currentPointer.viewportX, evt.currentPointer.viewportY);
            here.adicionarParada(coord.lat, coord.lng);
            $('#map').css("cursor", "");
            isParada = false;
            isInitialPosition = false;
            isFinalPosition = false;
        }
    });
}

let mapContainer = document.getElementById('map');
let map = new H.Map(mapContainer, defaultLayers.vector.normal.map, {
    center: {
        lat: 0,
        lng: 0
    },
    zoom: 13,
    pixelRatio: window.devicePixelRatio || 1
});

window.addEventListener('resize', () => map.getViewPort().resize());
let behavior = new H.mapevents.Behavior(new H.mapevents.MapEvents(map));

setUpClickListener(map);
let ui = H.ui.UI.createDefault(map, defaultLayers);
let bubble;
function dialogStopPoint(position, text) {
    if (!bubble) {
        bubble = new H.ui.InfoBubble(position, {
            content: text
        });
        ui.addBubble(bubble);
    } else {
        bubble.setPosition(position);
        bubble.setContent(text);
        bubble.open();
    }
}




