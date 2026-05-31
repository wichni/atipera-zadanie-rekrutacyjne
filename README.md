# GitHub Repositories Proxy

Recruitment task implementation for listing non-fork GitHub repositories with branch data.

## Requirements

- Java 25
- Gradle wrapper included in the repository

## Running the application

```bash
./gradlew bootRun
```

The application uses GitHub REST API as a backing API:

```properties
github.api.base-url=https://api.github.com
```

## Endpoint

```http
GET /api/users/{username}/repositories
```

Returns public repositories for the given GitHub user, excluding forks. For every repository, the response contains repository name, owner login, and branches with their last commit SHA.

Example:

```json
[
  {
    "repositoryName": "example-repository",
    "ownerLogin": "octocat",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "1111111111111111111111111111111111111111"
      }
    ]
  }
]
```

For a GitHub user that does not exist, the application returns:

```json
{
  "status": 404,
  "message": "GitHub user not found"
}
```

## Tests

```bash
./gradlew test
```

Tests are integration tests and use WireMock to emulate GitHub API responses.
