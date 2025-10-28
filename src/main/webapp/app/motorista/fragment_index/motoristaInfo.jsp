<%@taglib prefix="s" uri="/struts-tags"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%@ taglib uri="http://htmlcompressor.googlecode.com/taglib/compressor"
           prefix="compress"%>
<compress:html compressCss="true">

    <s:include value="../motorista/fragment_formulario/searchableHeader.jsp">
        <s:param name="action">listMotorista</s:param>
        <s:param name="title"></s:param>
    </s:include>

    <div class="">
        <div class="table-responsive">
            <table class="table table-striped table-advance table-hover">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Nome</th>
                        <th>CPF</th>
                        <th>Viagens</th>
                        <th>Aprovado em</th>
                        <th>Status</th>
                        <th class="text-right">A&ccedil;&otilde;es</th>
                    </tr>
                </thead>
                <tbody>
                    <s:iterator value="motoristaAprovado">
                        <tr>

                            <td>${id}</td>
                            <td>${pessoa.nome}</td>		
                            <td>${pessoa.cpfFormat}</td>
                            <td></td>
                            <td><s:date format="dd/MM/yyyy" name="dateAceito" /></td>
                            <td>Aprovado</td>
                            <td class="text-right-acoes">

                                <div class="dropdown-passageiro" id="dropdownMenuButton" data-toggle="dropdown"
                                     aria-haspopup="true" aria-expanded="false">
                                    <a type="button"><img
                                            src="../layout/img/seta_p_baixo.svg"></a>
                                    <div class="dropdown-menu" aria-labelledby="dropdownMenuButton">

                                        <a class="dropdown-item-small"
                                           onclick="window.location = 'prepareMotorista?motorista.id=${id}'">Conta do motorista<img class="img-config"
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