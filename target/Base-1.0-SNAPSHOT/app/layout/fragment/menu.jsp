<%@taglib prefix="s" uri="/struts-tags"%>
<s:if test="#session.logged != null">
	<div class="tupiLogo">
		<a><img src="../layout/img/logo_tupi_icon.svg"></a>
	</div>
	<ul class="sidebar-menu" id="nav-accordion">
		<li><a href="dashboard"
			class='${userMenu == "Painel" ? "active" : ""}'> <img
				src="../layout/img/icon_painel.svg"> <span>Painel
					Operacional</span>
		</a></li>
		<li><a href="listMotorista"
			class='${userMenu == "Motorista" ? "active" : ""}'> <img
				src="../layout/img/motorista_icon.svg"> <span>Motoristas</span>
		</a></li>
		<li><a href="listPassageiro"
			class='${userMenu == "Passageiro" ? "active" : ""}'> <img
				src="../layout/img/passageiro_icon.svg"> <span>Passageiros</span>
		</a></li>


		<li><a href="cadastraveis"
			class='${userMenu == "Cadastraveis" ? "active" : ""}'> <img
				src="../layout/img/cadastraveis_icon.svg"> <span>Cadastr&aacute;veis</span>
		</a></li>
		<li><a href="listRelatorios"
			class='${userMenu == "Relatorio" ? "active" : ""}'> <img
				src="../layout/img/relatorio_logo.svg"> <span>Relatorios</span>
		</a></li>
		<li><a href="listPagamentos"
			class='${userMenu == "Pagamento" ? "active" : ""}'> <img
				src="../layout/img/pagamento_logo.svg"> <span>Pagamentos</span>
		</a></li>
		<li><a href="javascript:js_logout('logout')"> <img
				src="../layout/img/icon_sair.svg"> <span>Sair</span>
		</a></li>

	</ul>
</s:if>

<script type="text/javascript">
function js_logout(path) {

    swal("Sair?", "Deseja deslogar seu acesso?", 'warning', {
        buttons: {
            cancel: "N\u00e3o",
            catch : {text: "Sim", value: "sim"}
        }
    }).then((value) => {
        switch (value) {
            case "sim":
                window.location.href = path;
                break;
            default:
                break;
        }
    });

}</script>