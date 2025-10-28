<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
           prefix="compress"%>
<compress:html compressCss="true">

    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles"></s:param>
    </s:include>

    <s:include value="../layout/fragment/header_border.jsp">
        <s:param name="title">Passageiros</s:param>
    </s:include>

    <s:include value="../layout/fragment/searchable_sem_seta.jsp">
        <s:param name="action">listPassageiro</s:param>
        <s:param name="title"></s:param>
    </s:include>

    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-striped table-advance table-hover">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Nome</th>
                        <th>E-mail</th>
                        <th>Telefone</th>
                        <th>Cidade</th>
                        <th class="text-right">A&ccedil;&otilde;es</th>
                    </tr>
                </thead>
                <tbody>
                    <s:iterator value="passageiros">
                        <tr>
                            <td>${id}</td>
                            <td>${pessoa.nome}</td>
                            <td>${email}</td>
                            <td>${pessoa.celular}</td>
                            <td>${cidade}</td>
                            <td class="text-right-acoes" id="dropdownMenuButton"
                                data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
                                <div class="dropdown-passageiro">
                                    <a type="button"><img src="../layout/img/seta_p_baixo.svg"></a>
                                    <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
                                        <a class="dropdown-item" onclick="window.location = 'preparePassageiro?passageiro.id=${id}'">
                                            Conta do Usu&aacute;rio
                                            <img class="img-config" src="../layout/img/user_config_icon.svg">
                                        </a>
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
                                            $(function () {
                                                paginate.create({
                                                    "limite": "${consulta.limiteResultados}",
                                                    "atual": "${consulta.paginaAtual}",
                                                    "paginas": "${consulta.paginas}",
                                                    "operador": "${consulta.operador}",
                                                    "campo": "${consulta.campo}",
                                                    "valor": "${consulta.valor}",
                                                    "url": "listPassageiro"
                                                });
                                            });
        </script>
    </s:param>
</s:include>


</compress:html>