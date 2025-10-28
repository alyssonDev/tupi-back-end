/*
 * To change this license header, choose License Headers in Project PropertiesFile.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mobi.audax.base.restful.filter;

import io.jsonwebtoken.Jwts;
import mobi.audax.base.util.Constants;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.core.HttpHeaders;

/**
 *
 * @author links
 */
public class RestAuthenticationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain filter) throws IOException, ServletException {
        if (request instanceof HttpServletRequest) {
            var url = ((HttpServletRequest) request).getRequestURL().toString();
            if (url.contains("autenticacao")) {
                filter.doFilter(request, response);
            } else {
                var httpServletRequest = (HttpServletRequest) request;
                var authorizationHeader = httpServletRequest.getHeader(HttpHeaders.AUTHORIZATION);
                try {
                    var token = authorizationHeader.substring("Bearer".length()).trim();
                    Jwts.parserBuilder().setSigningKey(Constants.CHAVE).build().parseClaimsJws(token);
                    filter.doFilter(request, response);
                } catch (Exception e) {
                    if (response instanceof HttpServletResponse) {
                        HttpServletResponse httpServletResponse = (HttpServletResponse) response;
                        httpServletResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    }
                }
            }
        }
    }

    @Override
    public void destroy() {
    }

    @Override
    public void init(FilterConfig arg0) throws ServletException {
    }

}
