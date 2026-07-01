FROM 10.13.5.60:8082/repository/docker-private/wildfly/monpay-e-token:dev-v1
WORKDIR /opt/jboss/wildfly
COPY /target/*.war standalone/deployments/
EXPOSE 8080 9990
CMD ["./bin/standalone.sh", "-b", "0.0.0.0"]