<%@taglib prefix="s" uri="/struts-tags"%>
<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
           prefix="compress"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<compress:html compressCss="true">
    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles">
        </s:param>
    </s:include>

    <s:include value="../layout/fragment/header_border.jsp">
        <s:param name="title">Cadastráveis</s:param>
    </s:include>

    <section class="card">

        <div class="card-body">
            <img onClick="window.location = 'cadastraveis'"
                 src="../layout/img/return_icon.svg" class="img-return"
                 onLoad="console.log('${precoBase.precoMinutoRodado}')">
        </div>

        <div class="card-body">

            <header class="card-header-user"
                    style="padding-left: 0; padding-bottom: 1rem"> Preços base </header>

            <s:form acceptcharset="UTF-8" theme="bootstrap"
                    cssClass="form-vertical" method="post" action="persistPrecoBase"
                    id="formPrecos">
                <s:hidden name="precoBase.id" />

                <div class="row">
                    <div class="col-lg-6">
                        <label>Valor fixo:</label>

                    </div>
                    <div class="col-lg-6">
                        <label>Valor variável:</label>
                    </div>
                </div>
                <div class="row">
                    <div class="col-lg-6">
                        <label>Preço base da viagem:</label> <input
                            value="${precoBase.precoViagem}" class="form-control"
                            name="precoBase.precoViagem" required="true" type="number"
                            maxlength="100" />
                    </div>
                    <div class="col-lg-6">
                        <label>Preço base por minuto rodado:</label> <input
                            value="${precoBase.precoMinutoRodado}" class="form-control"
                            name="precoBase.precoMinutoRodado" required="true" type="number"
                            maxlength="100" />
                    </div>
                </div>

                <div class="row">
                    <div class="col-lg-6">
                        <label>Taxas de cancelamento</label> <input
                            value="${precoBase.taxaCancelamento}" class="form-control"
                            name="precoBase.taxaCancelamento" required="true" type="number"
                            maxlength="100" />
                    </div>
                    <div class="col-lg-6">
                        <label>Preço base por Km rodado:</label> <input
                            value="${precoBase.precoQuilometroRodado}" class="form-control"
                            name="precoBase.precoQuilometroRodado" required="true"
                            type="number" maxlength="100" />
                    </div>
                </div>
                <div class="row">
                    <div class="col-lg-6">
                        <label>Percentual cobrado por corrida:</label> <input
                            value="${precoBase.percentualCobradoCorrida}" class="form-control"
                            name="precoBase.percentualCobradoCorrida" required="true"
                            type="number" maxlength="100" />
                    </div>
                </div>
                <div class="row">
                    <div class="col-lg-6">
                        <label>Minutos desistência sem penalidade:</label> <input
                            value="${precoBase.minutosCancelamento}" class="form-control"
                            name="precoBase.minutosCancelamento" required="true"
                            type="number" step="1" min="0" max="120" />
                    </div>
                </div>

                <div class="card-body text-right">
                    <button type="button"
                            style="background-color: #FFFFFF; color: #636363;"
                            class="btn btn-primary" onclick="js_cancel('cadastraveis')">
                        Cancelar</button>
                    <button type="submit" class="btn btn-primary"
                            style="background-color: #16163F">Salvar valores</button>
                </div>

            </s:form>

        </div>
    </section>

    <s:include value="../layout/fragment/footer.jsp">
        <s:param name="scripts">
            <script type="text/javascript" src="../layout/js/jquery.mask.min.js"></script>
            <script type="text/javascript" src="../usuario/js/script.min.js"></script>
            <script type="text/javascript" src="../preco_base/js/script.js"></script>
            <script>
                                console.log('${precoBase.precoMinutoRodado}')
            </script>

        </s:param>
    </s:include>
</compress:html>