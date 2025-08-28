cd ../redcollar-twin-kjar
mvn clean install

cd ../redcollar-model
mvn clean install

cd ../redcollar-twin-service
mvn clean install

SPRING_BOOT_RUN_OPTS="-Dorg.kie.server.startup.strategy=LocalContainersStartupStrategy"
mvn spring-boot:run -Dspring-boot.run.jvmArguments="$SPRING_BOOT_RUN_OPTS"
