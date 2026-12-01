FROM eclipse-temurin:27-jdk AS build
WORKDIR /workspace
RUN apt-get update && apt-get install -y --no-install-recommends maven ca-certificates \
    && rm -rf /var/lib/apt/lists/*
COPY pom.xml .
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress verify

FROM eclipse-temurin:27-jre
ENV CATALINA_HOME=/opt/tomcat
ENV PATH="/opt/tomcat/bin:${PATH}"
RUN apt-get update && apt-get install -y --no-install-recommends ca-certificates curl tar \
    && rm -rf /var/lib/apt/lists/* \
    && mkdir -p "${CATALINA_HOME}" \
    && curl -fL --retry 3 "https://dlcdn.apache.org/tomcat/tomcat-11/v11.0.29/bin/apache-tomcat-11.0.29.tar.gz" -o /tmp/tomcat.tar.gz \
    && echo "be277ce58876a584653f980fd695c82e6708029f05fc7ad9fcfbdcede3836ae6ffa4f858eac26de6ff938f130f31158be8a54b5f546393ea1ad5da0cd202873c  /tmp/tomcat.tar.gz" | sha512sum --check - \
    && tar -xzf /tmp/tomcat.tar.gz --strip-components=1 -C "${CATALINA_HOME}" \
    && rm /tmp/tomcat.tar.gz \
    && rm -rf "${CATALINA_HOME}/webapps" \
    && mkdir -p "${CATALINA_HOME}/webapps" \
    && sed -i 's/port="8080"/port="${PORT:-8080}"/' "${CATALINA_HOME}/conf/server.xml"
ENV JAVA_TOOL_OPTIONS="-Dorg.apache.tomcat.util.digester.PROPERTY_SOURCE=org.apache.tomcat.util.digester.EnvironmentPropertySource"
COPY --from=build /workspace/target/ROOT.war /opt/tomcat/webapps/ROOT.war
EXPOSE 10000
CMD ["catalina.sh", "run"]