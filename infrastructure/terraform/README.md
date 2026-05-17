# AWS Terraform Deployment

This directory provisions the AWS infrastructure used by the production deployment flow.

The production environment under `envs/prod` creates:

- a dedicated VPC in `eu-west-3`
- one public subnet and internet gateway
- a least-privilege security group
- one Ubuntu 24.04 EC2 instance with:
  - encrypted EBS root volume
  - IMDSv2 enforcement
  - EC2 detailed monitoring
  - an IAM instance profile for AWS Systems Manager Session Manager
  - Docker Engine, Docker Compose plugin, Doppler CLI, and Docker Swarm bootstrapped by cloud-init
- one Elastic IP so the deployment target remains stable for GitHub secrets and DNS

## Prerequisites

1. An AWS account with access to `eu-west-3`.
2. Local AWS credentials configured for Terraform, for example with `aws configure` or `AWS_ACCESS_KEY_ID` / `AWS_SECRET_ACCESS_KEY`.
3. Terraform installed locally.
4. A Docker Hub repository for the published image.
5. A Doppler project/config containing the production application secrets.
6. A dedicated SSH keypair for deployment access.

## Recommended Setup

1. Generate a dedicated SSH keypair:

   ```bash
   ssh-keygen -t ed25519 -f ~/.ssh/desofs-prod -C "desofs-prod"
   ```

2. Create your environment file from the example:

   ```bash
   cd infrastructure/terraform/envs/prod
   cp terraform.tfvars.example terraform.tfvars
   ```

3. Edit `terraform.tfvars` and replace at least:

   - `allowed_ssh_cidrs`
   - `deployment_ssh_public_key`
   - `common_tags`
   - `instance_type` if you intentionally want something smaller or larger

4. Initialize and validate the configuration:

   ```bash
   terraform init
   terraform fmt -check
   terraform validate
   ```

5. Review the execution plan:

   ```bash
   terraform plan
   ```

6. Apply the infrastructure:

   ```bash
   terraform apply
   ```

7. Capture the deployment outputs:

   ```bash
   terraform output
   ```

8. Generate the `known_hosts` value for GitHub Actions:

   ```bash
   ssh-keyscan -H "$(terraform output -raw public_ip)"
   ```

## What You Must Configure After `terraform apply`

1. Add the GitHub Actions secrets listed in the repository README and Sprint 1 CI/CD docs.
2. Store the private half of your SSH keypair in `AWS_SSH_PRIVATE_KEY`.
3. Store the `ssh-keyscan` output in `AWS_SSH_KNOWN_HOSTS`.
4. Store `terraform output -raw public_ip` in `AWS_SSH_HOST`.
5. Store `terraform output -raw healthcheck_url` in `AWS_HEALTHCHECK_URL`.
6. Store `terraform output -raw ssh_user` in `AWS_SSH_USER`.
7. Store `22` in `AWS_SSH_PORT`.
8. Ensure Doppler contains the production secrets required by `deployment/docker-compose.swarm.yml`, including `APP_PUBLISHED_PORT=80` unless you intentionally choose another port.

## Validation Commands

Use these commands locally after editing the Terraform:

```bash
cd infrastructure/terraform/envs/prod
terraform fmt -recursive
terraform validate
```

## Operational Notes

- The stack keeps the existing single-host Docker Swarm deployment model. Terraform changes the infrastructure provider, not the application orchestration design.
- The default instance type is `t3.small` because the production stack runs PostgreSQL, two Redis services, and two API replicas on the same host. Shrinking it further should be a deliberate decision backed by runtime testing.
- State files and `.tfvars` are intentionally ignored by Git because they can contain infrastructure identifiers, operator IP ranges, and environment-specific values.
- `.terraform.lock.hcl` should remain committed after `terraform init` because it locks provider versions for reproducible infrastructure runs.
