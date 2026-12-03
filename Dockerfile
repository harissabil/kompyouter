FROM eclipse-temurin:21-jre
WORKDIR /app
COPY server/build/install/server /app/server
COPY app/webApp/build/dist/wasmJs/productionExecutable /app/web
ENV PORT=8080 WEB_ROOT=/app/web
EXPOSE 8080
CMD ["/app/server/bin/server"]
