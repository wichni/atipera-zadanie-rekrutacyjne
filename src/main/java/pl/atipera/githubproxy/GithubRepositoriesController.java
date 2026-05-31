package pl.atipera.githubproxy;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
class GithubRepositoriesController {

    private final GithubRepositoriesService githubRepositoriesService;

    GithubRepositoriesController(GithubRepositoriesService githubRepositoriesService) {
        this.githubRepositoriesService = githubRepositoriesService;
    }

    @GetMapping("/{username}/repositories")
    List<RepositoryResponse> getRepositories(@PathVariable String username) {
        return githubRepositoriesService.getNonForkRepositories(username).stream()
                .map(RepositoryResponse::from)
                .toList();
    }
}
