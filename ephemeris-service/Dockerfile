# Sidereal chart service: unmodified Swiss Ephemeris (pinned in native/swisseph.version) + Java REST wrapper.
# Build:  docker build -t guravenamah/ephemeris-service ephemeris-service
# Run:    docker run -p 8080:8080 guravenamah/ephemeris-service
# Try:    curl 'http://localhost:8080/chart?date=1944-05-21&time=19:01:15&tz=Asia/Kolkata&lat=13.6667&lon=79.3333'

FROM eclipse-temurin:21-jdk-noble AS build
RUN apt-get update \
 && apt-get install -y --no-install-recommends gcc libc6-dev git maven ca-certificates \
 && rm -rf /var/lib/apt/lists/*
WORKDIR /src
COPY native/ native/
RUN ./native/build.sh /opt/swisseph
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src/ src/
# Tests run against the freshly built library: book charts, JPL cross-check, IAE ayanamsa, REST API.
RUN mvn -B -q -Dnative.dir=/opt/swisseph package

FROM eclipse-temurin:21-jre-noble
RUN useradd --system --uid 10001 swe
COPY --from=build /opt/swisseph/libswejni.so /opt/swisseph/libswejni.so
COPY --from=build /opt/swisseph/ephe/ /opt/swisseph/ephe/
COPY --from=build /src/target/ephemeris-service-*.jar /opt/app/ephemeris-service.jar
ENV SWE_LIB=/opt/swisseph/libswejni.so \
    SWE_EPHE_PATH=/opt/swisseph/ephe \
    PORT=8080
USER swe
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s CMD wget -qO- http://localhost:${PORT}/health >/dev/null 2>&1 || exit 1
ENTRYPOINT ["java", "-jar", "/opt/app/ephemeris-service.jar"]
