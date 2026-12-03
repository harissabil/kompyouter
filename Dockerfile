FROM eclipse-temurin:21-jre
WORKDIR /app
COPY server/build/install/server /app/server
COPY app/webApp/build/dist/wasmJs/productionExecutable /app/web
ARG BUILD_ID
RUN sed -i "s|src=\"webApp.js\"|src=\"webApp.js?v=${BUILD_ID}\"|" /app/web/index.html
ENV PORT=8080 WEB_ROOT=/app/web
EXPOSE 8080
CMD ["/app/server/bin/server"]
