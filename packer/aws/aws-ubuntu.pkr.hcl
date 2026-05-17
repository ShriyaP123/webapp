packer {
  required_plugins {
    amazon = {
      version = ">= 1.0.0"
      source  = "github.com/hashicorp/amazon"
    }
  }
}

variable "aws_region" {
  type    = string
  default = "us-east-1"
}

variable "aws_source_ami" {
  type        = string
  description = "Source AMI ID for Ubuntu 24.04 LTS"
  default     = "ami-0e2c8caa4b6378d8c"
}

variable "aws_instance_type" {
  type    = string
  default = "t2.micro"
}

variable "aws_demo_account_id" {
  type        = string
  description = "AWS DEMO account ID to share AMI with"
  default     = "355316256526"
}

variable "app_artifact_path" {
  type    = string
  default = "../../build/libs/cloudnativeapp-0.0.1-SNAPSHOT.jar"
}

source "amazon-ebs" "webapp" {
  region          = var.aws_region
  source_ami      = var.aws_source_ami
  instance_type   = var.aws_instance_type
  ssh_username    = "ubuntu"
  ami_name        = "csye6225-webapp-${formatdate("YYYY-MM-DD-hhmm", timestamp())}"
  ami_description = "Custom AMI for CSYE6225 Web Application"

  ami_users  = [var.aws_demo_account_id]
  ami_groups = []

  launch_block_device_mappings {
    device_name           = "/dev/sda1"
    volume_size           = 25
    volume_type           = "gp2"
    delete_on_termination = true
  }

  tags = {
    Name        = "csye6225-webapp"
    Environment = "dev"
    CreatedBy   = "packer"
    OS          = "Ubuntu 24.04"
  }
}

build {
  sources = ["source.amazon-ebs.webapp"]

  # ── Step 1 — Wait for cloud-init, update packages ─────────────────────────
  provisioner "shell" {
    inline = [
      "echo 'Waiting for cloud-init to complete...'",
      "sudo cloud-init status --wait",
      "echo 'Updating system packages...'",
      "sudo apt-get update",
      "sudo DEBIAN_FRONTEND=noninteractive apt-get upgrade -y"
    ]
  }

  # ── Step 2 — Install Java 17 + Python3 + AWS CLI ──────────────────────────
  provisioner "shell" {
    inline = [
      "echo 'Installing Java 17...'",
      "sudo apt-get install -y openjdk-17-jdk",
      "java -version",

      "echo 'Installing Python3...'",
      "sudo apt-get install -y python3",
      "python3 --version",

      "echo 'Installing AWS CLI v2...'",
      "sudo apt-get install -y curl unzip",
      "curl 'https://awscli.amazonaws.com/awscli-exe-linux-x86_64.zip' -o /tmp/awscliv2.zip",
      "unzip /tmp/awscliv2.zip -d /tmp/",
      "sudo /tmp/aws/install",
      "rm -rf /tmp/awscliv2.zip /tmp/aws",
      "aws --version",
      "echo 'AWS CLI installed successfully'"
    ]
  }

  # ── Step 3 — Create csye6225 user and group ───────────────────────────────
  provisioner "shell" {
    inline = [
      "echo 'Creating csye6225 user and group...'",
      "sudo groupadd -f csye6225",
      "sudo useradd -r -g csye6225 -s /usr/sbin/nologin csye6225 || true",
      "echo 'User csye6225 created'"
    ]
  }

  # ── Step 4 — Create application directory + log directory ─────────────────
  provisioner "shell" {
    inline = [
      "echo 'Creating application directory...'",
      "sudo mkdir -p /opt/webapp",
      "sudo chown csye6225:csye6225 /opt/webapp",
      "sudo chmod 755 /opt/webapp",

      "sudo mkdir -p /var/log/webapp",
      "sudo chown csye6225:csye6225 /var/log/webapp",
      "sudo chmod 755 /var/log/webapp"
    ]
  }

  # ── Step 5 — Copy application JAR ─────────────────────────────────────────
  provisioner "file" {
    source      = var.app_artifact_path
    destination = "/tmp/webapp.jar"
  }

  provisioner "shell" {
    inline = [
      "echo 'Moving application JAR to /opt/webapp...'",
      "sudo mv /tmp/webapp.jar /opt/webapp/webapp.jar",
      "sudo chown csye6225:csye6225 /opt/webapp/webapp.jar",
      "sudo chmod 500 /opt/webapp/webapp.jar",
      "ls -la /opt/webapp/"
    ]
  }

  # ── Step 6 — Install CloudWatch Unified Agent ─────────────────────────────
  provisioner "shell" {
    inline = [
      "echo 'Installing CloudWatch Unified Agent...'",
      "sudo apt-get install -y wget",
      "wget -q https://s3.amazonaws.com/amazoncloudwatch-agent/ubuntu/amd64/latest/amazon-cloudwatch-agent.deb -O /tmp/amazon-cloudwatch-agent.deb",
      "sudo dpkg -i /tmp/amazon-cloudwatch-agent.deb",
      "sudo rm /tmp/amazon-cloudwatch-agent.deb",
      "echo 'CloudWatch agent installed'",
      "ls /opt/aws/amazon-cloudwatch-agent/bin/amazon-cloudwatch-agent-ctl"
    ]
  }

  # ── Step 7 — Copy CloudWatch agent config ────────────────────────────────
  provisioner "file" {
    source      = "../scripts/cloudwatch-config.json"
    destination = "/tmp/cloudwatch-config.json"
  }

  provisioner "shell" {
    inline = [
      "echo 'Installing CloudWatch agent config...'",
      "sudo mkdir -p /opt/aws/amazon-cloudwatch-agent/etc",
      "sudo mv /tmp/cloudwatch-config.json /opt/aws/amazon-cloudwatch-agent/etc/amazon-cloudwatch-agent.json",
      "sudo chown root:root /opt/aws/amazon-cloudwatch-agent/etc/amazon-cloudwatch-agent.json",
      "sudo chmod 644 /opt/aws/amazon-cloudwatch-agent/etc/amazon-cloudwatch-agent.json",
      "echo 'CloudWatch agent config installed'"
    ]
  }

  # ── Step 8 — Copy and configure systemd service ───────────────────────────
  provisioner "file" {
    source      = "../scripts/webapp.service"
    destination = "/tmp/webapp.service"
  }

  provisioner "shell" {
    inline = [
      "echo 'Setting up systemd service...'",
      "sudo mv /tmp/webapp.service /etc/systemd/system/webapp.service",
      "sudo chmod 644 /etc/systemd/system/webapp.service",
      "sudo systemctl daemon-reload",
      "sudo systemctl enable webapp.service",
      "sudo systemctl enable amazon-cloudwatch-agent",
      "echo 'Systemd services enabled'"
    ]
  }

  # ── Step 9 — Clean up ─────────────────────────────────────────────────────
  provisioner "shell" {
    inline = [
      "echo 'Cleaning up...'",
      "sudo apt-get clean",
      "sudo rm -rf /var/lib/apt/lists/*",
      "sudo rm -rf /tmp/*",
      "echo 'AMI build complete!'"
    ]
  }
}