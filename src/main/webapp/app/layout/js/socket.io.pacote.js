/**
 * 
 */

let logged = { id : null }
function getLogged(id){
	logged.id = id
}
let porta
function getPort(p){
	porta = p
}

socket = io('http://' + 'localhost' + ':3000');

socket.on('connect', () => {
	socket.emit('confirm_connection', 'Conexão estabelecida')
})

socket.on('motorista_to_update', data => {
	atualizarPosicacaoMotorista(data);
	console.log(data)
})

