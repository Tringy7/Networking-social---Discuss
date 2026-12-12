FROM alpine:3.20

RUN apk add --no-cache ca-certificates curl tzdata

COPY minio /usr/bin/minio
RUN chmod +x /usr/bin/minio

EXPOSE 9000 9001
VOLUME ["/data"]

ENTRYPOINT ["minio"]
CMD ["server", "/data", "--console-address", ":9001"]
