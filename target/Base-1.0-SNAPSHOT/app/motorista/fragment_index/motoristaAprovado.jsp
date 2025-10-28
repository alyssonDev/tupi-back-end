<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
           prefix="compress"%>
<compress:html compressCss="true">


    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-striped table-advance table-hover">
                <thead>
                    <tr>

                        <th>Nome</th>
                        <th>CPF</th>
                        <th>Data da solicitação</th>
                        <th>Status</th>
                        <th class="text-right">A&ccedil;&otilde;es</th>
                    </tr>
                </thead>
                <tbody>
                    <s:iterator value="motoristaAprovado">
                        <tr>	
                            <td>${pessoa.nome}</td>
                            <td>${pessoa.cpfFormat}</td>
                            <td><s:date format="dd/MM/yyyy" name="dateAceito" /></td>
                            <td class="text-center">Aprovado</td>
                            <td class="text-right-acoes">

                                <div class="dropdown-passageiro">
                                    <a type="button" id="dropdownMenuButton" data-toggle="dropdown"
                                       aria-haspopup="true" aria-expanded="false"><img
                                            src="../layout/img/seta_p_baixo.svg"></a>
                                    <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">

                                        <a class="dropdown-item-small"
                                           onclick="window.location = 'prepareMotoristaNovo?motorista.id=${id}'">Conta
                                            do motorista<img class="img-config"
                                                             src="../layout/img/user_config_icon.svg">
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


</section>




</compress:html>