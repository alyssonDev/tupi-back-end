var teste = false;
var isInitialPosition = false;
var isFinalPosition = false;
var positionInitial
var positionFinal
function setInitialTrue() {
	isInitialPosition = !isInitialPosition
	return isInitialPosition;
}
function setFinalPosition() {
	isFinalPosition = !isFinalPosition
	return isFinalPosition;
}
function setTrue() {
	teste = !teste
	return teste;
}

function defineRouteBegin() {

}

function setUpClickListener(map) {
	// Attach an event listener to map display
	// obtain the coordinates and display in an alert box.

}
function setMarkerOnMap(coordinate) {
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

	var marker = new H.map.Marker({
		lat: coordinate[0],
		lng: coordinate[1]
	}, {
		icon: dotIcon
	});
	group.addObject(marker);

	group.addEventListener('tap', function(evt) {
		map.setCenter(evt.target.getGeometry());
		dialogStopPoint(evt.target.getGeometry(), evt.target.instruction);
	}, false);

	// Add the maneuvers group to the map
	map.addObject(group)
}



/**
 * Boilerplate map initialization code starts below:
 */

//Step 1: initialize communication with the platform
// In your own code, replace variable window.apikey with your own apikey

//var defaultLayers = platform.createDefaultLayers();
var mapContainer = document.getElementById('map'),
	routeInstructionsContainer = document.getElementById('panel');

//Step 2: initialize a map
var map = new H.Map(mapContainer,
	defaultLayers.vector.normal.map, {
	center: {
		lat: 0,
		lng: 0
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


setUpClickListener(map);
var ui = H.ui.UI.createDefault(map, defaultLayers);

// Hold a reference to any infobubble opened
var bubble;

function dialogStopPoint(position, text) {
	if (!bubble) {
		bubble = new H.ui.InfoBubble(position,
			// The FO property holds the province name.
			{
				content: text

			});

		ui.addBubble(bubble);
	} else {
		bubble.setPosition(position);
		bubble.setContent(text);
		bubble.open();
	}
}




