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
