var teste = false;
var isInitialPosition = false;
var isFinalPosition = false;
let tes = [];
function setInitialTrue() {
    isInitialPosition = !isInitialPosition;
    return isInitialPosition;
}
function setFinalPosition() {
    isFinalPosition = !isFinalPosition;
    return isFinalPosition;
}
function setTrue() {
    teste = !teste;
    return teste;
}

function defineRouteBegin() {

}
function setMarkerOnMap(coordinate) {
    var svgMarkup = `<svg xmlns="http://www.w3.org/2000/svg" width="46" height="42" viewBox="0 0 46 42" fill="none">
<ellipse cx="22.8315" cy="21.1924" rx="22.8315" ry="20.7939" fill="#FD3D39"/>
<path d="M10.9473 27.5036C10.9473 28.741 11.5494 29.8518 12.4911 30.6251V33.128C12.4911 33.9013 13.1859 34.5341 14.035 34.5341H15.5789C16.428 34.5341 17.1228 33.9013 17.1228 33.128V31.7219H29.4737V33.128C29.4737 33.9013 30.1685 34.5341 31.0176 34.5341H32.5615C33.4106 34.5341 34.1054 33.9013 34.1054 33.128V30.6251C35.0471 29.8518 35.6492 28.741 35.6492 27.5036V13.4427C35.6492 8.5214 30.1222 7.81836 23.2982 7.81836C16.4743 7.81836 10.9473 8.5214 10.9473 13.4427V27.5036ZM16.3508 28.9097C15.0694 28.9097 14.035 27.9676 14.035 26.8006C14.035 25.6335 15.0694 24.6914 16.3508 24.6914C17.6322 24.6914 18.6666 25.6335 18.6666 26.8006C18.6666 27.9676 17.6322 28.9097 16.3508 28.9097ZM30.2457 28.9097C28.9643 28.9097 27.9299 27.9676 27.9299 26.8006C27.9299 25.6335 28.9643 24.6914 30.2457 24.6914C31.5271 24.6914 32.5615 25.6335 32.5615 26.8006C32.5615 27.9676 31.5271 28.9097 30.2457 28.9097ZM32.5615 20.4732H14.035V13.4427H32.5615V20.4732Z" fill="white"/>
</svg>`,
            dotIcon = new H.map.Icon(svgMarkup, {
                anchor: {
                    x: 8,
                    y: 8
                }
            }),
            group = new H.map.Group(),
            i,
            j;

    var marker = new H.map.Marker({
        lat: coordinate[0],
        lng: coordinate[1]
    }, {
        icon: dotIcon
    });
    console.log(marker)
    group.addObject(marker);

    group.addEventListener('tap', function (evt) {
        map.setCenter(evt.target.getGeometry());
        dialogStopPoint(evt.target.getGeometry(), evt.target.instruction);
    }, false);

    // Add the maneuvers group to the map
    map.addObject(group)
}



var mapContainer = document.getElementById('map'),
        routeInstructionsContainer = document.getElementById('panel');

var map

function createmap() {
    //Step 2: initialize a map
    map = new H.Map(mapContainer,
            defaultLayers.vector.normal.map, {
                center: {
                    lat: crd.latitude,
                    lng: crd.longitude
                },
                zoom: 13,
                pixelRatio: window.devicePixelRatio || 1
            });

    // add a resize listener to make sure that the map occupies the whole container
    window.addEventListener('resize', () => map.getViewPort().resize());

    //Step 3: make the map interactive
    // MapEvents enables the event system
    // Behavior implements default interactions for pan/zoom (also on mobile touch environments)
    var behavior = new H.mapevents.Behavior(new H.mapevents.MapEvents(map));

    // Step 4: create custom logging facilities
    var logContainer = document.createElement('ul');
    logContainer.className = 'log';
    logContainer.innerHTML = '<li class="log-entry">Try clicking on the map</li>';
    map.getElement().appendChild(logContainer);

    // Helper for logging events
    function logEvent(str) {
        var entry = document.createElement('li');
        entry.className = 'log-entry';
        entry.textContent = str;
        logContainer.insertBefore(entry, logContainer.firstChild);
    }


    var ui = H.ui.UI.createDefault(map, defaultLayers);

    // Hold a reference to any infobubble opened
    var bubble;
}
