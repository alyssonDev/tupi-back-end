<%@taglib prefix="s" uri="/struts-tags" %>
<%@page contentType="text/html" pageEncoding="UTF-8" %>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor" prefix="compress" %>
<compress:html compressCss="true">
    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles"></s:param>
    </s:include>

    <s:include value="../layout/fragment/header_border.jsp">
        <s:param name="title">Motoristas</s:param>
    </s:include>

    <section class="card shadow-sm d-flex">
        <div class="card-body">
            <ul class="nav nav-tabs" role="tablist">
                <li class="nav-item">
                    <a class="nav-link active" data-toggle="tab" href="#tab1" role="tab">
                        Motoristas TUPI
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" data-toggle="tab" href="#tab2" role="tab">
                        Solicita&ccedil;&otilde;es de novos motoristas
                    </a>
                </li>
            </ul>
            <div class="tab-content" id="myTabContent">
                <div class="tab-pane fade show active" id="tab1" role="tabpanel">
                    <%@include file="../motorista/fragment_index/motoristaInfo.jsp" %>
                </div>
                <div class="tab-pane fade" id="tab2" role="tabpanel">
                    <%@include file="../motorista/fragment_index/motoristaSolicitante.jsp" %>
                </div>
            </div>
        </div>


        <section class="card">
            <div class="card-body">
                <nav>
                    <ul class="pagination justify-content-end" id="pagination"></ul>
                </nav>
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
                        "url": "listMotorista"
                    });
                });
            </script>
        </s:param>
    </s:include>


</compress:html>