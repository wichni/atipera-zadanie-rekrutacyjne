package pl.atipera.githubproxy;

import java.util.List;

record RepositoryInfo(String name, String ownerLogin, List<BranchInfo> branches) {
}
