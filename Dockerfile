# Build stage: compile and package with Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY src ./src
RUN mvn -q -B package && cp target/dukemud-*.jar /dukemud.jar

# Runtime stage: just a JRE.  The CircleMUD lib is not part of the image;
# mount it at /mud/lib (the server writes player and rent files there).
# /mud is world-searchable so the container also works with `--user uid:gid`.
FROM eclipse-temurin:21-jre
RUN useradd --system --create-home --home-dir /mud mud \
 && mkdir -p /mud/lib \
 && chmod 755 /mud
COPY --from=build /dukemud.jar /opt/dukemud/dukemud.jar
WORKDIR /mud
USER mud
EXPOSE 4000
ENTRYPOINT ["java", "-jar", "/opt/dukemud/dukemud.jar", "-d", "/mud/lib"]
CMD ["4000"]
