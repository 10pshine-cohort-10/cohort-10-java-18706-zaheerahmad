# cohort-10-java-18706-zaheerahmad
Cohort 10 — JAVA Fullstack (JAVA+ReactJS) assignment for ZaheerAhmad 

## Code quality (SonarQube)

Run these from the repository root.

1. Start a local server: `podman run -d --name sonarqube -p 9000:9000 docker.io/library/sonarqube:community`
2. Create a token at http://localhost:9000 and export it: `export SONAR_TOKEN=<token>`
3. Backend: `(cd Contact-Management-System-Backend && mvn clean verify sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.token=$SONAR_TOKEN)`
4. Frontend: `(cd Contact-Management-System-Frontend && npm run test:coverage && npx sonar-scanner-npm -Dsonar.host.url=http://localhost:9000 -Dsonar.token=$SONAR_TOKEN)`
