package pl.atipera.githubproxy;

record BranchResponse(String name, String lastCommitSha) {

    static BranchResponse from(BranchInfo branch) {
        return new BranchResponse(branch.name(), branch.lastCommitSha());
    }
}
