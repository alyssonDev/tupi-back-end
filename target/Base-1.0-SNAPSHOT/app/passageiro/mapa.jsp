<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
	prefix="compress"%>
<compress:html compressCss="true">


<s:include value="../layout/fragment/header.jsp">
	<s:param name="styles"></s:param>
</s:include>


<div id="map">


	<img src="../layout/img/return_icon.svg" class="img-return-mapa"
		onclick="window.location='preparePassageiro?passageiro.id=${passageiro.id}'">


</div>





<s:include value="../layout/fragment/footer.jsp">
	<s:param name="scripts">

		<script type="text/javascript" src="../layout/js/pagination.js"></script>
		<script type="text/javascript" src="../motorista/js/pesquisar_rota.js"></script>
		<script type="text/javascript" src="../motorista/js/index.js"></script>
		<script type="text/javascript" src="../motorista/js/click_map.js"></script>
		<script type="text/javascript">
		if ('${passadasNaViagem}' != null && '${passadasNaViagem}' != '') {
			let parada;
			<s:iterator value="passadasNaViagem.paradas" status="incr">
			parada = {
				id : ${incr.index+1},
				latitude : ${latitude},
				longitude :${longitude},
			}
			paradas.push(parada);
			</s:iterator>
			atualizarParadas()
		}
		</script>
		<script type="text/javascript">
			$(function() {
				paginate.create({
					"limite" : "${consulta.limiteResultados}",
					"atual" : "${consulta.paginaAtual}",
					"paginas" : "${consulta.paginas}",
					"operador" : "${consulta.operador}",
					"campo" : "${consulta.campo}",
					"valor" : "${consulta.valor}",
					"url" : "listMotorista"
				});
			});
		</script>
	</s:param>
</s:include>


</compress:html>