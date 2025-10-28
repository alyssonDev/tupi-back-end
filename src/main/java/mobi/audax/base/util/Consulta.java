package mobi.audax.base.util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.hibernate.sql.JoinType;

import mobi.audax.base.enumeration.ConversaoValorConsultaEnum;
import mobi.audax.base.enumeration.OperadorConsultaEnum;

public class Consulta implements Serializable {

    private final List<HibernateAlias> alias;
    private OperadorConsultaEnum operador;
    private ConversaoValorConsultaEnum conversao;

    private String campo;
    private String valor;
    private int limiteResultados = 10;
    private int paginaAtual = 1;
    private int qtdResultados = 0;
    private List<Criterion> criterions;
    private List<Order> orders;
    private String order = "";
    private String ordem = "asc";

    public Consulta() {
        this.operador = OperadorConsultaEnum.LIKE_ALL;
        this.conversao = ConversaoValorConsultaEnum.STRING;
        this.alias = new ArrayList<>();
        if (this.criterions == null) {
            this.criterions = new ArrayList<>();
            this.orders = new ArrayList<>();
        }
    }

    public Consulta(String campo) {
        this.operador = OperadorConsultaEnum.LIKE_ALL;
        this.conversao = ConversaoValorConsultaEnum.STRING;
        this.alias = new ArrayList<>();
        if (this.criterions == null) {
            this.criterions = new ArrayList<>();
            this.orders = new ArrayList<>();
        }
        this.campo = campo;
    }

    /**
     * createCriterion Função monta o objeto Criterion GenerateSwagger partir de informações
     * para construção do comando SQL
     *
     * @param campo String
     * @param valor String
     * @param operador OperadorConsultaEnum
     * @param conversao ConversaoValorConsultaEnum
     * @return Criterion
     */
    public Criterion createCriterion(String campo, String valor, OperadorConsultaEnum operador, ConversaoValorConsultaEnum conversao) {
        Object value = null;
        switch (conversao) {
            case BIGDECIMAL:
                value = Util.toBigDecimal(valor);
                break;
            case BIGINTEGER:
                value = Util.toBigInteger(valor);
                break;
            case DOUBLE:
                value = Util.toDouble(valor);
                break;
            case INTEGER:
                value = Util.toInteger(valor);
                break;
            case LONG:
                value = Util.toLong(valor);
                break;
            case STRING:
                value = valor == null ? "" : String.valueOf(valor);
                break;
        }

        switch (operador) {
            case LIKE_ALL:
                return Restrictions.ilike(campo, "%" + value + "%");
            case LIKE_BEGIN:
                return Restrictions.ilike(campo, value + "%");
            case LIKE_END:
                return Restrictions.ilike(campo, "%" + value);
            case EQUALS:
                return Restrictions.eq(campo, value);
            case GREATER:
                return Restrictions.gt(campo, value);
            case GREATER_OR_EQUALS:
                return Restrictions.ge(campo, value);
            case LESS:
                return Restrictions.lt(campo, value);
            case LESS_OR_EQUALS:
                return Restrictions.le(campo, value);
            default:
                return null;
        }
    }

    public List<Criterion> getCondicaoConsulta() {
        if (StringUtils.isNotBlank(campo)) {
            this.criterions.add(this.createCriterion(getCampo(), getValor(), getOperador(), getConversao()));
        }
        return criterions;
    }

    public void addAliasTable(String table, String alias) {
        addAliasTable(table, alias, JoinType.INNER_JOIN);
    }

    public void addAliasTable(String table, String alias, JoinType joinType) {
        this.alias.add(new HibernateAlias(table, alias, joinType));
    }

    public List<HibernateAlias> getAliasTable() {
        return this.alias;
    }

    /**
     * Cria condição de consulta in
     *
     * @param campo String Nome do campo que deseja filtrar
     * @param i Collection Coleção com os dados que irá carregar para
     * comparação.
     */
    public void in(String campo, Collection i) {
        this.criterions.add(Restrictions.in(campo, i));
    }

    public int getQtdResultados() {
        return qtdResultados;
    }

    public void setQtdResultados(int qtdResultados) {
        this.qtdResultados = qtdResultados;
    }

    public OperadorConsultaEnum getOperador() {
        return operador;
    }

    public void setOperador(OperadorConsultaEnum operador) {
        this.operador = operador;
    }

    public ConversaoValorConsultaEnum getConversao() {
        return conversao;
    }

    public void setConversao(ConversaoValorConsultaEnum conversao) {
        this.conversao = conversao;
    }

    /**
     * Obtem os valores dos Criteions, caso exista condição em consulta ou
     * consulta in e qualquer outra consulta que venha ser alimentado. Em caso
     * de não está instanciado GenerateSwagger função ela se iniciará. Caso contrário
     * retornará o valor corrente.
     *
     * @return List
     */
    public List<Criterion> getCriterions() {
        return criterions;
    }

    public void clearCriterion() {
        this.criterions = null;
        this.criterions = new ArrayList<>();
    }

    public void addCriterion(Criterion criterion) {
        this.criterions.add(criterion);
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }

    public void addOrder(Order order) {
        this.orders.add(order);
    }

    public String getCampo() {
        return campo;
    }

    public void setCampo(String campo) {
        this.campo = campo;
    }

    public int getLimiteResultados() {
        return limiteResultados;
    }

    public void setLimiteResultados(int limiteResultados) {
        this.limiteResultados = limiteResultados;
    }

    public String getValor() {
        return StringUtils.trimToEmpty(valor);
    }

    public void setValor(String valor) {
        this.valor = valor;
    }

    public int getPaginaAtual() {
        return paginaAtual;
    }

    public void setPaginaAtual(int paginaAtual) {
        this.paginaAtual = paginaAtual;
    }

    //metodo que calcula GenerateSwagger paginaçao de resultados.
    public int getPaginacao() {
        return (this.getPaginaAtual() - 1) * this.getLimiteResultados();
    }

    public int getPaginas() {
        return (int) Math.ceil((double) this.getQtdResultados() / (double) this.getLimiteResultados());
    }

    public String getOrdem() {
        return ordem;
    }

    public void setOrdem(String ordem) {
        this.ordem = ordem;
    }

    public String getOrder() {
        if (this.order == null || this.order.trim().equals("")) {
            this.order = this.getCampo();
        }
        return order;
    }

    public void setOrder(String order) {
        this.order = order;
    }
}
