# Contributing

Thanks for helping out! Bug reports, docs fixes, tests and features are all welcome.

## Getting started

1. Fork the repo and clone your fork.
2. Build and run the tests (Docker must be running for the Redis tests):
   ```powershell
   .\mvnw.cmd clean install
   ```
   On macOS/Linux use `./mvnw clean install`. Without Docker the Redis tests are skipped and everything else still runs.
3. Try the demo: `docker compose up --build`, then `curl -i "http://localhost:8080/hello?userId=test"`.

## Project layout

- `ratelimit-spring-boot-autoconfigure`: all the library code (annotation, aspect, limiters, auto-configuration)
- `ratelimit-spring-boot-starter`: dependency-only module users add to their app
- `examples/demo-app`: sample app
- `bench`: k6 load test

## Making a change

1. Open an issue first for anything non-trivial, so we can agree on the approach.
2. Create a branch: `git checkout -b feat/my-change`.
3. Add or update tests. New behavior needs a test.
4. Make sure `.\mvnw.cmd clean verify` passes.
5. Open a pull request. CI must be green.

## Commit messages

Use [Conventional Commits](https://www.conventionalcommits.org): `feat:`, `fix:`, `docs:`, `test:`, `chore:`.

## Good first issues

Look for the `good first issue` label. If you want to take one, comment on it first so nobody duplicates work.

## Reporting bugs

Include your Spring Boot and Java versions, your `ratelimit.*` configuration, and the smallest code that reproduces the problem.