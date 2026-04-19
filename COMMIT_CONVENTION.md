# Commit Convention

This project follows the [Conventional Commits](https://www.conventionalcommits.org/) specification.

## Commit Message Format

```
<type>[optional scope]: <description>

[optional body]

[optional footer(s)]
```

## Types

- `feat`: A new feature
- `fix`: A bug fix
- `docs`: Documentation only changes
- `style`: Changes that do not affect the meaning of the code (white‑space, formatting, missing semicolons, etc.)
- `refactor`: A code change that neither fixes a bug nor adds a feature
- `perf`: A code change that improves performance
- `test`: Adding missing tests or correcting existing tests
- `build`: Changes that affect the build system or external dependencies (example: gradle, npm)
- `ci`: Changes to our CI configuration files and scripts (example: GitHub Actions)
- `chore`: Other changes that don't modify src or test files
- `revert`: Reverts a previous commit

## Examples

```
feat: add inventory item scanning via camera
feat(scan): implement barcode recognition using ML Kit
fix: resolve crash when deleting empty category
refactor(ui): extract item card into reusable component
docs: update README with setup instructions
```

## Scopes

Optional scopes can be used to indicate the module or area affected:
- `app`
- `data`
- `ui`
- `scan`
- `category`
- `inventory`
- `forecast`
- `settings`
- `backend`

## Breaking Changes

A breaking change is indicated by adding `!` after the type/scope, or by including `BREAKING CHANGE:` in the footer.

```
feat!: remove deprecated API endpoints
feat(api)!: change response format

fix: patch security vulnerability
BREAKING CHANGE: authentication tokens now expire after 24h
```

## Benefits

- Automatic CHANGELOG generation
- Easy identification of commit purposes
- Better collaboration through clear communication
- Enables semantic versioning automation