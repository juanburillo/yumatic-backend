# SonarQube

In order to generate a successful SonarQube report, you must follow the following steps:

1. Execute `mvn clean install` to build the project.
2. Execute `mvn clean verify sonar:sonar -D sonar.token=sonar_token_here` where `sonar_token_here` is the secret token
provided by SonarQube.
3. Navigate to http://localhost:9000 and analyze the report.

If you need to create a new token:

1. Head to http://localhost:9000.
2. Log in using the following credentials:
    - User: `admin`
    - Password: `Admin123987@` (must be changed and hidden in production)
3. Go to `My Account` after clicking on your profile icon.
4. Go to the `Security` tab.
5. Generate a new token with type `Global Analysis Token`.