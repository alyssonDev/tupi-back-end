<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
	prefix="compress"%>
<compress:html compressCss="true">

<s:include value="../layout/fragment/header.jsp">
	<s:param name="styles">
	</s:param>
</s:include>

<s:include value="../layout/fragment/header_border.jsp">
	<s:param name="title">Cadastráveis</s:param>
</s:include>

<s:include value="../layout/fragment/searchable.jsp">
	<s:param name="action">listUsuario</s:param>
	<s:param name="title">Usuários cadastrados</s:param>
</s:include>




<div class="card-body text-right">
	<button type="button" class="btn btn-primary"
		style="background-color: #16163F; font-family: 'Roboto', sans-serif;"
		onclick="window.location.href = 'prepareUsuario';">
		<img src="../layout/img/icon_plus.svg" class="img-return">
		Cadastrar usuário
	</button>
</div>

<div class="card-body">
	<div class="table-responsive">
		<table class="table table-striped table-advance table-hover">
			<thead>
				<tr>

					<th>Nome</th>
					<th>E-mail</th>
					<th class="text-center">Status</th>
					<th class="text-right" style="width: 172px">A&ccedil;&otilde;es</th>
				</tr>
			</thead>
			<tbody>
				<s:iterator value="usuarios">
					<tr>
						<td>${nome}</td>
						<td>${email}</td>


						<td class="text-center"><label>${ativo ? "ativo" : "não ativo"}</label></td>
						<td class="text-right">

							<div class="dropdown">
								<a type="button" id="dropdownMenuButton" data-toggle="dropdown"
									aria-haspopup="true" aria-expanded="false"><img
									src="../layout/img/tres_pontos.svg"></a>
								<div style="padding: 0px;" class="dropdown-menu"
									aria-labelledby="dropdownMenuButton">
									<a class="dropdown-item" style="cursor: pointer"
										onclick="js_remove(${id}, '<s:property value="nome" escapeJavaScript="true"/>', 'deleteUsuario?usuario.id=');">Remover
										Usuário</a> <a style="cursor: pointer" class="dropdown-item"
										onclick="window.location='prepareUsuario?usuario.id=${id}';">Editar
										Usuário</a>
								</div>
							</div>

						</td>

					</tr>
				</s:iterator>
			</tbody>
		</table>
	</div>
</div>

<section class="card">
	<div class="card-body">
		<div>
			<nav>
				<ul class="pagination justify-content-end" id="pagination"></ul>
			</nav>
		</div>
	</div>
</section>

</section>


<s:include value="../layout/fragment/footer.jsp">
	<s:param name="scripts">
		<script type="text/javascript" src="../layout/js/pagination.js"></script>
		<script type="text/javascript">
			$(function() {
				paginate.create({
					"limite" : "${consulta.limiteResultados}",
					"atual" : "${consulta.paginaAtual}",
					"paginas" : "${consulta.paginas}",
					"operador" : "${consulta.operador}",
					"campo" : "${consulta.campo}",
					"valor" : "${consulta.valor}",
					"url" : "listUsuario"
				});
			});
		</script>
	</s:param>
</s:include>


</compress:html>