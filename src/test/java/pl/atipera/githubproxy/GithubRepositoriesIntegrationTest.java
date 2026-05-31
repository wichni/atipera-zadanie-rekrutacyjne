package pl.atipera.githubproxy;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.notFound;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.reset;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock(@ConfigureWireMock(baseUrlProperties = "github.api.base-url"))
class GithubRepositoriesIntegrationTest {

    @LocalServerPort
    private int port;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private RestClient restClient;

    @BeforeEach
    void setUp() {
        reset();
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
    }

    @Test
    void returnsOnlyNonForkRepositoriesWithBranches() throws Exception {
        stubFor(get(urlEqualTo("/users/octocat/repos"))
                .willReturn(okJson("""
                        [
                          {
                            "name": "hello-world",
                            "owner": { "login": "octocat" },
                            "fork": false
                          },
                          {
                            "name": "forked-repo",
                            "owner": { "login": "octocat" },
                            "fork": true
                          },
                          {
                            "name": "empty-repo",
                            "owner": { "login": "octocat" },
                            "fork": false
                          }
                        ]
                        """)));

        stubFor(get(urlEqualTo("/repos/octocat/hello-world/branches"))
                .willReturn(okJson("""
                        [
                          {
                            "name": "main",
                            "commit": { "sha": "1111111111111111111111111111111111111111" }
                          },
                          {
                            "name": "develop",
                            "commit": { "sha": "2222222222222222222222222222222222222222" }
                          }
                        ]
                        """)));

        stubFor(get(urlEqualTo("/repos/octocat/empty-repo/branches"))
                .willReturn(okJson("[]")));

        String response = restClient.get()
                .uri("/api/users/octocat/repositories")
                .retrieve()
                .body(String.class);

        assertThat(objectMapper.readTree(response)).isEqualTo(objectMapper.readTree("""
                [
                  {
                    "repositoryName": "hello-world",
                    "ownerLogin": "octocat",
                    "branches": [
                      {
                        "name": "main",
                        "lastCommitSha": "1111111111111111111111111111111111111111"
                      },
                      {
                        "name": "develop",
                        "lastCommitSha": "2222222222222222222222222222222222222222"
                      }
                    ]
                  },
                  {
                    "repositoryName": "empty-repo",
                    "ownerLogin": "octocat",
                    "branches": []
                  }
                ]
                """));

        verify(0, getRequestedFor(urlEqualTo("/repos/octocat/forked-repo/branches")));
    }

    @Test
    void returns404ForMissingGithubUser() throws Exception {
        stubFor(get(urlEqualTo("/users/missing/repos"))
                .willReturn(notFound().withBody("""
                        {
                          "message": "Not Found"
                        }
                        """)));

        RestClientResponseException exception = assertThrows(RestClientResponseException.class, () -> restClient.get()
                .uri("/api/users/missing/repositories")
                .retrieve()
                .body(String.class));

        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(objectMapper.readTree(exception.getResponseBodyAsString())).isEqualTo(objectMapper.readTree("""
                {
                  "status": 404,
                  "message": "GitHub user not found"
                }
                """));
    }
}
