package com.learnhub.integration;

import static org.assertj.core.api.Assertions.assertThat;

import tools.jackson.databind.JsonNode;
import com.learnhub.model.Category;
import com.learnhub.repository.CategoryRepository;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LearnHubApiIntegrationTest {

  @Container
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
    "postgres:16-alpine"
  )
    .withDatabaseName("learnhub_test")
    .withUsername("test")
    .withPassword(java.util.UUID.randomUUID().toString());

  @DynamicPropertySource
  static void configureDatabase(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @org.springframework.boot.test.web.server.LocalServerPort
  private int port;
  private final RestTemplate rest = new RestTemplate();

  @org.junit.jupiter.api.BeforeEach
  void configureClient() {
    rest.setUriTemplateHandler(new org.springframework.web.util.DefaultUriBuilderFactory("http://127.0.0.1:" + port));
    rest.setErrorHandler(new org.springframework.web.client.NoOpResponseErrorHandler());
    rest.setRequestFactory(new org.springframework.http.client.JdkClientHttpRequestFactory());
  }

  @Autowired
  private CategoryRepository categoryRepository;

  @Test
  void shouldCreateAndReadCategoryThroughHttp() {
    Category category = new Category();
    category.setName("Integration Testing");
    category.setDescription("Testing LearnHub API with PostgreSQL");

    ResponseEntity<Category> response = rest.postForEntity(
      "/api/categories",
      category,
      Category.class
    );

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().getId()).isNotNull();

    Long categoryId = response.getBody().getId();

    ResponseEntity<Category> getResponse = rest.getForEntity(
      "/api/categories/" + categoryId,
      Category.class
    );

    assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(getResponse.getBody()).isNotNull();
    assertThat(getResponse.getBody().getName()).isEqualTo(
      "Integration Testing"
    );

    assertThat(categoryRepository.findById(categoryId)).isPresent();
  }

  private JsonNode call(
    HttpMethod method,
    String path,
    Object body,
    int expected
  ) {

    var result = rest.exchange(
      "/api/" + path,
      method,
      new HttpEntity<>(body),
      JsonNode.class
    );
    assertThat(result.getStatusCode().value())
      .as("%s %s: %s", method, path, result.getBody())
      .isEqualTo(expected);
    return result.getBody();
  }

  @Test
  void prerequisiteAndEnrollmentLifecycle() {
    var category = call(
      HttpMethod.POST,
      "categories",
      Map.of("name", "Science"),
      200
    );
    var cat = "categories/" + category.get("id");
    call(HttpMethod.PUT, cat, Map.of("name", "Physics"), 200);
    call(HttpMethod.POST, "categories", Map.of("name", ""), 400);
    var basic = call(
      HttpMethod.POST,
      "courses",
      Map.of("title", "Basics", "category", category, "level", "BEGINNER"),
      200
    );
    var advanced = Map.of(
      "title",
      "Quantum",
      "category",
      category,
      "level",
      "ADVANCED",
      "prerequisites",
      java.util.List.of(basic)
    );
    var next = call(HttpMethod.POST, "courses", advanced, 200);
    var course = "courses/" + next.get("id");
    call(HttpMethod.PUT, course, advanced, 200);
    call(HttpMethod.GET, course, null, 200);
    call(HttpMethod.DELETE, cat, null, 409);
    var person = Map.of(
      "fullName",
      "Test Student",
      "email",
      "student@example.org"
    );
    var learner = call(HttpMethod.POST, "learners", person, 200);
    var student = "learners/" + learner.get("id");
    call(HttpMethod.PUT, student, person, 200);
    call(HttpMethod.GET, student, null, 200);
    call(HttpMethod.POST, "learners", person, 409);
    var join = "enrollments?learnerId=" + learner.get("id") + "&courseId=";
    call(HttpMethod.POST, join + next.get("id"), null, 409);
    var first = call(HttpMethod.POST, join + basic.get("id"), null, 200);
    var path = "enrollments/" + first.get("id");
    call(HttpMethod.POST, join + basic.get("id"), null, 409);
    call(HttpMethod.PATCH, path + "/progress?value=101", null, 400);
    call(HttpMethod.PATCH, path + "/progress?value=100", null, 200);
    assertThat(
      call(HttpMethod.GET, path, null, 200).get("status").asText()
    ).isEqualTo("COMPLETED");
    var second = call(HttpMethod.POST, join + next.get("id"), null, 200);
    for (String list : java.util.List.of(
      "categories",
      "learners",
      "courses?level=BEGINNER",
      "courses?title=quantum",
      "courses?categoryId=" + category.get("id"),
      "enrollments?learnerId=" + learner.get("id")
    ))
      assertThat(call(HttpMethod.GET, list, null, 200).size()).isPositive();
    for (String item : java.util.List.of(
      "enrollments/" + second.get("id"),
      path,
      student,
      course,
      "courses/" + basic.get("id"),
      cat
    )) {
      call(HttpMethod.DELETE, item, null, 200);
      call(HttpMethod.GET, item, null, 404);
    }
  }
}

