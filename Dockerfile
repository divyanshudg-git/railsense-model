FROM eclipse-temurin:21-jdk-noble AS java-build
WORKDIR /workspace/backend-java

COPY backend-java/mvnw ./mvnw
COPY backend-java/pom.xml ./pom.xml
COPY backend-java/.mvn ./.mvn
RUN chmod +x ./mvnw \
    && ./mvnw -B -DskipTests dependency:go-offline

COPY backend-java/src ./src
RUN ./mvnw -B -DskipTests package

FROM eclipse-temurin:21-jre-noble
RUN apt-get update \
    && apt-get install -y --no-install-recommends python3 python3-venv \
    && rm -rf /var/lib/apt/lists/* \
    && python3 -m venv /opt/venv

ENV PATH="/opt/venv/bin:${PATH}" \
    PORT=80 \
    RAILSENSE_MODEL_URL=http://127.0.0.1:8001 \
    RAILSENSE_MODEL_PATH=/app/artifacts/xgboost_failure_model.pkl \
    SPRING_DATASOURCE_URL="jdbc:h2:mem:railsense;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"

WORKDIR /app
COPY requirements.txt ./requirements.txt
RUN pip install --no-cache-dir -r requirements.txt

COPY artifacts/xgboost_failure_model.pkl ./artifacts/xgboost_failure_model.pkl
COPY inference ./inference
COPY scripts ./scripts
COPY start-services.sh ./start-services.sh
COPY --from=java-build /workspace/backend-java/target/railsense-backend-0.1.0-SNAPSHOT.jar ./railsense.jar

RUN chmod +x /app/start-services.sh
EXPOSE 80
ENTRYPOINT ["/app/start-services.sh"]
