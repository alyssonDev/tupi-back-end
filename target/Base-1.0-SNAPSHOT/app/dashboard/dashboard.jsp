<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
	prefix="compress"%>
<compress:html compressCss="true">

<s:include value="../layout/fragment/header.jsp">
	<s:param name="styles">
		<style>
table, tr td {
	border: 0px
}

tbody {
	display: block;
	height: 439px;
	overflow: auto;
}

thead, tbody tr {
	display: table;
	width: 100%;
	table-layout: fixed;
}

thead {
	width: calc(100% - 1em)
}
</style>
	</s:param>
</s:include>

<s:include value="../layout/fragment/header_border.jsp">
	<s:param name="title"></s:param>
</s:include>

<section class="card shadow-sm d-flex" style="height: 1100px">

	<div class="card-body floats">
		<span class="logo-on" style="padding-left: 20px;"><img
			src="../layout/img/ellipseOn.svg" style="padding-right: 25px">TUPI-Ativa</span>
	</div>
	<div class="floatMenu">
		<div class="row">

			<div class="col-3" id="floatingNames" style="padding-left: 5rem;">Motoristas
				online</div>
			<div class="col-3" id="floatingNames" style="padding-left: 50px;">Motoristas
				cadastrados</div>
			<div class="col-3" id="floatingNames" style="padding-left: 3rem;">Ocorrências
				em Análise</div>
			<div class="col-3" id="floatingNames" style="padding-left: 60px;">Viagens
				finalizadas</div>

		</div>
	</div>


	<div class="card-body fourfloats">
		<div class="float-child" id="counterMotoOn">
			<div class="green">${dashBoardDto.motoristasOnline.size()}/${dashBoardDto.qtdMotoristasCadastrados }</div>
		</div>

		<div class="float-child">
			<div class="blue">${dashBoardDto.qtdMotoristasCadastrados }</div>
		</div>

		<div class="float-child">
			<div class="blue">${dashBoardDto.qtdOcorrenciasAnalise }</div>
		</div>
		<div class="float-child">
			<div class="blue">${dashBoardDto.qtdViagensFinalizadas }</div>
		</div>

		<div class="card-body floatMaps">
			<span></span>
			<div id="map" class="map"
				style="width: 780px !important; height: 500px !important; margin-left: -20px !important; margin-top: -20px !important;"></div>

		</div>
		<div class="card-body floatMapsOn">
			<span class="onlineText">Online</span><span class="onlineText"
				style="float: right; text-align: right;">${dashBoardDto.motoristasOnline.size()}/${dashBoardDto.qtdMotoristasCadastrados }</span>
			<table>
				<tbody>
					<s:iterator value="dashBoardDto.motoristasOnline">
						<tr>
							<td><div class="onlineDriver">
									<a href="${pessoa.fotoPerfil}" style="padding-right: 17px"><img
										id="idPhotoDashboardDriver"
										src="http://www.sohocapitalmedan.com/images/sohocapitalmedan_06news/1501578764_user.jpg" /></a>
									<a class="driverNames">${pessoa.nome}</a> <img
										src="../layout/img/online_icon.svg" class="padMiniMenu"><span
										class="miniSpan">GPS ON</span><img
										src="../layout/img/bateria_icon.svg" class="padMiniMenu"><span
										class="miniSpan">90%</span> <a class="padMiniMenu"><input
										onclick="selectLocation(${id})" type="radio"
										name="selectDriverButton" id="selectDriverButton"
										style="z-index: 2; position: relative;"><img
										class="dotPosition" src="../layout/img/square_icon.svg"></a>

								</div></td>
						</tr>
					</s:iterator>
				</tbody>
			</table>
		</div>

	</div>
</section>

<s:include value="../layout/fragment/footer.jsp">
	<s:param name="scripts">

		<script type="text/javascript" src="../dashboard/js/index.js"></script>
		<script type="text/javascript" src="../dashboard/js/click_map.js"></script>
		<script type="text/javascript" src="../dashboard/js/script.js"></script>
		<script>
			var crd;
			var options = {
				enableHighAccuracy : true,
				timeout : 5000,
				maximumAge : 0
			};
			function success(pos) {
				crd = pos.coords;
				async function fetchMovies() {
					var response = await
					fetch("https://revgeocode.search.hereapi.com/v1/revgeocode?apiKey=Wr8ZoZ9PXtwp--2sereOLNUyW-5VsPN0TF3DnboogSM="
							+ crd.latitude
							+ "%2C"
							+ crd.longitude
							+ "&lang=en-US");
					var body = await
					response.json();
					console.log(body)
					console.log(body.items)
					console.log(body.items[0].address.city)
					let cidade = body.items[0].address.city
					if (cidade == null || cidade.length < 1) {

						cidade = "Libere acesso a sua localização"
					}
					cidade = "Painel operacional |" + cidade
					document.getElementById("city").innerHTML = cidade
					createmap()
				}
				fetchMovies()
			};
			function error(err) {
				console.warn('ERROR(' + err.code + '): ' + err.message);
			};
			navigator.geolocation.getCurrentPosition(success, error, options);
		</script>


	</s:param>
</s:include>

</compress:html>