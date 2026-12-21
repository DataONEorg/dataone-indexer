# dataone-indexer Release Notes

> [!NOTE]
> The Helm chart now assumes you have the [RabbitMQ Cluster Operator](https://www.rabbitmq.com/kubernetes/operator/operator-overview) pre-installed on your Kubernetes cluster. Alternatively, it can be configured to use your existing RabbitMQ instance - see [the README file](./README.md#deploying-the-application-via-helm) for details.

## dataone-indexer version 3.6.0 & helm chart version 2.5.0

### Release date: 2026-12-21

### dataone indexer version 3.6.0

This release improves indexing of schema.org JSON-LD metadata.

#### Enhancements (schema.org JSON-LD):
- Spatial coverage: `GeoCoordinates` points and `GeoShape` `line` and `polygon` values are now indexed, in addition to `box`. Each geometry gets its own geohashes, and invalid geometries are logged and skipped. Longitudes greater than 180 are now converted correctly ([Issue #100](https://github.com/DataONEorg/dataone-indexer/issues/100))
- Language-tagged values (e.g. from a `"@language": "en"` context, as used by PANGAEA) are now indexed as plain strings, without a trailing `@en` language tag ([Issue #379](https://github.com/DataONEorg/dataone-indexer/issues/379))
- `datePublished` no longer returns multiple values when a dataset contains child Datasets referenced via `hasPart` or `workExample` ([Issue #332](https://github.com/DataONEorg/dataone-indexer/issues/332))

#### Dependency updates:
- Updated Docker base image to `eclipse-temurin:25-jre-resolute`, to pick up the latest Java 25 security fixes

### helm chart version 2.5.0

In addition to deploying the above changes for indexer version 3.6.0, this chart release adds an optional RabbitMQ queue monitor for checkmk.
(Note that there was no official release for chart 2.4.* - numbering has skipped to 2.5.0 to avoid confusion)

#### New Feature: RabbitMQ queue monitor (checkmk):

An optional CronJob periodically queries the RabbitMQ management API from inside the cluster, and writes queue sizes as a checkmk "local check" spool file. checkmk can then alert on queue backlogs, queues with waiting messages but no consumers, and an unreachable management API. Nothing is exposed outside the cluster.

Disabled by default; enable with `queueMonitor.enabled: true`. By default, the file is written to `/var/metacat/checkmk` on the volume shared with metacat. See the `queueMonitor` section of `values.yaml` for configuration details.


## dataone-indexer version 3.5.0 & helm chart version 2.3.0

### Release date: 2026-10-15

### dataone indexer version 3.5.0

#### New Feature: Use embedded system metadata from RabbitMQ messages
When incoming RabbitMQ messages contain embedded system metadata, DataONE-indexer now uses it directly instead of retrieving it from Hashstore or through API calls. This improves performance and supports compatibility with Coordination Nodes (CNs).

### helm chart version 2.3.0

This chart release deploys the above changes for indexer version 3.5.0. There are no other changes to the chart.


## dataone-indexer version 3.4.1 & helm chart version 2.2.1

### Release date: 2026-09-09

### dataone indexer version 3.4.1

This is a patch release to upgrade dependencies

#### Dependency updates:
- Updated `d1_libclient_java` to 2.4.1
- Updated RabbitMQ amqp-client to 5.34.0
- Updated `log4j-api` to 2.26.1

### helm chart version 2.2.1

This chart is a patch release to deploy the above changes for indexer version 3.4.1. There are no other changes to the chart.

## dataone-indexer version 3.4.0 & helm chart version 2.2.0

### Release date: 2026-07-08

### dataone indexer version 3.4.0

This release upgrades the codebase to compile and run under Java 25 (upgraded from Java 17).

#### Dependency updates:

- Updated d1_libclient_java to 2.4.0
- Updated d1_common_java to 2.5.0
- Updated Log4j to 2.26.0
- Updated Docker base image to `eclipse-temurin:25.0.3_9-jre-resolute`

### helm chart version 2.2.0

In addition to deploying the above changes for indexer version 3.4.0, this chart release includes a configuration improvement for the RabbitMQ operator: if `.Values.rabbitmq.persistence.storageClassName` is not set explicitly, the chart now defaults to `.Values.global.storageClass`.

## dataone-indexer version 3.3.0 & helm chart version 2.1.0

### Release date: 2026-04-23

### dataone-indexer version 3.3.0

This release includes improvements to indexing speed and robustness under load, Solr interaction improvements (including use of the realtime GET API), and schema updates to support case-insensitive identifier lookups.

#### RabbitMQ/Worker-Concurrency Robustness:

IndexWorker now rejects additional jobs from RabbitMQ when all threads are busy, instead of loading them into memory. This eliminates the risk of losing jobs when pods restart, and allows RabbitMQ to redeliver the message elsewhere, thus increasing throughput.

#### Solr retrieval correctness & performance:

HTTPService.getSolrDocumentById(...) was reworked to use Solr’s realtime GET endpoint (/get), instead of query-based retrieval. This improves performance and also ensures that the most up-to-date version of the document is retrieved, even if it has not yet been indexed. 

#### Schema/Search Behavior:

Added support for finding records by ID and series ID even when uppercase and lowercase letters do not exactly match.
Internally, this uses a new case-insensitive field type and the new fields `id_lc` and `seriesId_lc`, which are automatically populated from `id` and `seriesId`.

#### Dependency updates:

- Bumped Solr dependency version (property) to 9.10.1
- Bumped Log4j dependency version (property) to 2.25.3

### helm chart version 2.1.0

In addition to deploying the above changes for indexer version 3.3.0, this chart release includes configuration refinements for Solr, and additional guardrails and scheduling controls for the RabbitMQ Cluster Operator deployment.

> [!NOTE]
> In order to benefit from the new solr schema changes (see above), please ensure your solr pod(s) restart when doing a helm upgrade. This should be triggered manually, if they don't restart automatically. Either delete each node and wait for it to restart, or use `kubectl rollout restart statefulset [solr-statefulset-name]` to restart the whole statefulset at once.

#### Solr configuration flexibility:

In order to facilitate Coordinating Node functionality, `config-solr.sh` now copies `schema.xml` and `solrconfig.xml` from configurable paths defined by new values: `solr.config.schemaPath` and `solr.config.solrconfigPath`, instead of assuming fixed paths.

### RabbitMQ scheduling / deployment hardening:

Added optional pod anti-affinity support to spread RabbitMQ replicas across nodes, via new values: `rabbitmq.autoPodAntiAffinity` and `rabbitmq.affinity`
If `rabbitmq.affinity` is set, it overrides the auto-generated anti-affinity behavior


## helm chart version 2.0.1

### Release date: 2026-02-09

This is a patch release to fix a bug with the new RabbitMQ Cluster Operator-based deployment introduced in version 2.0.0, and to refine some performance settings for RabbitMQ and Solr.
- Bug fix: Setting `rabbitmq.enabled: false` in the Helm values.yaml did not disable the installation of the RabbitMQ operator as expected ([Issue #308](https://github.com/DataONEorg/dataone-indexer/issues/308))

- Indexing Performance: Configuration Changes for Index Worker and Solr ([Issue #319](https://github.com/DataONEorg/dataone-indexer/issues/319)):
  - Indexer is now configured to perform automatic Solr commits instead of forcing a hard commit after every Solr update
    - Auto-commit time periods can be overridden using `solr.extraEnvVars` to set `SOLR_OPTS`
      to `"-Dsolr.autoCommit.maxTime=<hardPeriod> -Dsolr.autoSoftCommit.maxTime=<softPeriod>"`. Default values are 1 second for auto soft commits, and 120 seconds for auto hard commits.
    - Forced commits per update can be controlled using `commitPerUpdate.hardCommit` and `commitPerUpdate.softCommit`. Both default to `false`.
    - See https://solr.apache.org/guide/solr/latest/configuration-guide/commits-transaction-logs.html for details
  - `solr.javaMem` changed from `"-Xms512m -Xmx2g"` to `"-XX:MaxRAMPercentage=50"`

- RabbitMQ Changes ([Issue #311](https://github.com/DataONEorg/dataone-indexer/issues/311))
  - Added `rabbitmq.autoPodAntiAffinity` to spread RabbitMQ pods across nodes - recommended for production installations with multiple replicas, to increase availability.
    - Anti-affinity can be "required" or "preferred", and weight is configurable
    - Can be overridden disabled, or overridden using new `rabbitmq.affinity` section
  - `rabbitmq.additionalConfig`: removed `additionalConfig: disk_free_limit.relative: "1.0"` and replaced with `disk_free_limit.absolute: 1500MB`
    - See: https://www.rabbitmq.com/docs/production-checklist#resource-limits-disk-space


## dataone-indexer version 3.2.0 & helm chart version 2.0.0

### Release date: 2025-12-02

### dataone-indexer version 3.2.0

- Performance Improvement: New Approach to index resource map objects (see [Issue #101](https://github.com/DataONEorg/dataone-indexer/issues/101))
- Handle `pids`/`sids` in `isPartOf`/`hasPart`, within resource maps (see [Issue #291](https://github.com/DataONEorg/dataone-indexer/issues/291))
- Remove `hasPart` from the json-ld subprocessor (see [Issue #297](https://github.com/DataONEorg/dataone-indexer/issues/297))
- Dependency updates:
  - bump `commons-beanutils` to 1.11.0
  - bump `Apache commons-lang3` to 3.18.0
  - Update Docker base image from `eclipse-temurin:17.0.15_6-jre-noble` to `eclipse-temurin:17.0.17_10-jre-noble`
- Testing bugs resolved:
  - LegacyStoreObjManagerTest no longer requires the existence of `/var/metacat/data` & `/var/metacat/documents`
  - Spring no longer tries and fails to create `httpService` bean when running `IndexWorkerTest`

### helm chart version 2.0.0

> [!NOTE]
> This chart now assumes you have the [RabbitMQ Cluster Operator](https://www.rabbitmq.com/kubernetes/operator/operator-overview) pre-installed on your Kubernetes cluster. Alternatively, it can be configured to use your existing RabbitMQ instance - see [the README file](./README.md#deploying-the-application-via-helm) for details.

> [!CAUTION]
> **ENSURE THAT THE RABBITMQ QUEUE IS EMPTY**, before upgrading, because the new chart version will store the queue on a newly-created PV/PVC, and any jobs already in the old queue will be lost!

- RabbitMQ has been upgraded from version `3.1.7` to version `4.1.3`, and is deployed using the RabbitMQ Cluster Operator (instead of the Bitnami RabbitMQ Helm subchart).
- `livenessProbe` and `readinessProbe` parameters are now fully configurable in values.yaml


## helm chart version 1.3.3

### Release date: 2025-07-29

> [!CAUTION]
> We strongly recommend that you upgrade to this version of the helm chart before August 28th, 2025,
> since previous versions will stop working after Bitnami introduces restrictions to container image
> availability!

This is a patch release to account for upcoming changes to Bitnami container image availability; see
Bitnami's announcements:

- [Upcoming changes to the Bitnami catalog (effective August 28th, 2025)](https://github.com/bitnami/containers/issues/83267)
- [Clarification on bitnami/charts after August 28th](https://github.com/bitnami/charts/issues/35256)

This latest chart pulls the Bitnami RabbitMQ, Solr, and Zookeeper image versions used by
dataone-indexer from the `bitnamilegacy` repository, which will remain functional after the August
cutoff

## helm chart version 1.3.3

### Release date: 2025-07-29

> [!CAUTION]
> We strongly recommend that you upgrade to this version of the helm chart before August 28th, 2025,
> since previous versions will stop working after Bitnami introduces restrictions to container image
> availability!

This is a patch release to account for upcoming changes to Bitnami container image availability; see
Bitnami's announcements:

- [Upcoming changes to the Bitnami catalog (effective August 28th, 2025)](https://github.com/bitnami/containers/issues/83267)
- [Clarification on bitnami/charts after August 28th](https://github.com/bitnami/charts/issues/35256)

This latest chart pulls the Bitnami RabbitMQ, Solr, and Zookeeper image versions used by
dataone-indexer from the `bitnamilegacy` repository, which will remain functional after the August
cutoff

## dataone-indexer version 3.1.5 & helm chart version 1.3.2

### Release date: 2025-06-26

### dataone-indexer version 3.1.5

This is a patch release with the following minor fixes and upgrades

- Dataone-indexer can handle legacy Metacat object repository ([Issue #222](https://github.com/DataONEorg/dataone-indexer/issues/222))
- Remove some extra log statements (for version conflict retries) that are confusing to users ([Issue #243](https://github.com/DataONEorg/dataone-indexer/issues/243))
- Indexer performance improvement: Decrease the re-try waiting time for a version conflict error ([Issue #245](https://github.com/DataONEorg/dataone-indexer/issues/245))
- Remove unnecessary dependency on PostrgeSQL jar ([Issue #247](https://github.com/DataONEorg/dataone-indexer/issues/247))

### helm chart version 1.3.2
- Bump indexer App version to 3.1.5


## dataone-indexer version 3.1.4 & helm chart version 1.3.1

### Release date: 2025-05-20

### dataone-indexer version 3.1.4

This is a patch release with the following minor fixes and upgrades:

* Use `org.apache.commons.logging` throughout; removed direct references to
 `org.apache.log4j.Logger` ([Issue #178](https://github.com/DataONEorg/dataone-indexer/issues/178))
* Remove the spring-web component from the dependency library. ([Issue #216](https://github.com/DataONEorg/dataone-indexer/issues/216))
* Disable `livenessProbe` check for non-k8s deployments. ([Issue
  #225](https://github.com/DataONEorg/dataone-indexer/issues/225))
* Bump `log4j-layout-template-json` version to 2.24.3

### helm chart version 1.3.1

* Add a "warm up" postStart hook for Lustre/HPC Filesystems (disabled by default - see
  `idxworker.enableMountWarmupHook` in values.yaml. Addresses visibility issues with Lustre and
  similar HPC filesystems.) ([Issue #227](https://github.com/DataONEorg/dataone-indexer/issues/227))
* Remove `subPath` for log4j properties configmap to allow dynamic reloading ([Issue
  #210](https://github.com/DataONEorg/dataone-indexer/issues/210#issuecomment-2859717382))
* Allow configuration of Java Heap Memory for index workers, via values.yaml (`idxworker.javaMem`)
  ([Issue #231](https://github.com/DataONEorg/dataone-indexer/issues/231))
* Added `extraVolumes` and `extraVolumeMounts` to values.yaml, allowing users to specify additional
  volumes and mounts in their deployments ([Issue
  #223](https://github.com/DataONEorg/dataone-indexer/issues/223))
* Full Support for granular configuration of security context in Containers and InitContainers
  ([Issue #224](https://github.com/DataONEorg/dataone-indexer/issues/224))
  * Add `podSecurityContext.runAsUser: 59997` (applies to dependencies initContainer and indexer
      container)
  * Add `runAsNonRoot: true` to dependencies initContainer (was previously applied only to indexer
    container)
* Introduced `idxworker.tripleDbStorageDefinition` in values.yaml to allow custom storage
  configurations for the tripleDB volume. Supports alternative storage types such as hostPath and
  emptyDir ([Issue #228](https://github.com/DataONEorg/dataone-indexer/issues/228)).
* Bump indexer App version to 3.1.4

> [!CAUTION]
> **If upgrading from 1.2.0, note the section entitled:
> `Caution - ENSURE THAT THE RABBITMQ QUEUE IS EMPTY,` [in the release notes for helm chart v1.3.0
> below!](#helm-chart-version-130)**,

## dataone-indexer version 3.1.3 & helm chart version 1.3.0

### Release date: 2025-05-01

### dataone-indexer version 3.1.3
* This is a patch release to update logging dependencies and fix a connectivity issue:
* [Restore disconnected RabbitMQ connections](https://github.com/DataONEorg/dataone-indexer/issues/176) -
  The fix in [version 3.1.2](#dataone-indexer-version-312--helm-chart-version-120) failed to fully
  resolve RabbitMQ disconnects under some circumstances, leading to the indexer failing to dequeue
  new jobs. We believe version 3.1.3 corrects the problem.
* Bump the log4j version from 2.17.1 to 2.24.3
* Bump slf4j-api from 1.6.1 to 2.0.17
* Bump slf4j-reload4j from 1.7.36 to 2.0.17

### helm chart version 1.3.0

* Update Bitnami RabbitMQ subchart to version 14.7.0 (RabbitMQ app version 3.13.7)
* [Issue 208: Introduce nameOverride and
  fullnameOverride for rabbitmq](https://github.com/DataONEorg/dataone-indexer/pull/208). These
  changes also enabled removal of the lifecycle postStart hook introduced in
  [chart 1.2.0](#dataone-indexer-version-312--helm-chart-version-120), and resolved the issue:
  * [Reduce RabbitMQ Startup Time](https://github.com/DataONEorg/dataone-indexer/issues/202)

> [!CAUTION]
> **ENSURE THAT THE RABBITMQ QUEUE IS EMPTY**, before upgrading or installing a new chart version
> for the first time, because each new chart version will store the queue on a newly-created PV/PVC!
>
> This applies only the initial installation or upgrade. After this, RabbitMQ will continue to use
> the same newly-created PV/PVC, and the queue will not be lost. The new PVC will be named:
> `data-[release-name]-rabbitmq-[rmq-version]-[idx]`, where `[rmq-version]` is the rabbitmq app
> version (not the chart version), with periods replaced by dashes, and `[idx]` is the statefulset
> ordinal index; e.g.: `data-metacatarctic-rabbitmq-3-13-7-0`
>
> When upgrade or installation is complete, you can then safely `kubectl delete` both the old PVC
> and the old PV (provided you're certain the queue was empty).

> [!NOTE]
> This behavior can be overridden by setting `.Values.rabbitmq.nameOverride` to the same name as the
> previous version, but this is **NOT recommended**, since the RabbitMQ installation then becomes an
> upgrade instead of a fresh install, and may require significant manual intervention; see:
> https://www.rabbitmq.com/docs/feature-flags#version-compatibility


* Reverted changes that previously [set k8s container resources requests & limits for index
  workers, and all subcharts](https://github.com/DataONEorg/dataone-indexer/issues/182), based on
 feedback and helm chart conventions.
  * Explicitly set `solr.javaMem: "-Xms512m -Xmx2g"` in `values.yaml`
* Bump indexer App version to 3.1.3
* [Ensure indexer subcharts use Bitnami Common > 2.9](https://github.com/DataONEorg/dataone-indexer/issues/206)


## dataone-indexer version 3.1.2 & helm chart version 1.2.0

* Release date: 2025-03-27
* **dataone-indexer version 3.1.2**
  * This is a patch release to update solr and fix some issues:
    * [Restore disconnected RabbitMQ connections](https://github.com/DataONEorg/dataone-indexer/issues/176)
      - resolves issue where RabbitMQ connections were not being restored after a disconnect,
        leading to the indexer failing to dequeue new jobs.
    * [Update solr library to v9.8.0](https://github.com/DataONEorg/dataone-indexer/issues/169)
    * [Increase solrVerConflictMaxTries](https://github.com/DataONEorg/dataone-indexer/issues/158)
      - increases the likelihood of recovery from version conflict issues
* **helm chart version 1.2.0**
  * Bump indexer App version to 3.1.2
  * Update base image to `eclipse-temurin:17.0.14_7-jre-noble`
    - uid `1000` already in use on this new image, so Dockerfile now creates and runs as uid/gid
      `59997` to match permissions on the shared metacat volume.
  * Update Bitnami Solr subchart to version 9.5.5 (Solr app version 9.8.1)
  * Update Bitnami RabbitMQ subchart to version 11.16.2 (RabbitMQ app version 3.11.18)
  * Add readiness probe that monitors RabbitMQ connection status
  * Add lifecycle postStart hook to enable all RabbitMQ feature flags, since this is now needed for
    future upgrades
    - see https://www.rabbitmq.com/blog/2022/07/20/required-feature-flags-in-rabbitmq-3.11
  * [Address deprecated rabbitmq health checks](https://github.com/DataONEorg/dataone-indexer/issues/163)
  * [Consolidate the 2 RMQ and Solr initContainers into
    one](https://github.com/DataONEorg/dataone-indexer/issues/183) for faster startup and less
    resource usage
  * [Set k8s container resources requests & limits for index workers, and all
    subcharts](https://github.com/DataONEorg/dataone-indexer/issues/182)
  * [Enable indexer-metacat-pv to Mount a Host Path](https://github.com/DataONEorg/dataone-indexer/issues/162)
  * Add `fsGroupChangePolicy: OnRootMismatch` to `podSecurityContext`


## dataone-indexer helm chart version 1.1.2

* Release date: 2025-02-24
  * Add [support for hostPath volume](https://github.com/DataONEorg/dataone-indexer/pull/164)
  * Increase `.Values.idxworker.solrVerConflictMaxTries` from 50 to 25000 to resolve solr
    version-conflict errors
  * (Application software version remains unchanged at 3.1.1)

## dataone-indexer version 3.1.1 & helm chart version 1.1.1

* Release date: 2024-12-17
* **dataone-indexer version 3.1.1**
  * This is a minor release to fix logging issues. Changes were made to the `slf4j` and `log4j`
    dependencies to ensure that log messages are written correctly
    (see [PR #155](https://github.com/DataONEorg/dataone-indexer/pull/155)).
* **helm chart version 1.1.1**
  * Bump Application version to 3.1.1
  * Change log4j properties configMap mount-point from `log4j.properties` to `log4j2.properties`

## dataone-indexer version 3.1.0 & helm chart version 1.1.0

* Release date: 2024-11-21
* **dataone-indexer version 3.1.0**
  * Integrate with the new Dataone hash-based storage library
    [`hashstore-java`](https://github.com/DataONEorg/hashstore-java).
    * Indexer no longer needs access to an aut token in order to index private datasets.
  * Update Docker base image to eclipse-temurin:17.0.12_7-jre-jammy
  * Upgrade log4j-core to 2.24.0 to fix "method can't be found" issue
  * Bump dependencies:
    * org.apache.commons:commons-lang3 from 3.4 to 3.17.0
    * org.slf4j:slf4j-api from 1.7.36 to 2.0.16
    * org.springframework.data:spring-data-commons from 1.6.5.RELEASE to 3.3.4
    * org.apache.maven.plugins:maven-compiler-plugin from 2.0.1 to 3.13.0
    * com.coderplus.maven.plugins:copy-rename-maven-plugin from 1.0 to 1.0.1
    * org.apache.logging.log4j:log4j-jcl from 2.17.1 to 2.24.0
    * org.apache.maven.plugins:maven-clean-plugin from 3.2.0 to 3.4.0
    * com.fasterxml.jackson.core:jackson-annotations from 2.13.3 to 2.18.0
* **helm chart version 1.1.0**
  * Bump Application version to 3.1.0
  * Add `storage` to values.yaml for new hashstore integration

## dataone-indexer version 3.0.2 & helm chart version 1.0.2

* Release date: 2024-07-29
* **dataone-indexer version 3.0.2**
  * Bug fix - RabbitMQ Channel timeouts (PR #119)
* **helm chart version 1.0.2**
  * Bump Application version to 3.0.2
  * Make .Values.rabbitmq.auth.existingPasswordSecret a required value

## dataone-indexer version 3.0.1 & helm chart version 1.0.1

* Release date: 2024-07-08
* **dataone-indexer version 3.0.1**
  * Bump rmq amqp client to 5.21.0
  * Add health check code
  * Exit app if unrecoverable exception occurs when started from `main()` method
* **helm chart version 1.0.1**
  * Change `.Values.idxworker.cn_url` to `.Values.global.d1ClientCnUrl`
  * Get `fullname` from metacat chart or provide in values.yaml
  * Add simple 'exec' liveness probe. Remove readiness probe

## dataone-indexer version 3.0.0 & helm chart version 1.0.0

* Release date: 2024-04-25
* **dataone-indexer version 3.0.0** -- first release of dataone-indexer
* **helm chart version 1.0.0** -- first release of helm chart
