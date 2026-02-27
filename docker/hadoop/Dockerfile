FROM eclipse-temurin:21-jdk-jammy

ARG HADOOP_VERSION=3.4.2

ENV DEBIAN_FRONTEND=noninteractive
ENV HADOOP_HOME=/opt/hadoop
ENV HADOOP_CONF_DIR=/opt/hadoop/etc/hadoop
ENV PATH=/opt/hadoop/bin:/opt/hadoop/sbin:$PATH

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        bash \
        curl \
        procps \
        tar \
    && rm -rf /var/lib/apt/lists/*

RUN set -eux; \
    curl -fsSLO "https://downloads.apache.org/hadoop/common/hadoop-${HADOOP_VERSION}/hadoop-${HADOOP_VERSION}.tar.gz"; \
    curl -fsSLO "https://downloads.apache.org/hadoop/common/hadoop-${HADOOP_VERSION}/hadoop-${HADOOP_VERSION}.tar.gz.sha512"; \
    sha512sum -c "hadoop-${HADOOP_VERSION}.tar.gz.sha512"; \
    tar -xzf "hadoop-${HADOOP_VERSION}.tar.gz" -C /opt; \
    mv "/opt/hadoop-${HADOOP_VERSION}" /opt/hadoop; \
    rm -f "hadoop-${HADOOP_VERSION}.tar.gz" "hadoop-${HADOOP_VERSION}.tar.gz.sha512"

RUN mkdir -p /var/lib/hadoop/hdfs/namenode \
    /var/lib/hadoop/hdfs/datanode \
    /opt/hadoop/logs

COPY docker/hadoop/conf/core-site.xml ${HADOOP_CONF_DIR}/core-site.xml
COPY docker/hadoop/conf/hdfs-site.xml ${HADOOP_CONF_DIR}/hdfs-site.xml
COPY docker/hadoop/conf/mapred-site.xml ${HADOOP_CONF_DIR}/mapred-site.xml
COPY docker/hadoop/conf/yarn-site.xml ${HADOOP_CONF_DIR}/yarn-site.xml
COPY docker/hadoop/conf/workers ${HADOOP_CONF_DIR}/workers
COPY docker/hadoop/entrypoint.sh /entrypoint.sh

RUN chmod +x /entrypoint.sh

EXPOSE 9000 9864 9870 8088 19888

ENTRYPOINT ["/entrypoint.sh"]
