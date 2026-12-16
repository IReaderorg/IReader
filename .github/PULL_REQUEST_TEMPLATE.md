## Summary

<!-- Describe what this PR changes and why. Link any related issues (e.g. Fixes #123). -->

## Type of Change

- [ ] Bug fix
- [ ] New feature
- [ ] Refactor / modularization
- [ ] Build / CI / documentation

## Checklist

- [ ] Architecture check passes (`./gradlew checkArchitecture`)
- [ ] Static analysis passes (`./gradlew -PSKIP_DETEKT=false detekt`)
- [ ] Unit tests added/updated and passing (`./gradlew :domain:desktopTest :data:desktopTest :presentation:desktopTest`)
- [ ] No secrets, tokens, or webhooks committed
- [ ] No new `io.ktor` dependencies in `:domain` or `:feature:*` modules
- [ ] Screenshots / screen recordings attached for UI changes (if applicable)
