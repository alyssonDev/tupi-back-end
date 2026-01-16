# Estágio 1: Compilação com Maven
FROM maven:3.8.1-openjdk-11 AS build
WORKDIR /app

# DECLARAÇÃO DE ARGUMENTOS (Necessário para o Railway injetar as variáveis no BUILD)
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

# Copia os arquivos do projeto
COPY . .

# Substituindo placeholders nos arquivos de propriedades usando @ como delimitador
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

# Log de verificação (Opcional - ajuda a debugar nos logs do Railway se a URL entrou)
RUN echo "Verificando se a URL do banco foi injetada:" && grep "jdbc.url" src/main/resources/jdbc.properties

# Agora compila com os arquivos já alterados
RUN mvn clean package -DskipTests

# Estágio 2: Execução no Tomcat
FROM tomcat:9.0-jdk11-openjdk-slim

# Instalação do Chrome para o Selenium (Google Chrome Stable)
RUN apt-get update && apt-get install -y wget gnupg --no-install-recommends \
    && wget -q -O - https://dl-ssl.google.com/linux/linux_signing_key.pub | apt-key add - \
    && echo "deb [arch=amd64] http://dl.google.com/linux/chrome/deb/ stable main" >> /etc/apt/sources.list.d/google.list \
    && apt-get update && apt-get install -y google-chrome-stable \
    && rm -rf /var/lib/apt/lists/*

# Copia o WAR gerado para o Tomcat como ROOT.war (para ser a aplicação principal)
COPY --from=build /app/target/*.war /usr/local/tomcat/webapps/ROOT.war

# Portas
EXPOSE 8080
EXPOSE 3901

CMD ["catalina.sh", "run"]