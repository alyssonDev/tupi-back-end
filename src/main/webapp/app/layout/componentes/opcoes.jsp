<%@taglib prefix="s" uri="/struts-tags"%>
<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
	prefix="compress"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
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
