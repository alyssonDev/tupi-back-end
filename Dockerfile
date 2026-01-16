# Estágio 1: Compilação com Maven (Versão atualizada para evitar bugs de Cgroups)
FROM maven:3.8.4-openjdk-11 AS build
WORKDIR /app

# DECLARAÇÃO DE ARGUMENTOS (O Railway injetará os valores das suas 'Variables')
ARG JDBC_URL
ARG JDBC_USER
ARG JDBC_PASS
ARG CAPTCHA_PRIVATE
ARG CAPTCHA_PUBLIC
ARG ASAAS_TOKEN_PRO
ARG ASAAS_COBRANCA_URL
ARG ASAAS_CLIENTE_URL
ARG ASAAS_ESTORNO_URL
ARG CRYPT_PASS
ARG PAGBANK_TOKEN
ARG PAGBANK_PUBLIC_KEY
ARG PAGBANK_PIX_URL
ARG PAGBANK_CREDIT_URL
ARG PAGBANK_DEBIT_URL
ARG PAGBANK_CANCEL_URL
ARG RAILWAY_PRIVATE_DOMAIN
ARG SOCKET_PORT

# Copia os arquivos do projeto para o container
COPY . .

# Substituindo placeholders nos arquivos de propriedades usando @ como delimitador
# Isso garante que as barras (/) nas URLs não quebrem o comando sed
RUN sed -i "s@\${JDBC_URL}@${JDBC_URL}@g" src/main/resources/jdbc.properties && \
    sed -i "s@\${JDBC_USER}@${JDBC_USER}@g" src/main/resources/jdbc.properties && \
    sed -i "s@\${JDBC_PASS}@${JDBC_PASS}@g" src/main/resources/jdbc.properties && \
    sed -i "s@\${CAPTCHA_PRIVATE}@${CAPTCHA_PRIVATE}@g" src/main/resources/system.properties && \
    sed -i "s@\${CAPTCHA_PUBLIC}@${CAPTCHA_PUBLIC}@g" src/main/resources/system.properties && \
    sed -i "s@\${ASAAS_TOKEN_PRO}@${ASAAS_TOKEN_PRO}@g" src/main/resources/system.properties && \
    sed -i "s@\${ASAAS_COBRANCA_URL}@${ASAAS_COBRANCA_URL}@g" src/main/resources/system.properties && \
    sed -i "s@\${ASAAS_CLIENTE_URL}@${ASAAS_CLIENTE_URL}@g" src/main/resources/system.properties && \
    sed -i "s@\${ASAAS_ESTORNO_URL}@${ASAAS_ESTORNO_URL}@g" src/main/resources/system.properties && \
    sed -i "s@\${CRYPT_PASS}@${CRYPT_PASS}@g" src/main/resources/system.properties && \
    sed -i "s@\${PAGBANK_TOKEN}@${PAGBANK_TOKEN}@g" src/main/resources/system.properties && \
    sed -i "s@\${PAGBANK_PUBLIC_KEY}@${PAGBANK_PUBLIC_KEY}@g" src/main/resources/system.properties && \
    sed -i "s@\${PAGBANK_PIX_URL}@${PAGBANK_PIX_URL}@g" src/main/resources/system.properties && \
    sed -i "s@\${PAGBANK_CREDIT_URL}@${PAGBANK_CREDIT_URL}@g" src/main/resources/system.properties && \
    sed -i "s@\${PAGBANK_DEBIT_URL}@${PAGBANK_DEBIT_URL}@g" src/main/resources/system.properties && \
    sed -i "s@\${PAGBANK_CANCEL_URL}@${PAGBANK_CANCEL_URL}@g" src/main/resources/system.properties && \
    sed -i "s@\${RAILWAY_PRIVATE_DOMAIN}@${RAILWAY_PRIVATE_DOMAIN}@g" src/main/resources/system.properties && \
    sed -i "s@\${SOCKET_PORT}@${SOCKET_PORT}@g" src/main/resources/system.properties

# Log de diagnóstico para confirmar a injeção nos logs de build do Railway
RUN echo "DEBUG: Verificando URL do banco configurada:" && grep "jdbc.url" src/main/resources/jdbc.properties

# Compila o .war ignorando testes
RUN mvn clean package -DskipTests

# Estágio 2: Execução no Tomcat (Usando imagem com correção para Java 11 + Cgroups V2)
FROM tomcat:9.0.65-jdk11-openjdk-slim

# Variáveis de ambiente para otimizar o Java em containers
# XX:MaxRAMPercentage=75.0 garante que o Java deixe 25% para o SO e o Chrome
ENV JAVA_OPTS="-Djava.awt.headless=true -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=50.0"

# Instalação do Google Chrome Stable para o Selenium/Chrome Driver
RUN apt-get update && apt-get install -y wget gnupg --no-install-recommends \
    && wget -q -O - https://dl-ssl.google.com/linux/linux_signing_key.pub | apt-key add - \
    && echo "deb [arch=amd64] http://dl.google.com/linux/chrome/deb/ stable main" >> /etc/apt/sources.list.d/google.list \
    && apt-get update && apt-get install -y google-chrome-stable \
    && apt-get clean && rm -rf /var/lib/apt/lists/*

# Copia o WAR para o Tomcat como ROOT.war para ser acessível na URL principal (/)
COPY --from=build /app/target/*.war /usr/local/tomcat/webapps/ROOT.war

# Expõe as portas da aplicação e do socket
EXPOSE 8080
EXPOSE 3901

# Comando para iniciar o Tomcat
CMD ["catalina.sh", "run"]