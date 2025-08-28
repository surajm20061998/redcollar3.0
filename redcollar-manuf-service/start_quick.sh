cd ../redcollar-manuf-kjar
mvn clean install
cd ../redcollar-model
mvn clean install
cd ../redcollar-manuf-service
mvn clean install
mvn spring-boot:run