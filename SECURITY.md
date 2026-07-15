# Security Policy

## Supported Versions

Only the latest released version of BAV Train Audit receives security fixes.

| Version | Supported |
|---|---|
| Latest stable | Yes |
| Older versions | No |

---

## Reporting a Vulnerability

**Please do not open a public GitHub/GitLab issue for security vulnerabilities.**

Report security issues by email to:

**security@collanasolutions.ch**

Include in your report:
- A description of the vulnerability and its potential impact
- Steps to reproduce or a proof-of-concept
- Affected version(s)
- Any suggested mitigation if known

You will receive an acknowledgement within **5 business days**. We aim to assess the severity and provide a resolution timeline within **15 business days** of the initial report.

We will credit reporters in the release notes unless you request otherwise.

---

## Scope

### In scope

- The Android application code in this repository
- Data handling, storage, and export logic (Room database, CSV, PDF generation)
- Authentication or access-control logic within the app

### Out of scope

- The BAV / Federal Office of Transport (FOT) backend infrastructure
- Firebase infrastructure (managed by Google)
- Azure DevOps CI/CD pipeline (managed separately)
- Third-party libraries (report those to the respective upstream projects)

---

## Security Design Notes

- The app operates **fully offline** — no network requests are made during inspection workflows
- All data is stored locally in a Room SQLite database on the device
- No credentials or personal access tokens should ever be committed to this repository (see `.gitignore`)
- Release signing keys are managed exclusively via Azure DevOps Secure Files and are never stored in the repository

---

## Contact

Collana Solutions AG
security@collanasolutions.ch
