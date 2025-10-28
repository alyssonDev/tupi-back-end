<%@taglib prefix="s" uri="/struts-tags" %>
<%@taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor" prefix="compress" %>
<%@page contentType="text/html" pageEncoding="UTF-8" %>
<compress:html compressCss="true">
    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles"></s:param>
    </s:include>

    <s:include value="../layout/fragment/header_border.jsp">
        <s:param name="title">Adicionar rotas</s:param>
    </s:include>


    <s:include value="../layout/fragment/searchable.jsp">
        <s:param name="action">list${userMenu}</s:param>
        <s:param name="title">Rotas TUPI</s:param>
    </s:include>

    <div class="card-body text-right">
        <button type="button" class="btn btn-primary" style="background-color: #16163F; font-family: 'Roboto', sans-serif;" onclick="window.location = 'prepareRota'">
            <img src="../layout/img/icon_plus.svg" class="img-return">
            Cadastrar rota
        </button>
    </div>

    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-striped table-advance table-hover">
                <thead>
                <tr>
                    <th>Nome</th>
                    <th>De</th>
                    <th>At&eacute;</th>
                    <th style="width: 120px">Dist&acirc;ncia</th>
                    <th>Status</th>
                    <th class="text-right">A&ccedil;&otilde;es</th>
                </tr>
                </thead>
                <tbody>
                <s:iterator value="rotas">
                    <tr>
                        <td>${nome}</td>
                        <td>${inicio}</td>
                        <td>${fim}</td>
                        <td>${distanciaFormat}</td>
                        <td class="text-center">
                            <s:if test="deleted == true">
                                <i class="fas fa-recycle text-danger btn btn-sm" title="Rota Removida"></i>
                            </s:if>
                            <s:else>
                                <i class="far fa-check-circle text-success btn btn-sm" title="Rota OK"></i>
                            </s:else>
                        </td>
                        <td class="text-right-acoes">
                            <div class="dropdown-passageiro">
                                <a type="button" id="dropdownMenuButton" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">
                                    <img src="../layout/img/seta_p_baixo.svg">
                                </a>
                                <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">
                                    <a class="dropdown-item" onclick="window.location = 'prepareRota?rota.id=${id}'">
                                        <i class="fas fa-edit"></i>
                                        Editar
                                    </a>
                                    <a class="dropdown-item text-danger" style="cursor: pointer" onclick="js_remove(${id}, '${nome}', 'deleteRota?rota.id=');">
                                        <i class="fas fa-trash-alt"></i>
                                        Excluir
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
                        "url": "list${userMenu}"
                    });
                });
            </script>
        </s:param>
    </s:include>


</compress:html>