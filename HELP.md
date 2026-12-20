# Getting Started

## Run JobShield AI

The application checks a pasted job description for common warning signs. From the project root, run:

```powershell
.\mvnw.cmd spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080) in a browser. Paste a job description and choose **Analyze job posting**.

The page sends the description to `POST /api/analyze` as JSON:

```json
{"description":"Applicants must pay a registration fee before interviews."}
```

The response contains a risk score from 0 to 100 and any matched indicators. This score reflects warning signs only; it is not proof that a job is fraudulent. This first version uses local rules and does not save descriptions.

### Reference Documentation
For further reference, please consider the following sections:

* [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
* [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/4.2.1/maven-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/4.2.1/maven-plugin/build-image.html)
* [Spring Web](https://docs.spring.io/spring-boot/4.2.1/reference/web/servlet.html)
* [Validation](https://docs.spring.io/spring-boot/4.2.1/reference/io/validation.html)

### Guides
The following guides illustrate how to use some features concretely:

* [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
* [Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content/)
* [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)
* [Validation](https://spring.io/guides/gs/validating-form-input/)

### Maven Parent overrides

Due to Maven's design, elements are inherited from the parent POM to the project POM.
While most of the inheritance is fine, it also inherits unwanted elements like `<license>` and `<developers>` from the parent.
To prevent this, the project POM contains empty overrides for these elements.
If you manually switch to a different parent and actually want the inheritance, you need to remove those overrides.

