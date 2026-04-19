# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Initial project setup with Go backend and Android frontend
- Feature modules: inventory, category, scan, forecast, settings, shopping, additem, navigation
- SQLite database with items, categories, inventory, consumption records
- Camera scanning using ML Kit barcode scanning
- Forecast algorithm for consumption prediction
- Widget for quick inventory view
- Expiry notification worker
- Backup and restore functionality
- Product knowledge base integration

### Engineering Improvements
- Android dependency version catalog (`gradle/libs.versions.toml`)
- ktlint configuration with baseline
- CI workflows for Android and backend
- Conventional commits specification

### Changed
- Migrated all Android dependencies to version catalog references
- Updated Go CI version to 1.26
- Applied ktlint baseline for existing code style violations

### Fixed
- Fixed mockito dependency blocks in core/data module

## [1.0.0] - 2025-04-18

### Added
- First stable release