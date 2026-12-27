## Summary

<!-- Briefly describe what this pull request changes and why. -->

## Type of Change

- [ ] Bug fix
- [ ] New UI test / Page Object
- [ ] New API test / model
- [ ] Unit test
- [ ] Framework / core refactor
- [ ] Documentation / CI

## How Was This Tested?

<!-- List the commands and runtime overrides you ran locally (e.g., browser, tags, profile). -->

- [ ] `mvn -B clean test -Punit`
- [ ] `mvn -B test -Papi`
- [ ] `mvn -B test -Pui -Dbrowser=chrome -Dheadless=true`

## Checklist

- [ ] Follows the package layout under `com.org.taf` and coding conventions in `CONTRIBUTING.md`.
- [ ] Uses explicit waits via `BasePage` / `WaitUtils` (no `Thread.sleep`, no `PageFactory`/`@CacheLookup`).
- [ ] Shares scenario state via PicoContainer `TestContext` (no static mutable state).
- [ ] Uses SLF4J logging instead of `System.out.println`.
- [ ] No browser driver binaries, secrets, local config files, or generated reports committed.
- [ ] Documentation updated if configuration, profiles, or workflows changed.
