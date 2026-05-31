package pl.atipera.githubproxy;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
class GithubRepositoriesService {

    private final GithubClient githubClient;

    GithubRepositoriesService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    List<RepositoryInfo> getNonForkRepositories(String username) {
        return githubClient.getRepositories(username).stream()
                .filter(repository -> !repository.fork())
                .map(this::toRepositoryInfo)
                .toList();
    }

    private RepositoryInfo toRepositoryInfo(GithubRepositoryDto repository) {
        String ownerLogin = repository.owner().login();
        List<BranchInfo> branches = githubClient.getBranches(ownerLogin, repository.name()).stream()
                .map(branch -> new BranchInfo(branch.name(), branch.commit().sha()))
                .toList();

        return new RepositoryInfo(repository.name(), ownerLogin, branches);
    }
}
