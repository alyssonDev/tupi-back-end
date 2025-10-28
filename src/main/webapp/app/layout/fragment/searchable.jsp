<%@taglib prefix="s" uri="/struts-tags"%>
<section class="card">

    <div class="card-body">
        <img onClick="window.location = 'cadastraveis'" src="../layout/img/return_icon.svg" class="img-return">
    </div>
    <header class="card-header-user"> ${param.title} </header>

    <div class="card-body">

        <form acceptcharset="UTF-8" method="post" action="${param.action}"
              theme="bootstrap">
            <div class="row">
                <div class="col-lg-3">
                    <div class="form-group">
                        <label>Filtrar:</label>
                        <div>
                            <s:select name="consulta.campo" list="camposConsultaEnum"
                                      listKey="key" listValue="value" cssClass="form-control" />
                        </div>
                    </div>
                </div>
                <div class="col-lg-3">
                    <div class="form-group">
                        <label>Exibir</label>
                        <div>
                            <s:select name="consulta.limiteResultados"
                                      list="limiteResultadoEnum" listKey="quantidade"
                                      listValue="descricao" cssClass="form-control" />
                        </div>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="form-group">
                        <div>

                            <div class="form-group">
                                <label>&nbsp;</label>
                                <div class="input-group m-bot15 right">
                                    <s:textfield
                                        style="border-radius: 5.97108px 0px 0px 6.8241px !important;"
                                        name="consulta.valor" id="consulta.valor"
                                        placeholder="Digite o que você quer encontrar"
                                        cssClass="form-control rounded" />
                                    <span class="input-group-addon">
                                        <button
                                            style="border-radius: 0px 5.97108px 6.8241px 0px; width: 100% !important; height: 100%"
                                            type="submit" class="btn-buscar btn btn-primary">
                                            <i class="fa fa-search"></i>
                                        </button>
                                    </span>
                                </div>
                            </div>

                        </div>
                    </div>

                </div>
            </div>

        </form>
    </div>