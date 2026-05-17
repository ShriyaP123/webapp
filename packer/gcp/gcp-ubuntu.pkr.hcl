packer {
  required_plugins {
    googlecompute = {
      version = ">= 1.0.0"
      source  = "github.com/hashicorp/googlecompute"
    }
  }
}

variable "gcp_project_id" {
  type        = string
  description = "GCP DEV project ID"
  default = "dev-project-486720"
}

variable "gcp_demo_project_id" {
  type        = string
  description = "GCP DEMO project ID to share image with"
  default = "vigilant-shift-486720-b5"
}

variable "gcp_zone" {
  type        = string
  description = "GCP zone to build the image"
  default     = "us-east1-c"
}

variable "gcp_region" {
  type        = string
  description = "GCP region to build the image"
  default     = "us-east1"
}

variable "gcp_source_image_family" {
  type        = string
  description = "Source image family"
  default     = "ubuntu-2404-lts-amd64"
}

variable "gcp_source_image_project" {
  type        = string
  description = "Project containing the source image"
  default     = "ubuntu-os-cloud"
}

variable "machine_type" {
  type    = string
  default = "e2-medium"
}

variable "app_artifact_path" {
  type        = string
  description = "Path to the application JAR file"
  default     = "../../build/libs/cloudnativeapp-0.0.1-SNAPSHOT.jar"
}

variable "db_root_password" {
  type      = string
  sensitive = true
  default   = "1608"
}

variable "db_name" {
  type    = string
  default = "cloud_native_app"
}

variable "db_user" {
  type    = string
  default = "csye6225"
}

variable "db_password" {
  type        = string
  description = "MySQL database password"
  sensitive   = true
  default     = "dbpassword123"
}

variable "ssh_username" {
  type    = string
  default = "packer"
}

variable "image_name_prefix" {
  type    = string
  default = "csye6225-webapp"
}

variable "image_family" {
  type    = string
  default = "csye6225-webapp"
}

source "googlecompute" "webapp" {
  project_id   = var.gcp_project_id
  zone         = var.gcp_zone
  machine_type = var.machine_type

  source_image_family  = var.gcp_source_image_family
#   source_image_project = var.gcp_source_image_project

  # Fixed timestamp format: YYYY (uppercase) not yyyy
  image_name        = "${var.image_name_prefix}-${formatdate("YYYY-MM-DD-hhmm", timestamp())}"
  image_description = "Custom GCP image for CSYE 6225 Web Application"
  image_family      = var.image_family

  ssh_username = var.ssh_username

  disk_size = 25
  disk_type = "pd-balanced"

  tags = ["packer", "webapp"]
}

build {
  sources = ["source.googlecompute.webapp"]

  # Update system packages
  provisioner "shell" {
    inline = [
      "echo 'Waiting for cloud-init to complete...'",
      "sudo cloud-init status --wait || true",
      "echo 'Updating system packages...'",
      "sudo apt-get update",
      "sudo DEBIAN_FRONTEND=noninteractive apt-get upgrade -y",
    ]
  }

  # Install Java 17
  provisioner "shell" {
    inline = [
      "echo 'Installing Java 17...'",
      "sudo apt-get install -y openjdk-17-jdk unzip",
      "java -version"
    ]
  }

  # Install MySQL
  provisioner "shell" {
    environment_vars = [
      "DB_ROOT_PASSWORD=${var.db_root_password}",
      "DB_NAME=${var.db_name}",
      "DB_USER=${var.db_user}",
      "DB_PASSWORD=${var.db_password}"
    ]
    inline = [
      "echo 'Installing MySQL...'",
      "sudo DEBIAN_FRONTEND=noninteractive apt-get install -y mysql-server",
      "sudo systemctl enable mysql",
      "sudo systemctl start mysql",
      "sleep 5",  # Give MySQL time to start
      "echo 'MySQL installation complete'",

      # Create database and user WITHOUT root password (Ubuntu 24.04 uses auth_socket)
      "echo 'Creating database and user...'",
      "sudo mysql -e \"CREATE DATABASE IF NOT EXISTS $DB_NAME;\"",
      "sudo mysql -e \"CREATE USER IF NOT EXISTS '$DB_USER'@'localhost' IDENTIFIED BY '$DB_PASSWORD';\"",
      "sudo mysql -e \"GRANT ALL PRIVILEGES ON $DB_NAME.* TO '$DB_USER'@'localhost';\"",
      "sudo mysql -e \"FLUSH PRIVILEGES;\"",
      "echo 'Database setup complete'"
    ]
  }

  # Create csye6225 user and group
  provisioner "shell" {
    inline = [
      "echo 'Creating csye6225 user and group...'",
      "sudo groupadd -f csye6225",
      "sudo useradd -r -g csye6225 -s /usr/sbin/nologin csye6225 || true",
      "echo 'User csye6225 created'"
    ]
  }

  # Create application directory
  provisioner "shell" {
    inline = [
      "echo 'Creating application directory...'",
      "sudo mkdir -p /opt/webapp",
      "sudo chown csye6225:csye6225 /opt/webapp",
      "sudo chmod 755 /opt/webapp"
    ]
  }

  # Copy application JAR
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

  # Copy systemd service file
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
      "echo 'Systemd service configured'"
    ]
  }

  # Clean up
  provisioner "shell" {
    inline = [
      "echo 'Cleaning up...'",
      "sudo apt-get clean",
      "sudo rm -rf /var/lib/apt/lists/*",
      "sudo rm -rf /tmp/*",
      "echo 'GCP image build complete!'"
    ]
  }
}