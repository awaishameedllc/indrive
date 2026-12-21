# Ride Agent

Android Kotlin accessibility service for inDrive. Automatic acceptance is off by default. inDrive may warn or block accounts using automation. Validate the visible ride card identifiers and labels on a test device before enabling it.

## Build

Open Actions → Build Android APK. Download RideAgent-debug-APK from the successful run's Artifacts section. The workflow runs unit tests and builds a debug APK.

## Setup

Install the APK, open Ride Agent, configure cities, and enable its service in Android Accessibility settings. Review the warning before enabling automatic acceptance. Battery settings may need adjustment on some phones.

The package name and UI identifiers in RideService.kt and service_config.xml are assumptions. The service requires labeled pickup and destination fields and a clickable Accept or Offer. It rejects unknown or ambiguous cities. An Offer action may open a further screen. Verify the card structure on the installed app. Fare is read when available and is not used for filtering.
