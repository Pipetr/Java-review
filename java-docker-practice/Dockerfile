# devbox: the container where you write, compile, and run Java code.
FROM eclipse-temurin:21-jdk

RUN apt-get update && \
    apt-get install -y --no-install-recommends maven git curl unzip nano less && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /workspace

# Keep the container alive so you can `docker exec` into it whenever you want.
CMD ["sleep", "infinity"]
