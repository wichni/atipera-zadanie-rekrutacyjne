package pl.atipera.githubproxy;

class GithubUserNotFoundException extends RuntimeException {

    GithubUserNotFoundException() {
        super("GitHub user not found");
    }
}
