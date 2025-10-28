<%@taglib prefix="s" uri="/struts-tags"%>
<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
           prefix="compress"%>
<compress:html compressCss="true">
    <s:include value="../layout/fragment/header.jsp">
        <s:param name="styles">
        </s:param>
    </s:include>


    <s:include value="../layout/fragment/header_border.jsp">
        <s:param name="title">Passageiro</s:param>
    </s:include>


    <section class="card">

        <div class="card-body">
            <img src="../layout/img/return_icon.svg" class="img-return"
                 onclick="window.location = 'listPassageiro'">
        </div>



        <div class="card-body">
            <s:form acceptcharset="UTF-8" theme="bootstrap" cssClass="form-vertical" method="post" action="#">
                <s:textfield label="Nome do Passageiro" name="passageiro.pessoa.nome" readonly="true" />
                <div class="row">
                    <div class="col-lg-1">
                        <s:textfield label="ID" name="passageiro.id" readonly="true" />
                    </div>
                    <div class="col-lg-3">
                        <s:textfield label="CPF" name="passageiro.pessoa.cpfFormat" readonly="true" />
                    </div>
                    <div class="col-lg-2">
                        <div class="form-group">
                            <s:textfield label="Celular" name="passageiro.pessoa.celular" readonly="true" />
                        </div>
                    </div>
                    <div class="col-lg-6">
                        <s:textfield label="E-mail" name="passageiro.email"  readonly="true" />
                    </div>
                </div>
            </s:form>
        </div>


        <section class="card shadow-sm d-flex" style="padding-top: 10px">
            <div class="list-position">
                <ul class="nav nav-tabs downTemp" role="tablist">
                    <%-- <li class="nav-item"><a class="nav-link active" id="profile-tab"
                    data-toggle="tab" href="#tab1" role="tab"> Ocorrências </a></li> --%>

                    <li class="nav-item downTemp">
                        <a class="nav-link active" id="profile-tab" data-toggle="tab" href="#tab2" role="tab">
                            Histórico de viagens 
                        </a>
                    </li>
                </ul>


                <div class="tab-content" id="myTabContent">

                    <%-- 
            <div class="tab-pane fade" id="tab1" role="tabpanel">
                    <%@include file="../passageiro/fragment/ocorrencias.jsp"%>
            </div>
                    --%>


                    <div class="tab-pane fade show active" id="tab2" role="tabpanel">
                        <%@include file="../passageiro/fragment/historico.jsp"%>
                    </div>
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
            <script type="text/javascript" src="../passageiro/js/script.js"></script>
            <script type="text/javascript"
            src="../passageiro/js/script_pagination.js"></script>
            <script type="text/javascript">
                     createPaginationHistory('${quantidadeHistorico}',
                             "paginationHistory", "${passageiro.id}");
            </script>
            <script src="https://code.jquery.com/jquery-3.6.0.js"
                    integrity="sha256-H+K7U5CnXl1h5ywQfKtSj8PCmoN9aaq30gDh27Xc0jk="
            crossorigin="anonymous"></script>
        </s:param>
    </s:include>
</compress:html>