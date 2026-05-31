package pl.atipera.githubproxy;

import java.util.List;

record RepositoryResponse(String repositoryName, String ownerLogin, List<BranchResponse> branches) {

    static RepositoryResponse from(RepositoryInfo repository) {
        return new RepositoryResponse(
                repository.name(),
                repository.ownerLogin(),
                repository.branches().stream()
                        .map(BranchResponse::from)
                        .toList());
    }
}
