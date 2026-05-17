# webapp

This repository contains a cloud-native, API-only backend web application built using Java, Spring Boot, Gradle, MySQL, and Flyway.
The application follows RESTful design principles and includes integration tests and continuous integration using GitHub Actions.

## Tools Used:
1) Java 17
2) Gradle
3) MySQL Database
4) Database migrations are managed using Flyway
5) Dtabase Schema validation is managed by Hibernate

## Build Instruction:
./gradlew build

## Run Application:
./gradlew bootRun

## Testing:
The project includes integration tests written using REST Assured.
To run all tests:
./gradlew test

## Continuous Integration (GitHub Actions):
This repository uses GitHub Actions to automatically run the build and tests on every pull request to the main branch.

The CI pipeline:
1) Checks out the code
2) Sets up Java 17
3) Builds the application
4) Executes all tests

Pull requests cannot be merged unless CI passes.

## Branch Protection Rules:
The main branch is protected with the following Classic ruleset:

1) Pull request required before merging 
2) Status checks must pass
3) Branch must be up to date
4) Administrators included
5) Force pushes disabled
6) Branch deletions disabled

## Workflows:
This repository uses GitHub Actions to automate the validate, build, test, and deployment pipeline. The workflow builds custom machine images for both AWS (AMI) and Google Cloud Platform (GCP) using Packer.

## Updates:
Now using RDS instance instead of local MY-SQL database and s3-bucket

## SSL Certificate Setup

### DEV Environment
SSL certificate is automatically provisioned and validated by AWS Certificate Manager via Terraform. No manual steps required.

### DEMO Environment

The DEMO environment uses an SSL certificate purchased from Namecheap and imported into AWS Certificate Manager.

#### Prerequisites
- SSL certificate files from Namecheap:
    - `demo_cloudnativeappshriya_me.crt` — the issued certificate
    - `private.key` — the private key generated with the CSR
    - `demo_cloudnativeappshriya_me.ca_bundle` — the certificate chain

#### Import Command

Run the following command to import the certificate into ACM in the DEMO AWS account:

```bash
aws acm import-certificate \
  --certificate fileb://demo_cloudnativeappshriya_me.crt \
  --private-key fileb://private.key \
  --certificate-chain fileb://demo_cloudnativeappshriya_me.ca_bundle \
  --region us-east-1 \
  --profile demo
```

The command returns a certificate ARN. Add this ARN to `demo.tfvars`:

```hcl
ssl_certificate_arn = "arn:aws:acm:us-east-1:ACCOUNT_ID:certificate/CERT_ID"
```

Then run Terraform to apply:

```bash
terraform apply -var-file="demo.tfvars"
```