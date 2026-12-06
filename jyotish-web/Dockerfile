# Dasha and transit heat viewer: page + REST over jyotish-core and the unmodified Swiss Ephemeris.
# Build (from the repository root):  docker build -f jyotish-web/Dockerfile -t guravenamah/jyotish-web .
# Run:                                docker run -p 8080:8080 guravenamah/jyotish-web
#   Saved charts go to /data/people.tsv; mount a folder there to keep them (deploy.sh mounts ~/.guravenamah).
# Open:                               http://localhost:8080/

FROM eclipse-temurin:21-jdk-noble AS build
RUN apt-get update \
 && apt-get install -y --no-install-recommends gcc libc6-dev git maven ca-certificates \
 && rm -rf /var/lib/apt/lists/*
WORKDIR /src
COPY ephemeris-service/native/ ephemeris-service/native/
RUN ./ephemeris-service/native/build.sh /opt/swisseph
COPY . .
RUN mvn -B -q -Dnative.dir=/opt/swisseph install

FROM eclipse-temurin:21-jre-noble
RUN useradd --system --uid 10001 swe && mkdir /data && chown swe /data
COPY --from=build /opt/swisseph/libswejni.so /opt/swisseph/libswejni.so
COPY --from=build /opt/swisseph/ephe/ /opt/swisseph/ephe/
COPY --from=build /src/jyotish-web/target/jyotish-web-*.jar /opt/app/jyotish-web.jar
COPY --from=build /src/jyotish-web/target/lib/ /opt/app/lib/
ENV SWE_LIB=/opt/swisseph/libswejni.so \
    SWE_EPHE_PATH=/opt/swisseph/ephe \
    PEOPLE_FILE=/data/people.tsv \
    PORT=8080
USER swe
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/opt/app/jyotish-web.jar"]
