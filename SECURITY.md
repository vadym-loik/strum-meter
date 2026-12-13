# Security policy

## Supported versions

Only the latest release of Strum Meter gets security fixes.

## Report a vulnerability

Do not open a public issue for a security problem.

Report it privately on GitHub: [Security → Report a vulnerability](https://github.com/vadym-loik/strum-meter/security/advisories/new).

Please include:

- What the problem is, and what an attacker can do with it.
- The steps to reproduce it.
- The app version and the Android version.

You get an answer as soon as possible. When the fix is ready, the advisory becomes public, with credit to you if you want it.

## Scope

Strum Meter has no internet permission and no user accounts. All data (settings and charge history) stays on the phone.

## Automatic checks

Each push to `main` runs these checks on GitHub:

- **CodeQL** (`security-extended` queries) for the Kotlin code. It also runs each week.
- **Android lint**, with its security checks. The results go to the Security tab.
- **Dependabot** alerts and security updates for the libraries, with the full Gradle dependency graph.
- **Gradle wrapper validation**, so a changed `gradle-wrapper.jar` stops the build.
- **Secret scanning** with push protection.
