<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
	prefix="compress"%>
<compress:html compressCss="true">


<s:include value="./header.jsp">
	<s:param name="styles"></s:param>
</s:include>


<s:include value="./header_border.jsp">
	<s:param name="title">Cadastráveis</s:param>
</s:include>

<section class="card shadow-sm d-flex" style="height: 900px">
	<div class="card-body">
		<header>
			<label class="text-dark">Cadastráveis l Tupi</label>
		</header>
		<div class="row">
			<div class="col-3">
				<button class="form-control" onClick="window.location = 'listRota'"
					style="margin: 20px 0px 20px 0px; box-shadow: 0px 0px 4px rgba(0, 0, 0, 0.16);">Rotas</button>
			</div>
		</div>
		<hr>
		<header>
			<label class="text-dark">Preços l Tupi</label>
		</header>
		<div class="row">
			<div class="col-3">
				<button onClick="window.location = 'preparePrecoBase'"
					class="form-control"
					style="margin: 20px 0px 20px 0px; box-shadow: 0px 0px 4px rgba(0, 0, 0, 0.16);">Preço
					base</button>
			</div>
		</div>
		<hr>
		<header>
			<label class="text-dark">Cadastráveis l Acessos </label>

		</header>
		<div class="row">
			<div class="col-3">
				<button onClick="window.location = 'listUsuario'"
					class="form-control"
					style="margin: 20px 0px 20px 0px; box-shadow: 0px 0px 4px rgba(0, 0, 0, 0.16);">Usuários</button>
			</div>
		</div>
	</div>

</section>

<s:include value="./footer.jsp">
	<s:param name="scripts">

	</s:param>
</s:include>


</compress:html>