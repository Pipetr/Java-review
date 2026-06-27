# devbox: the container where Java code writes, compiles, and run
FROM eclipse-temurin:21-jdk

RUN apt-get update && \
    apt-get install -y --no-install-recommends maven git curl unzip nano less && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /workspace

# Keep the container alive so you can `docker exec` into it whenever you want.
CMD ["sleep", "infinity"]
