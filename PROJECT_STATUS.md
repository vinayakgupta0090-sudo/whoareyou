# Project status — upload-ready candidate v0.1.1

## Included
- Existing Compose MVP screens and quiz flow
- Five local demo quiz categories
- Firebase Authentication sign-in code path
- Firebase Google Services Gradle plugin applied only when app/google-services.json exists
- Java 17 / Android Gradle Plugin 8.7.3 build configuration
- GitHub Actions debug-APK build workflow
- Secret/build-output ignore rules

## Not yet production ready
- Build has not been executed in this environment
- Firebase/OAuth credentials must be supplied by the project owner
- XP, user profile and quiz history are not persisted
- Result scoring and quiz content are demo logic, not psychometric instruments
- No backend, premium billing, ads, remote content, privacy policy or release signing
- Real-device QA and accessibility review remain required

## Quality gate
Do not publish until the GitHub Actions build succeeds, the APK is installed and tested on target devices, sign-in is tested with the owner's Firebase project, and privacy/data-safety requirements are completed.
