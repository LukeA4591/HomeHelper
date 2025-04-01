# SENG302 HomeHelper Project
Basic project using ```gradle```, ```Spring Boot```, ```Thymeleaf```, and ```GitLab CI```.

## How to run
#### 1.1 - Environment variables
In IntelliJ (or your terminal) set the following environment variables as follows:
```
MAIL_USERNAME=donotreplyhomehelper@gmail.com
MAIL_PASSWORD=iywyeqimdxutoarq
```
If working in IntelliJ, go to Run -> Edit Configurations -> bootRun -> Environment variables and paste in this line:
```
MAIL_USERNAME=donotreplyhomehelper@gmail.com;MAIL_PASSWORD=iywyeqimdxutoarq
```

### 1.2 - Running the project
From the root directory ...

On Linux:
```
./gradlew bootRun
```

On Windows:
```
gradlew bootRun
```

By default, the application will run on local port 8080 [http://localhost:8080](http://localhost:8080)

### 2 - Using the application
> You may want to include information here about how to use the application, notably:
> - disclosing known issues (and workarounds if applicable)

> Default user credentials to sign in with:
> - Email: test@example.com
> - Password: Abc123!!

Everything should now be up and running, so you can load up your preferred browser and connect to the application at
[http://localhost:8080](http://localhost:8080).

To register an account, you will need to use an email that you can access because the application will email
confirm the account.

Once signed in, you can create and edit renovation records with rooms and tasks. You can also view your profile page and change your profile picture.
You can update your account's password and reset it if need be.

## How to run tests

### Unit tests

From the root directory ...

On Linux:
```
./gradlew test
```

On Windows:
```
gradlew test
```

### Integration tests
From the root directory ...

Ensure that the following environment variables are set:
```
MAIL_USERNAME=donotreplyhomehelper@gmail.com
MAIL_PASSWORD=iywyeqimdxutoarq
```

On Linux:
```
./gradlew integration
```

On Windows:
```
gradlew integration
```

## Technologies
This project makes use of several technologies that you will have to work with. Here are some helpful links to documentation/resources for the big one:

- [Spring Boot](https://spring.io/projects/spring-boot) - Used to provide http server functionality
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa) - Used to implement JPA (Java Persistence API) repositories
- [h2](https://www.h2database.com/html/main.html) - Used as an SQL JDBC and embedded database
- [Thymeleaf](https://www.thymeleaf.org/) - A templating engine to render HTML on the server, as opposed to a separate client-side application (such as React)
- [Gradle](https://gradle.org/) - A build tool that greatly simplifies getting application up and running, even managing our dependencies (for those who did SENG202, you can think of Gradle as a Maven replacement)
- [Spring Boot Gradle Plugin](https://docs.spring.io/spring-boot/docs/3.0.2/gradle-plugin/reference/html/) - Allows us to more easily integrate our Spring Boot application with Gradle

## Contributors

- Luke Armstrong
- Sophia Copley
- Corey Hines
- James Li
- Heather Peters
- Hayden Topperwien
- David Williamson
- SENG302 teaching team

## References

- [Spring Boot Docs](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [Spring JPA docs](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Thymeleaf Docs](https://www.thymeleaf.org/documentation.html)
- [Learn resources](https://learn.canterbury.ac.nz/course/view.php?id=17797&section=8)
