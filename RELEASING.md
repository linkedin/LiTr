# Releasing

1. Change the version in `gradle.properties` to a non-SNAPSHOT version.
2. Update the `CHANGELOG.md` for the impending release.
3. Update the `README.md` with the new version.
4. `git commit -am "Prepare for release X.Y.Z."` (where X.Y.Z is the new version)
5. `git tag -a X.Y.Z -m "Version X.Y.Z"` (where X.Y.Z is the new version)
6. Update the `gradle.properties` to the next SNAPSHOT version.
7. `git commit -am "Prepare next development version."`
8. `git push && git push --tags`
9. Create a new release in the releases tab on GitHub
10. Wait for the [publish-maven-central.yml](.github/workflows/publish-maven-central.yml) action to complete.
11. Go to [Deployments](https://central.sonatype.com/publishing/deployments) on the Central Portal,
    wait for the deployment to show `VALIDATED`, then click "Publish". It can take up to 30 minutes
    before the artifacts become available for download.

## How it works

Publishing uses the [Gradle Maven Publish Plugin](https://vanniktech.github.io/gradle-maven-publish-plugin/)
(configured in [gradle/publishing.gradle](gradle/publishing.gradle)), which uploads to the
[Sonatype Central Portal](https://central.sonatype.com/).

The [deploy-snapshot.yml](.github/workflows/deploy-snapshot.yml) workflow runs on every
push to the main branch as long as the commit message does not contain `Prepare for release`. This
workflow calls `./gradlew publishToMavenCentral` to publish the `-SNAPSHOT` version to the
[Central Portal snapshot repository](https://central.sonatype.com/repository/maven-snapshots/).

For actual releases, there is a separate [publish-maven-central.yml](.github/workflows/publish-maven-central.yml)
workflow which runs after a new release is created in the GitHub UI. This calls
`./gradlew publishToMavenCentral` on the tagged release commit, which uploads a deployment to the
Central Portal. The deployment then has to be published manually from
[Deployments](https://central.sonatype.com/publishing/deployments) once it is validated; validation
errors are shown there as well.

Changing the workflow task to `publishAndReleaseToMavenCentral` enables automatic release: the
workflow then waits for validation and publishes the deployment to Maven Central without the manual step.

### Secrets

Artifacts (group `com.linkedin.android.litr`) are published under the `com.linkedin.android`
namespace on the Central Portal, so the user token must belong to an account with access to that
namespace.

The workflows expect the following repository secrets:

* `SONATYPE_USER` / `SONATYPE_PASSWORD`: a Central Portal
  [user token](https://central.sonatype.org/publish/generate-portal-token/) (username and password of the
  token, not the account login).
* `LITR_GPG_PRIVATE_KEY`: the ASCII-armoured private signing key, obtained with
  `gpg --export-secret-keys --armor KEY_ID`.
* `LITR_GPG_PRIVATE_KEY_PASSWORD`: the password of the signing key.

To publish from a local machine, set the corresponding Gradle properties `mavenCentralUsername`,
`mavenCentralPassword`, `signingInMemoryKey` and `signingInMemoryKeyPassword` (e.g. in
`~/.gradle/gradle.properties`). Artifacts are only signed when `signingInMemoryKey` is set, so
`./gradlew publishToMavenLocal` works without any credentials.
