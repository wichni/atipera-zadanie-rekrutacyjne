package pl.atipera.githubproxy;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Component
class GithubClient {

    private static final String USER_REPOSITORIES_PATH = "/users/{username}/repos";
    private static final String REPOSITORY_BRANCHES_PATH = "/repos/{ownerLogin}/{repositoryName}/branches";

    private final RestClient restClient;

    GithubClient(RestClient.Builder restClientBuilder, @Value("${github.api.base-url}") String githubApiBaseUrl) {
        this.restClient = restClientBuilder
                .baseUrl(githubApiBaseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .build();
    }

    List<GithubRepositoryDto> getRepositories(String username) {
        try {
            GithubRepositoryDto[] repositories = restClient.get()
                    .uri(USER_REPOSITORIES_PATH, username)
                    .retrieve()
                    .body(GithubRepositoryDto[].class);

            return toList(repositories);
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new GithubUserNotFoundException();
            }
            throw exception;
        }
    }

    List<GithubBranchDto> getBranches(String ownerLogin, String repositoryName) {
        GithubBranchDto[] branches = restClient.get()
                .uri(REPOSITORY_BRANCHES_PATH, ownerLogin, repositoryName)
                .retrieve()
                .body(GithubBranchDto[].class);

        return toList(branches);
    }

    private static <T> List<T> toList(T[] items) {
        return items == null ? List.of() : Arrays.asList(items);
    }
}
